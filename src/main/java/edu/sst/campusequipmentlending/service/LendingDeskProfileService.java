package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class LendingDeskProfileService {

	private final LendingDeskProfileRepository profileRepository;

	public LendingDeskProfileService(LendingDeskProfileRepository profileRepository) {
		this.profileRepository = profileRepository;
	}

	@Transactional
	public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest request) {
		String deskName = InputValidation.requireNonBlank(request.getDeskName(), "deskName");
		String email = InputValidation.requireNonBlank(request.getEmail(), "email");
		String summary = InputValidation.requireNonBlank(request.getEquipmentSummary(), "equipmentSummary");
		Set<String> categories = InputValidation.normalizeTags(request.getSupportedCategories(), "supportedCategories");

		ensureEmailAvailable(email, null);

		LendingDeskProfile profile = new LendingDeskProfile();
		profile.setDeskName(deskName);
		profile.setEmail(email);
		profile.setEquipmentSummary(summary);
		profile.getSupportedCategories().addAll(categories);

		return toResponse(profileRepository.save(profile));
	}

	@Transactional(readOnly = true)
	public List<LendingDeskProfileResponse> findAll() {
		return profileRepository.findAll().stream()
				.map(this::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public LendingDeskProfileResponse findById(Long id) {
		return toResponse(findProfileOrThrow(id));
	}

	@Transactional
	public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
		LendingDeskProfile profile = findProfileOrThrow(id);

		String deskName = InputValidation.requireNonBlank(request.getDeskName(), "deskName");
		String email = InputValidation.requireNonBlank(request.getEmail(), "email");
		String summary = InputValidation.requireNonBlank(request.getEquipmentSummary(), "equipmentSummary");
		Set<String> categories = InputValidation.normalizeTags(request.getSupportedCategories(), "supportedCategories");

		ensureEmailAvailable(email, id);

		profile.setDeskName(deskName);
		profile.setEmail(email);
		profile.setEquipmentSummary(summary);
		profile.getSupportedCategories().clear();
		profile.getSupportedCategories().addAll(categories);

		return toResponse(profileRepository.save(profile));
	}

	@Transactional
	public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
		LendingDeskProfile profile = findProfileOrThrow(id);

		// Explicit null fields fail validation; omitted fields preserve current values.
		if (request.isDeskNameProvided()) {
			profile.setDeskName(InputValidation.requireNonBlank(request.getDeskName(), "deskName"));
		}
		if (request.isEmailProvided()) {
			String email = InputValidation.requireNonBlank(request.getEmail(), "email");
			ensureEmailAvailable(email, id);
			profile.setEmail(email);
		}
		if (request.isEquipmentSummaryProvided()) {
			profile.setEquipmentSummary(
					InputValidation.requireNonBlank(request.getEquipmentSummary(), "equipmentSummary"));
		}
		if (request.isSupportedCategoriesProvided()) {
			Set<String> categories = InputValidation.normalizeTags(
					request.getSupportedCategories(), "supportedCategories");
			profile.getSupportedCategories().clear();
			profile.getSupportedCategories().addAll(categories);
		}

		return toResponse(profileRepository.save(profile));
	}

	@Transactional(readOnly = true)
	public List<LendingDeskProfileResponse> searchByTag(String tag) {
		String normalizedTag = InputValidation.requireNonBlank(tag, "tag");
		return profileRepository.findDistinctByTag(normalizedTag).stream()
				.map(this::toResponse)
				.toList();
	}

	private LendingDeskProfile findProfileOrThrow(Long id) {
		return profileRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"Lending desk profile not found: " + id));
	}

	private void ensureEmailAvailable(String email, Long currentProfileId) {
		profileRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
			if (currentProfileId == null || !existing.getId().equals(currentProfileId)) {
				throw new ResponseStatusException(
						HttpStatus.CONFLICT,
						"A lending desk profile with this contact email already exists");
			}
		});
	}

	private LendingDeskProfileResponse toResponse(LendingDeskProfile profile) {
		return new LendingDeskProfileResponse(
				profile.getId(),
				profile.getDeskName(),
				profile.getEmail(),
				profile.getEquipmentSummary(),
				new ArrayList<>(profile.getSupportedCategories()));
	}
}

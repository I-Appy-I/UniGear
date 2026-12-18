package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class EquipmentItemService {

	private final EquipmentItemRepository equipmentItemRepository;
	private final LendingDeskProfileRepository profileRepository;

	public EquipmentItemService(
			EquipmentItemRepository equipmentItemRepository,
			LendingDeskProfileRepository profileRepository) {
		this.equipmentItemRepository = equipmentItemRepository;
		this.profileRepository = profileRepository;
	}

	@Transactional
	public EquipmentItemResponse create(EquipmentItemCreateRequest request) {
		String assetName = InputValidation.requireNonBlank(request.getAssetName(), "assetName");
		String description = InputValidation.requireNonBlank(request.getDescription(), "description");
		Set<String> categories = InputValidation.normalizeTags(request.getCategories(), "categories");
		LendingDeskProfile owner = findOwnerOrThrow(request.getOwnerId());

		EquipmentItem item = new EquipmentItem();
		item.setAssetName(assetName);
		item.setDescription(description);
		item.getCategories().addAll(categories);
		item.setOwner(owner);

		return toResponse(equipmentItemRepository.save(item));
	}

	@Transactional(readOnly = true)
	public List<EquipmentItemResponse> findAll() {
		return equipmentItemRepository.findAll().stream()
				.map(this::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public EquipmentItemResponse findById(Long id) {
		return toResponse(findItemOrThrow(id));
	}

	@Transactional
	public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
		EquipmentItem item = findItemOrThrow(id);

		String assetName = InputValidation.requireNonBlank(request.getAssetName(), "assetName");
		String description = InputValidation.requireNonBlank(request.getDescription(), "description");
		Set<String> categories = InputValidation.normalizeTags(request.getCategories(), "categories");
		LendingDeskProfile owner = findOwnerOrThrow(request.getOwnerId());

		item.setAssetName(assetName);
		item.setDescription(description);
		item.getCategories().clear();
		item.getCategories().addAll(categories);
		item.setOwner(owner);

		return toResponse(equipmentItemRepository.save(item));
	}

	@Transactional
	public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest request) {
		EquipmentItem item = findItemOrThrow(id);

		// Explicit null fields fail validation; omitted fields preserve current values.
		if (request.isAssetNameProvided()) {
			item.setAssetName(InputValidation.requireNonBlank(request.getAssetName(), "assetName"));
		}
		if (request.isDescriptionProvided()) {
			item.setDescription(InputValidation.requireNonBlank(request.getDescription(), "description"));
		}
		if (request.isCategoriesProvided()) {
			Set<String> categories = InputValidation.normalizeTags(request.getCategories(), "categories");
			item.getCategories().clear();
			item.getCategories().addAll(categories);
		}
		if (request.isOwnerIdProvided()) {
			item.setOwner(findOwnerOrThrow(request.getOwnerId()));
		}

		return toResponse(equipmentItemRepository.save(item));
	}

	@Transactional(readOnly = true)
	public List<EquipmentItemResponse> searchByTag(String tag) {
		String normalizedTag = InputValidation.requireNonBlank(tag, "tag");
		return equipmentItemRepository.findDistinctByTag(normalizedTag).stream()
				.map(this::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public List<EquipmentItemResponse> findByOwnerId(Long ownerId) {
		if (!profileRepository.existsById(ownerId)) {
			throw new ResponseStatusException(
					HttpStatus.NOT_FOUND,
					"Lending desk profile not found: " + ownerId);
		}
		return equipmentItemRepository.findByOwner_Id(ownerId).stream()
				.map(this::toResponse)
				.toList();
	}

	private EquipmentItem findItemOrThrow(Long id) {
		return equipmentItemRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"Equipment item not found: " + id));
	}

	private LendingDeskProfile findOwnerOrThrow(Long ownerId) {
		if (ownerId == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId must not be null");
		}
		return profileRepository.findById(ownerId)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"Owning lending desk profile not found: " + ownerId));
	}

	private EquipmentItemResponse toResponse(EquipmentItem item) {
		return new EquipmentItemResponse(
				item.getId(),
				item.getAssetName(),
				item.getDescription(),
				new ArrayList<>(item.getCategories()),
				item.getOwner().getId());
	}
}

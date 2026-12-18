package edu.sst.campusequipmentlending.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

final class InputValidation {

	private InputValidation() {
	}

	static String requireNonBlank(String value, String fieldName) {
		if (value == null || value.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must not be null or blank");
		}
		return value.trim();
	}

	static Set<String> normalizeTags(List<String> rawTags, String fieldName) {
		if (rawTags == null || rawTags.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must contain at least one entry");
		}
		Set<String> normalized = new LinkedHashSet<>();
		Set<String> seenLower = new HashSet<>();
		for (String rawTag : rawTags) {
			String trimmed = requireNonBlank(rawTag, fieldName + " entry");
			if (seenLower.add(trimmed.toLowerCase(Locale.ROOT))) {
				normalized.add(trimmed);
			}
		}
		return normalized;
	}
}

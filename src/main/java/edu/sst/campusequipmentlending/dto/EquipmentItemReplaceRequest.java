package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class EquipmentItemReplaceRequest {

	@NotBlank(message = "Asset name is required")
	private String assetName;

	@NotBlank(message = "Description is required")
	private String description;

	@NotEmpty(message = "At least one category is required")
	private List<@NotBlank(message = "Category must not be blank") String> categories;

	@NotNull(message = "Owner ID is required")
	private Long ownerId;

	public EquipmentItemReplaceRequest() {
	}

	public String getAssetName() {
		return assetName;
	}

	public void setAssetName(String assetName) {
		this.assetName = assetName;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public List<String> getCategories() {
		return categories;
	}

	public void setCategories(List<String> categories) {
		this.categories = categories;
	}

	public Long getOwnerId() {
		return ownerId;
	}

	public void setOwnerId(Long ownerId) {
		this.ownerId = ownerId;
	}
}

package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

// Tracks whether each field was supplied in JSON so explicit nulls can be rejected instead of silently ignored.
public class EquipmentItemPatchRequest {

	private String assetName;
	private boolean assetNameProvided;

	private String description;
	private boolean descriptionProvided;

	private List<@NotBlank(message = "Category must not be blank") String> categories;
	private boolean categoriesProvided;

	private Long ownerId;
	private boolean ownerIdProvided;

	public EquipmentItemPatchRequest() {
	}

	public String getAssetName() {
		return assetName;
	}

	public void setAssetName(String assetName) {
		this.assetName = assetName;
		this.assetNameProvided = true;
	}

	public boolean isAssetNameProvided() {
		return assetNameProvided;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
		this.descriptionProvided = true;
	}

	public boolean isDescriptionProvided() {
		return descriptionProvided;
	}

	public List<String> getCategories() {
		return categories;
	}

	public void setCategories(List<String> categories) {
		this.categories = categories;
		this.categoriesProvided = true;
	}

	public boolean isCategoriesProvided() {
		return categoriesProvided;
	}

	public Long getOwnerId() {
		return ownerId;
	}

	public void setOwnerId(Long ownerId) {
		this.ownerId = ownerId;
		this.ownerIdProvided = true;
	}

	public boolean isOwnerIdProvided() {
		return ownerIdProvided;
	}
}

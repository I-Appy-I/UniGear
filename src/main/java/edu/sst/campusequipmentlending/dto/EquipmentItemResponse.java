package edu.sst.campusequipmentlending.dto;

import java.util.List;

public class EquipmentItemResponse {

	private Long id;
	private String assetName;
	private String description;
	private List<String> categories;
	private Long ownerId;

	public EquipmentItemResponse() {
	}

	public EquipmentItemResponse(
			Long id,
			String assetName,
			String description,
			List<String> categories,
			Long ownerId) {
		this.id = id;
		this.assetName = assetName;
		this.description = description;
		this.categories = categories;
		this.ownerId = ownerId;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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

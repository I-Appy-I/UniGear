package edu.sst.campusequipmentlending.dto;

import java.util.List;

public class LendingDeskProfileResponse {

	private Long id;
	private String deskName;
	private String email;
	private String equipmentSummary;
	private List<String> supportedCategories;

	public LendingDeskProfileResponse() {
	}

	public LendingDeskProfileResponse(
			Long id,
			String deskName,
			String email,
			String equipmentSummary,
			List<String> supportedCategories) {
		this.id = id;
		this.deskName = deskName;
		this.email = email;
		this.equipmentSummary = equipmentSummary;
		this.supportedCategories = supportedCategories;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getDeskName() {
		return deskName;
	}

	public void setDeskName(String deskName) {
		this.deskName = deskName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getEquipmentSummary() {
		return equipmentSummary;
	}

	public void setEquipmentSummary(String equipmentSummary) {
		this.equipmentSummary = equipmentSummary;
	}

	public List<String> getSupportedCategories() {
		return supportedCategories;
	}

	public void setSupportedCategories(List<String> supportedCategories) {
		this.supportedCategories = supportedCategories;
	}
}

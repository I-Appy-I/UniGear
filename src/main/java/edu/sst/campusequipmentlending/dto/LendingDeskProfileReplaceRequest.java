package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class LendingDeskProfileReplaceRequest {

	@NotBlank(message = "Desk name is required")
	private String deskName;

	@NotBlank(message = "Contact email is required")
	@Email(message = "Contact email must be valid")
	private String email;

	@NotBlank(message = "Equipment summary is required")
	private String equipmentSummary;

	@NotEmpty(message = "At least one supported category is required")
	private List<@NotBlank(message = "Category must not be blank") String> supportedCategories;

	public LendingDeskProfileReplaceRequest() {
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

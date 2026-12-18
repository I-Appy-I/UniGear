package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

// Tracks whether each field was supplied in JSON so explicit nulls can be rejected instead of silently ignored.
public class LendingDeskProfilePatchRequest {

	private String deskName;
	private boolean deskNameProvided;

	@Email(message = "Contact email must be valid")
	private String email;
	private boolean emailProvided;

	private String equipmentSummary;
	private boolean equipmentSummaryProvided;

	private List<@NotBlank(message = "Category must not be blank") String> supportedCategories;
	private boolean supportedCategoriesProvided;

	public LendingDeskProfilePatchRequest() {
	}

	public String getDeskName() {
		return deskName;
	}

	public void setDeskName(String deskName) {
		this.deskName = deskName;
		this.deskNameProvided = true;
	}

	public boolean isDeskNameProvided() {
		return deskNameProvided;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
		this.emailProvided = true;
	}

	public boolean isEmailProvided() {
		return emailProvided;
	}

	public String getEquipmentSummary() {
		return equipmentSummary;
	}

	public void setEquipmentSummary(String equipmentSummary) {
		this.equipmentSummary = equipmentSummary;
		this.equipmentSummaryProvided = true;
	}

	public boolean isEquipmentSummaryProvided() {
		return equipmentSummaryProvided;
	}

	public List<String> getSupportedCategories() {
		return supportedCategories;
	}

	public void setSupportedCategories(List<String> supportedCategories) {
		this.supportedCategories = supportedCategories;
		this.supportedCategoriesProvided = true;
	}

	public boolean isSupportedCategoriesProvided() {
		return supportedCategoriesProvided;
	}
}

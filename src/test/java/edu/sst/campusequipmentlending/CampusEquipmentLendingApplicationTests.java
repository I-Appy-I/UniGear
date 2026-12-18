package edu.sst.campusequipmentlending;

import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CampusEquipmentLendingApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private EquipmentItemRepository equipmentItemRepository;

	@Autowired
	private LendingDeskProfileRepository profileRepository;

	private final List<Long> createdItemIds = new ArrayList<>();
	private final List<Long> createdProfileIds = new ArrayList<>();

	@AfterEach
	void cleanUpCreatedRecords() {
		if (!createdItemIds.isEmpty()) {
			equipmentItemRepository.deleteAllById(createdItemIds);
			createdItemIds.clear();
		}
		if (!createdProfileIds.isEmpty()) {
			profileRepository.deleteAllById(createdProfileIds);
			createdProfileIds.clear();
		}
	}

	@Test
	void contextLoads() {
	}

	@Test
	void sampleFlowAndTagAndOwnerLookupsWork() throws Exception {
		long profileId = createProfile(
				"Media Lab Lending Desk",
				"media-desk@example.test",
				"Camera and audio equipment",
				"[\"media\", \"Audio\"]");

		long emptyProfileId = createProfile(
				"Maker Lab Desk",
				"maker-desk@example.test",
				"Soldering kits and multimeters",
				"[\"toolkits\"]");

		long itemId = createItem(
				"Camera CAM-014",
				"Mirrorless camera kit with battery and bag",
				"[\"camera\", \"Media\"]",
				profileId);

		mockMvc.perform(get("/api/profiles/{id}", profileId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(profileId))
				.andExpect(jsonPath("$.deskName").value("Media Lab Lending Desk"))
				.andExpect(jsonPath("$.email").value("media-desk@example.test"))
				.andExpect(jsonPath("$.equipmentSummary").value("Camera and audio equipment"))
				.andExpect(jsonPath("$.supportedCategories", containsInAnyOrder("media", "Audio")));

		mockMvc.perform(get("/api/listings/{id}", itemId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(itemId))
				.andExpect(jsonPath("$.assetName").value("Camera CAM-014"))
				.andExpect(jsonPath("$.description").value("Mirrorless camera kit with battery and bag"))
				.andExpect(jsonPath("$.categories", containsInAnyOrder("camera", "Media")))
				.andExpect(jsonPath("$.ownerId").value(profileId));

		// Mixed-case complete tag search matches; partial tag does not
		mockMvc.perform(get("/api/profiles/search").param("tag", "MEDIA"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id").value(profileId));

		mockMvc.perform(get("/api/profiles/search").param("tag", "med"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));

		mockMvc.perform(get("/api/listings/search").param("tag", "CaMeRa"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id").value(itemId));

		// Owner lookup returns items for populated owner, [] for empty owner, and 404 for unknown owner
		mockMvc.perform(get("/api/listings/by-owner/{ownerId}", profileId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].assetName").value("Camera CAM-014"));

		mockMvc.perform(get("/api/listings/by-owner/{ownerId}", emptyProfileId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));

		mockMvc.perform(get("/api/listings/by-owner/{ownerId}", 999999L))
				.andExpect(status().isNotFound());
	}

	@Test
	void replaceAndPatchUpdateRulesWork() throws Exception {
		long profileId = createProfile(
				"AV Desk",
				"av-desk@example.test",
				"Audio kits",
				"[\"audio\"]");

		long secondProfileId = createProfile(
				"Tools Desk",
				"tools-desk@example.test",
				"Hand tools",
				"[\"toolkits\"]");

		long itemId = createItem(
				"Mic Kit M-1",
				"Shotgun microphone with boom pole",
				"[\"audio\"]",
				profileId);

		// PUT replaces full editable state
		mockMvc.perform(put("/api/profiles/{id}", profileId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "deskName": "AV & Media Desk",
								  "email": "av-media@example.test",
								  "equipmentSummary": "Audio and lighting kits",
								  "supportedCategories": ["audio", "lighting"]
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(profileId))
				.andExpect(jsonPath("$.deskName").value("AV & Media Desk"))
				.andExpect(jsonPath("$.email").value("av-media@example.test"))
				.andExpect(jsonPath("$.equipmentSummary").value("Audio and lighting kits"))
				.andExpect(jsonPath("$.supportedCategories", containsInAnyOrder("audio", "lighting")));

		// PATCH updates only supplied field and preserves the rest
		mockMvc.perform(patch("/api/profiles/{id}", profileId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "equipmentSummary": "Audio, lighting, and tripods"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.deskName").value("AV & Media Desk"))
				.andExpect(jsonPath("$.email").value("av-media@example.test"))
				.andExpect(jsonPath("$.equipmentSummary").value("Audio, lighting, and tripods"))
				.andExpect(jsonPath("$.supportedCategories", containsInAnyOrder("audio", "lighting")));

		// Explicit null in PATCH is rejected with 400 and leaves field untouched
		mockMvc.perform(patch("/api/profiles/{id}", profileId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "deskName": null
								}
								"""))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/api/profiles/{id}", profileId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.deskName").value("AV & Media Desk"));

		// Listing PUT & PATCH
		mockMvc.perform(put("/api/listings/{id}", itemId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "assetName": "Mic Kit M-2",
								  "description": "Wireless lavalier kit",
								  "categories": ["audio", "wireless"],
								  "ownerId": %d
								}
								""".formatted(secondProfileId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(itemId))
				.andExpect(jsonPath("$.assetName").value("Mic Kit M-2"))
				.andExpect(jsonPath("$.ownerId").value(secondProfileId));

		mockMvc.perform(patch("/api/listings/{id}", itemId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "description": "Dual-channel wireless lavalier kit"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.assetName").value("Mic Kit M-2"))
				.andExpect(jsonPath("$.description").value("Dual-channel wireless lavalier kit"))
				.andExpect(jsonPath("$.categories", containsInAnyOrder("audio", "wireless")))
				.andExpect(jsonPath("$.ownerId").value(secondProfileId));

		mockMvc.perform(patch("/api/listings/{id}", itemId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "assetName": null
								}
								"""))
				.andExpect(status().isBadRequest());
	}

	@Test
	void validationMissingRecordsAndDuplicateEmailsReturnExpectedErrors() throws Exception {
		long profileId = createProfile(
				"Media Lab Lending Desk",
				"media-desk@example.test",
				"Camera and audio equipment",
				"[\"media\"]");

		// Duplicate email (case-insensitive) -> 409
		mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "deskName": "Duplicate Desk",
								  "email": "MEDIA-DESK@EXAMPLE.TEST",
								  "equipmentSummary": "Cameras",
								  "supportedCategories": ["camera"]
								}
								"""))
				.andExpect(status().isConflict());

		// Invalid input -> 400
		mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "deskName": " ",
								  "email": "not-an-email",
								  "equipmentSummary": "Summary",
								  "supportedCategories": []
								}
								"""))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/api/profiles/search").param("tag", "   "))
				.andExpect(status().isBadRequest());

		// Missing profile / missing item / missing owner -> 404
		mockMvc.perform(get("/api/profiles/{id}", 999999L))
				.andExpect(status().isNotFound());

		mockMvc.perform(get("/api/listings/{id}", 999999L))
				.andExpect(status().isNotFound());

		mockMvc.perform(post("/api/listings")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "assetName": "Tripod T-1",
								  "description": "Carbon tripod",
								  "categories": ["tripod"],
								  "ownerId": 999999
								}
								"""))
				.andExpect(status().isNotFound());

		// Existing profile check just to verify no accidental deletion
		mockMvc.perform(get("/api/profiles/{id}", profileId))
				.andExpect(status().isOk());

		// List endpoints return 200 and DTO fields
		mockMvc.perform(get("/api/profiles"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(profileId));

		mockMvc.perform(get("/api/listings"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));

		// Second profile cannot PATCH its email to conflict with first profile -> 409
		long secondProfileId = createProfile(
				"Audio Desk",
				"audio-desk@example.test",
				"Microphones",
				"[\"audio\"]");

		mockMvc.perform(patch("/api/profiles/{id}", secondProfileId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "email": "MEDIA-DESK@example.test"
								}
								"""))
				.andExpect(status().isConflict());

		// Invalid email format on PATCH -> 400
		mockMvc.perform(patch("/api/profiles/{id}", secondProfileId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "email": "invalid-email"
								}
								"""))
				.andExpect(status().isBadRequest());

		// Missing tag query param -> 400
		mockMvc.perform(get("/api/listings/search"))
				.andExpect(status().isBadRequest());
	}

	private long createProfile(String deskName, String email, String summary, String categoriesJson) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "deskName": "%s",
								  "email": "%s",
								  "equipmentSummary": "%s",
								  "supportedCategories": %s
								}
								""".formatted(deskName, email, summary, categoriesJson)))
				.andExpect(status().isCreated())
				.andReturn();
		JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
		long id = node.get("id").asLong();
		createdProfileIds.add(id);
		return id;
	}

	private long createItem(String assetName, String description, String categoriesJson, long ownerId) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/listings")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "assetName": "%s",
								  "description": "%s",
								  "categories": %s,
								  "ownerId": %d
								}
								""".formatted(assetName, description, categoriesJson, ownerId)))
				.andExpect(status().isCreated())
				.andReturn();
		JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
		long id = node.get("id").asLong();
		createdItemIds.add(id);
		return id;
	}
}

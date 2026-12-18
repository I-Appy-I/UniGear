# Campus Equipment Lending (`unigear`)

Spring Boot REST API for managing campus lending desks (`LendingDeskProfile`) and the physical equipment units each desk owns (`EquipmentItem`).

## Stack

- Java 21
- Spring Boot 4.2.1 (Web MVC, Data JPA, Validation)
- PostgreSQL 19 (Hibernate 7 with `ddl-auto=update`)
- Maven Wrapper (`./mvnw` / `.\mvnw.cmd`)

## Database Setup and Running Locally

1. Ensure PostgreSQL is running locally on port `5432` with a database and user matching `src/main/resources/application.properties`:

```sql
CREATE USER unigear_user WITH PASSWORD 'arpit9887';
CREATE DATABASE unigear_db OWNER unigear_user;
```

2. Run the test suite:

```bash
# macOS / Linux
./mvnw test

# Windows PowerShell
.\mvnw.cmd test
```

3. Start the application:

```bash
# Default port 8080
.\mvnw.cmd spring-boot:run

# Or pass a custom port if 8080 is occupied on your machine
.\mvnw.cmd spring-boot:run -Dspring-boot.run.arguments="--server.port=8085"
```

Hibernate creates and updates four tables automatically:
- `lending_desk_profiles` (unique constraint on `email`)
- `lending_desk_profile_categories` (`profile_id` foreign key)
- `equipment_items` (`owner_id` foreign key referencing `lending_desk_profiles`)
- `equipment_item_categories` (`equipment_item_id` foreign key)

## API Endpoints

### Lending Desk Profiles (`/api/profiles`)

| Method | Path | Controller / Service Method | Success Status |
|---|---|---|---|
| `POST` | `/api/profiles` | `create` | `201 Created` |
| `GET` | `/api/profiles` | `findAll` | `200 OK` |
| `GET` | `/api/profiles/{id}` | `findById` | `200 OK` |
| `PUT` | `/api/profiles/{id}` | `replace` | `200 OK` |
| `PATCH` | `/api/profiles/{id}` | `patch` | `200 OK` |
| `GET` | `/api/profiles/search?tag=...` | `searchByTag` | `200 OK` |

### Equipment Listings (`/api/listings`)

| Method | Path | Controller / Service Method | Success Status |
|---|---|---|---|
| `POST` | `/api/listings` | `create` | `201 Created` |
| `GET` | `/api/listings` | `findAll` | `200 OK` |
| `GET` | `/api/listings/{id}` | `findById` | `200 OK` |
| `PUT` | `/api/listings/{id}` | `replace` | `200 OK` |
| `PATCH` | `/api/listings/{id}` | `patch` | `200 OK` |
| `GET` | `/api/listings/search?tag=...` | `searchByTag` | `200 OK` |
| `GET` | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | `200 OK` |

Error status codes (handled directly via Jakarta Validation and `ResponseStatusException`, without a `@ControllerAdvice`):
- `400 Bad Request`: missing/blank required fields, malformed email, empty category list, blank/missing `tag` parameter, or explicit `null` in `PATCH`.
- `404 Not Found`: missing profile ID, missing listing ID, or unknown `ownerId` on create/update/owner lookup.
- `409 Conflict`: duplicate contact email (case-insensitive check via `findByEmailIgnoreCase`).

## DTO Design and Update Semantics

Each resource uses four separate DTO classes in `edu.sst.campusequipmentlending.dto`:
- `LendingDeskProfileCreateRequest`, `LendingDeskProfileReplaceRequest`, `LendingDeskProfilePatchRequest`, `LendingDeskProfileResponse`
- `EquipmentItemCreateRequest`, `EquipmentItemReplaceRequest`, `EquipmentItemPatchRequest`, `EquipmentItemResponse`

JPA entities never cross into controllers; mapping happens inside `LendingDeskProfileService` and `EquipmentItemService`.

### `PUT` vs `PATCH` and Explicit `null` Handling

- **`PUT` (`replace`)** requires all editable fields (`deskName`, `email`, `equipmentSummary`, `supportedCategories` for profiles; `assetName`, `description`, `categories`, `ownerId` for items) and replaces the entire editable state while keeping the generated `id`.
- **`PATCH` (`patch`)** updates only fields included in the JSON payload. Each setter on `LendingDeskProfilePatchRequest` and `EquipmentItemPatchRequest` flips an internal `*Provided` boolean flag when Jackson deserializes that property:
  - **Omitted field**: setter is never called, so the existing value in PostgreSQL is preserved.
  - **Explicit `null` (e.g. `{"deskName": null}`)** : setter is called with `null`, marking the field as supplied, and validation rejects it with `400 Bad Request` instead of silently ignoring it or clearing a required column.
  - **Blank strings, invalid email, or empty category arrays (`[]`)**: also rejected with `400 Bad Request`.

### Tag Search and Owner Lookups

- `findDistinctByTag` on both repositories uses custom JPQL with a bound `:tag` parameter (`LOWER(c) = LOWER(:tag)`) and `SELECT DISTINCT`, matching complete category tags case-insensitively (`med` does not match `media`) and returning each record once.
- `EquipmentItemService.findByOwnerId` checks `profileRepository.existsById(ownerId)` first so unknown owners return `404 Not Found`, while an existing profile with zero items returns `200 OK` with `[]`.

## Endpoint Examples (`curl`)

Create the sample profile (`Media Lab Lending Desk`):

```bash
curl -i -X POST http://localhost:8080/api/profiles \
  -H "Content-Type: application/json" \
  -d '{
    "deskName": "Media Lab Lending Desk",
    "email": "media-desk@example.test",
    "equipmentSummary": "Camera and audio equipment",
    "supportedCategories": ["media"]
  }'
```

Create the sample equipment listing (`Camera CAM-014`) under profile `1`:

```bash
curl -i -X POST http://localhost:8080/api/listings \
  -H "Content-Type: application/json" \
  -d '{
    "assetName": "Camera CAM-014",
    "description": "Mirrorless camera kit with battery and bag",
    "categories": ["camera"],
    "ownerId": 1
  }'
```

Mixed-case tag searches and owner lookup:

```bash
curl -i "http://localhost:8080/api/profiles/search?tag=MeDiA"
curl -i "http://localhost:8080/api/listings/search?tag=CAMERA"
curl -i "http://localhost:8080/api/listings/by-owner/1"
```

Partial update (`PATCH`) preserving untouched fields and explicit-null check:

```bash
curl -i -X PATCH http://localhost:8080/api/profiles/1 \
  -H "Content-Type: application/json" \
  -d '{"equipmentSummary": "Camera, tripod, and audio equipment"}'

# Rejected with 400 Bad Request
curl -i -X PATCH http://localhost:8080/api/profiles/1 \
  -H "Content-Type: application/json" \
  -d '{"deskName": null}'
```

## Postman Collection

Import `campus-equipment-lending.postman_collection.json` into Postman. The collection uses `baseUrl = http://localhost:8080` and captures `profileId`, `emptyProfileId`, and `itemId` automatically when the profile and listing requests are run in order.

## Verification Results

### Automated Integration Tests

Executed `.\mvnw.cmd test` against local PostgreSQL (`unigear_db` on PostgreSQL 19.0):
- `Tests run: 4, Failures: 0, Errors: 0, Skipped: 0` (`CampusEquipmentLendingApplicationTests`).

### Live API and Restart Persistence Check

Packaged and ran `target/unigear-0.0.1-SNAPSHOT.jar` with `--server.port=8085` (local port `8080` was in use by `httpd`), executed requests against the running server, stopped the JVM process, and restarted a fresh JVM process against the same PostgreSQL database:

- `POST /api/profiles` (`Media Lab Lending Desk`, `media-desk@example.test`) -> `201 Created` (`id: 1`)
- `POST /api/profiles` (`Engineering Workshop Desk`, `workshop-desk@example.test`) -> `201 Created` (`id: 2`)
- `POST /api/listings` (`Camera CAM-014`, `ownerId: 1`) -> `201 Created` (`id: 1`)
- `GET /api/profiles` & `GET /api/listings` -> `200 OK` with DTO fields
- `GET /api/profiles/search?tag=MeDiA` -> `200 OK`, returned profile `1`; `tag=med` -> `200 OK` (`[]`)
- `GET /api/listings/search?tag=CAMERA` -> `200 OK`, returned listing `1`; `tag=drone` -> `200 OK` (`[]`)
- `GET /api/listings/by-owner/1` -> `200 OK` with `Camera CAM-014`; `by-owner/2` -> `200 OK` (`[]`); `by-owner/99999` -> `404 Not Found`
- `PATCH /api/profiles/1` (`equipmentSummary` only) -> `200 OK`, preserved `deskName`, `email`, and `supportedCategories`
- `PATCH /api/profiles/1` (`{"deskName": null}`) -> `400 Bad Request`
- `PUT /api/profiles/2` -> `200 OK`, replaced all editable fields while keeping `id: 2`
- `PATCH /api/listings/1` (`description` only) -> `200 OK`, preserved `assetName`, `categories`, and `ownerId`; `{"assetName": null}` -> `400 Bad Request`
- `POST /api/profiles` (`MEDIA-DESK@EXAMPLE.TEST`) -> `409 Conflict`
- `POST /api/profiles` (blank name, invalid email, empty categories) -> `400 Bad Request`
- `GET /api/profiles/99999` & `POST /api/listings` with `ownerId: 99999` -> `404 Not Found`
- **After JVM restart**: `GET /api/profiles`, `GET /api/listings`, `GET /api/listings/by-owner/1`, and `GET /api/profiles/search?tag=MEDIA` all returned `200 OK` with the persisted and updated records intact.

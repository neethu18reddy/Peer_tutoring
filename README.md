# Peer Tutoring Exchange — Spring Boot Lab 02

REST API for a directory of tutors (`TutorProfile`) and their tutoring offers (`TutoringOffer`), built with **Java 17**, **Spring Boot 4.1.2**, **Spring Web MVC**, and **Spring Data JPA**.

Base package: `edu.sst.peertutoringexchange`  
Entry point: `edu.sst.peertutoringexchange.PeerTutoringExchangeApplication`

---

## 1. Setup & Database Instructions

### Prerequisites
- Java 17+
- Maven Wrapper (`./mvnw` or `.\mvnw.cmd`)
- PostgreSQL (default runtime database) or the included file-backed H2 profile (`h2`) for zero-setup local persistence

### Option A: PostgreSQL (Default)
Create a database and role in PostgreSQL:

```sql
CREATE USER peertutor WITH PASSWORD 'your_local_password_here';
CREATE DATABASE peertutoringexchange OWNER peertutor;
GRANT ALL PRIVILEGES ON DATABASE peertutoringexchange TO peertutor;
```

Copy `.env.example` to `.env` (gitignored) or export environment variables:

```properties
DB_URL=jdbc:postgresql://localhost:5432/peertutoringexchange
DB_USERNAME=peertutor
DB_PASSWORD=your_local_password_here
```

Run the application:

```powershell
.\mvnw.cmd spring-boot:run
```

### Option B: File-Backed H2 (PostgreSQL Compatibility Mode)
To run locally with persistent relational storage in `./data/peertutoring` without a separate PostgreSQL server:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=h2"
```

Hibernate (`spring.jpa.hibernate.ddl-auto=update`) automatically manages the `tutor_profiles`, `tutor_profile_tags`, `tutoring_offers`, and `tutoring_offer_tags` tables.

### Run Tests

```powershell
.\mvnw.cmd test
```

---

## 2. API Endpoints

### Tutor Profiles (`/api/profiles`)

| Method | Endpoint | Controller Method | Description | Status Codes |
|---|---|---|---|---|
| `POST` | `/api/profiles` | `create` | Create a tutor profile | `201`, `400`, `409` |
| `GET` | `/api/profiles` | `findAll` | List all tutor profiles | `200` |
| `GET` | `/api/profiles/{id}` | `findById` | Retrieve profile by ID | `200`, `404` |
| `PUT` | `/api/profiles/{id}` | `replace` | Full replacement of editable fields | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/profiles/{id}` | `patch` | Partial update of supplied fields | `200`, `400`, `404`, `409` |
| `GET` | `/api/profiles/search?tag={tag}` | `searchByTag` | Case-insensitive exact tag search | `200`, `400` |

### Tutoring Offers (`/api/listings`)

| Method | Endpoint | Controller Method | Description | Status Codes |
|---|---|---|---|---|
| `POST` | `/api/listings` | `create` | Create a tutoring offer for an existing profile | `201`, `400`, `404` |
| `GET` | `/api/listings` | `findAll` | List all tutoring offers | `200` |
| `GET` | `/api/listings/{id}` | `findById` | Retrieve listing by ID | `200`, `404` |
| `PUT` | `/api/listings/{id}` | `replace` | Full replacement of editable fields | `200`, `400`, `404` |
| `PATCH` | `/api/listings/{id}` | `patch` | Partial update of supplied fields | `200`, `400`, `404` |
| `GET` | `/api/listings/search?tag={tag}` | `searchByTag` | Case-insensitive exact tag search | `200`, `400` |
| `GET` | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | List all offers owned by `ownerId` (returns `404` if profile missing) | `200`, `404` |

---

## 3. Sample Walkthrough Examples

### Create Tutor Profile (`POST /api/profiles`)
```json
{
  "name": "Asha Rao",
  "email": "asha@example.test",
  "bio": "Teaches Java to beginners",
  "tags": ["java"]
}
```
Response (`201 Created`):
```json
{
  "id": 1,
  "name": "Asha Rao",
  "email": "asha@example.test",
  "bio": "Teaches Java to beginners",
  "tags": ["java"]
}
```

### Create Tutoring Offer (`POST /api/listings`)
```json
{
  "title": "Java collections practice",
  "description": "Beginner exercises on lists and maps",
  "tags": ["collections"],
  "ownerId": 1
}
```
Response (`201 Created`):
```json
{
  "id": 1,
  "title": "Java collections practice",
  "description": "Beginner exercises on lists and maps",
  "tags": ["collections"],
  "ownerId": 1
}
```

### Tag & Owner Lookups
- `GET /api/profiles/search?tag=JaVa` → returns Asha Rao's profile (`200 OK`)
- `GET /api/listings/search?tag=COLLECTIONS` → returns the collections listing (`200 OK`)
- `GET /api/listings/by-owner/1` → returns all listings owned by profile `1` (`200 OK`)
- `GET /api/listings/by-owner/99999` → `404 Not Found`

---

## 4. DTO Design & Update Decisions

Separate DTO classes live in `edu.sst.peertutoringexchange.dto`; JPA entities never cross the service boundary:
- **Create DTOs** (`TutorProfileCreateRequest`, `TutoringOfferCreateRequest`): Exclude generated `id` fields so clients cannot supply database identifiers.
- **Replace DTOs** (`TutorProfileReplaceRequest`, `TutoringOfferReplaceRequest`): Supply the complete editable state for `PUT` while preserving the existing record's generated `id`.
- **Patch DTOs** (`TutorProfilePatchRequest`, `TutoringOfferPatchRequest`): Track field presence via boolean flags set inside JSON setter methods (`hasName()`, `hasBio()`, etc.) to distinguish **omitted fields** from **explicit `null`**.
  - **Omitted fields** leave existing stored values untouched.
  - **Explicit `null` on optional fields**:
    - `TutorProfile.bio: null` clears `bio` to `null`.
    - `tags: null` on either resource clears the tag collection to `[]`.
  - **Explicit `null` on required fields** (`TutorProfile.name`, `TutorProfile.email`, `TutoringOffer.title`, `TutoringOffer.description`, `TutoringOffer.ownerId`): Rejected with `400 Bad Request`.
- **Response DTOs** (`TutorProfileResponse`, `TutoringOfferResponse`): Expose `id` and resource fields cleanly (`TutoringOfferResponse` exposes `ownerId` rather than a nested entity).
- **Tags**: Trimmed and deduplicated case-insensitively on write while preserving first-seen casing; blank tag entries return `400 Bad Request`.
- **Repository Queries**: `TutorProfileRepository.findDistinctByTag` and `TutoringOfferRepository.findDistinctByTag` use custom JPQL with `SELECT DISTINCT` and `LOWER(t) = LOWER(:tag)` bound parameters for exact, case-insensitive tag matching without duplicates.

---

## 5. Verification Results

- **Automated Test Suite (`.\mvnw.cmd test`)**: `12` tests run, `0` failures, `0` errors (`PeerTutoringExchangeApplicationTests`, `TutorProfileControllerTest`, `TutoringOfferControllerTest`, `PeerTutoringExchangeIntegrationTest`).
- **Live API & Restart Persistence Check (`h2` file-backed profile)**:
  - Verified `POST /api/profiles` (`201`), `POST /api/listings` (`201`), mixed-case tag searches (`200`), `GET /api/listings/by-owner/{ownerId}` (`200`), `PATCH` with explicit `bio: null` preserving other fields (`200`), `PUT` full replacement (`200`), duplicate email (`409`), unknown owner (`404`), and invalid input (`400`).
  - Stopped and restarted the application JAR and confirmed `GET /api/profiles/1` and `GET /api/listings/1` returned the updated persisted DTO state (`200 OK`).
- **Postman Collection**: Import [PeerTutoringExchange.postman_collection.json](PeerTutoringExchange.postman_collection.json) to run all endpoints and error cases against `{{baseUrl}}` (`http://localhost:8080`).

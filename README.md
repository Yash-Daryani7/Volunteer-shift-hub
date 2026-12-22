# Volunteer Shift Hub — Lab 02

A Spring Boot REST API for organizer profiles and volunteer shift listings. This submission implements the Lab 02 checkpoint. Publishing, volunteer accounts, sign-ups, capacity limits and notifications are planned for later labs.

## Requirements

- Java 17 or newer
- Maven 3.9 or newer

## Run locally

From this folder, run:

```text
mvn test
mvn spring-boot:run
```

The API listens at http://localhost:8080. H2 stores data in `data/volunteers.mv.db`, so records survive restarts. The application creates the tables automatically. Stop the application before removing the data file to reset the local database.

## Structure

The base package is `edu.sst.volunteershifthub`.

- `entity` — persisted organizer profiles and shift listings
- `repository` — JPA database operations and tag queries
- `service` — validation, mapping, owner lookup and updates
- `controller` — HTTP endpoints
- `dto` — separate create, replace, patch and response records

Each shift has one organizer. An organizer can own many shifts. Tags are stored as collections and normalized to lowercase. Tag searches match a complete tag without case sensitivity. An unknown owner returns 404.

## API

| Method | Path | Purpose |
|---|---|---|
| POST | /api/profiles | Create organizer |
| GET | /api/profiles | List organizers |
| GET | /api/profiles/{id} | Get organizer |
| PUT | /api/profiles/{id} | Replace editable fields |
| PATCH | /api/profiles/{id} | Update supplied fields |
| GET | /api/profiles/search?tag=environment | Search organizers |
| POST | /api/listings | Create shift |
| GET | /api/listings | List shifts |
| GET | /api/listings/{id} | Get shift |
| PUT | /api/listings/{id} | Replace editable fields |
| PATCH | /api/listings/{id} | Update supplied fields |
| GET | /api/listings/search?tag=cleanup | Search shifts |
| GET | /api/listings/by-owner/{ownerId} | List an organizer's shifts |

POST returns 201. Successful reads and updates return 200. Invalid input returns 400, missing records return 404, and duplicate contact emails return 409. Searches without matches return an empty array.

## Demo with Postman

Import `VolunteerShiftHub.postman_collection.json`. Run the requests in order on a fresh database. The collection saves returned IDs for subsequent requests.

Example organizer request body:

```json
{
  "organizationName": "River Cleanup Collective",
  "contactEmail": "river-team@example.test",
  "mission": "Organizes riverside cleanups",
  "causes": ["environment"]
}
```

Example shift request body (replace 1 with the returned organizer ID):

```json
{
  "title": "Riverside sorting shift",
  "description": "Saturday 09:00 at the east entrance",
  "causeTags": ["cleanup"],
  "ownerId": 1
}
```

PUT requires the full editable state. PATCH changes only non-null supplied fields. An omitted field and an explicit null both leave the existing value unchanged. An empty tag array clears the tags.

## Verification checklist

1. Run `mvn test` for the integration test.
2. Create a profile and a listing, then retrieve both.
3. Search with mixed-case tags and check an absent tag.
4. Patch one field and verify the other fields remain unchanged.
5. Replace a record with PUT.
6. Try a duplicate email, an invalid body and an unknown owner.
7. Restart the application and retrieve the records again.

## Submission

Push this folder's contents to your GitHub repository. Include the repository URL and full commit hash in the Lab 02 submission form. Verify the instructor can access the repository.

## Viva preparation

- **Controller** receives HTTP requests and returns responses.
- **Service** applies the application rules and maps DTOs.
- **Repository** provides database access through Spring Data JPA.
- **Entity** represents a persisted record.
- **DTO** defines the request or response data exposed by the API.
- **Many-to-one** means many shifts may reference one organizer.
- **PUT** replaces the editable state. **PATCH** updates selected fields.
- **JPQL** queries entities and their fields. The tag query uses a bound parameter and selects distinct records.

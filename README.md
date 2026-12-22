# Volunteer Shift Hub

Volunteer Shift Hub is a Spring Boot REST API for managing organizer profiles and their volunteer shift listings. This version implements the Lab 02 checkpoint.

## Project features

- Create, list, retrieve, replace and partially update organizer profiles and shift listings.
- Search profiles and listings by a complete tag, ignoring case.
- Retrieve all listings belonging to an existing organizer.
- Persist records in a relational H2 database using Spring Data JPA.
- Validate request fields, reject duplicate contact emails and return 404 for missing records or owners.

Event publishing, volunteer sign-ups, capacity management and notifications belong to later checkpoints.

## Data model

An `OrganizerProfile` contains a generated ID, organization name, contact email, mission and causes. A `VolunteerShift` contains a generated ID, title, description, cause tags and a reference to its organizer.

One organizer can own multiple shift listings. Each listing must reference an existing organizer. Tags are stored as collections and normalized to lowercase.

## Application structure

The base package is `edu.sst.volunteershifthub`.

| Package | Responsibility |
|---|---|
| `entity` | JPA entities and their relationship |
| `repository` | Database access, email lookup, tag search and owner lookup |
| `service` | Business rules, owner lookup and DTO mapping |
| `controller` | REST routes and request validation |
| `dto` | Separate create, replace, patch and response records |

The repositories use Spring Data JPA. Tag searches use a bound JPQL parameter and return distinct records.

## REST endpoints

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/profiles` | Create an organizer |
| GET | `/api/profiles` | List organizers |
| GET | `/api/profiles/{id}` | Retrieve an organizer |
| PUT | `/api/profiles/{id}` | Replace organizer fields |
| PATCH | `/api/profiles/{id}` | Update selected organizer fields |
| GET | `/api/profiles/search?tag=environment` | Search organizers by tag |
| POST | `/api/listings` | Create a shift listing |
| GET | `/api/listings` | List shifts |
| GET | `/api/listings/{id}` | Retrieve a shift |
| PUT | `/api/listings/{id}` | Replace shift fields |
| PATCH | `/api/listings/{id}` | Update selected shift fields |
| GET | `/api/listings/search?tag=cleanup` | Search shifts by tag |
| GET | `/api/listings/by-owner/{ownerId}` | Retrieve an organizer's shifts |

POST returns 201 on creation. Successful reads and updates return 200. Invalid input returns 400, missing records or owners return 404, and duplicate contact emails return 409. Searches with no matches return an empty array.

PUT requires the full editable state. PATCH leaves omitted and null fields unchanged. An empty tag array clears the tags.

## Example requests

Create an organizer with `POST /api/profiles`

```json
{
  "organizationName": "River Cleanup Collective",
  "contactEmail": "river-team@example.test",
  "mission": "Organizes riverside cleanups",
  "causes": ["environment"]
}
```

Create a shift with `POST /api/listings`. Replace `ownerId` with the ID returned by the organizer request.

```json
{
  "title": "Riverside sorting shift",
  "description": "Saturday 09:00 at the east entrance",
  "causeTags": ["cleanup"],
  "ownerId": 1
}
```

The included `VolunteerShiftHub.postman_collection.json` contains requests for both resources. Import it into Postman and set its `baseUrl` variable to the port used by the application.

## Completed checks

- The automated integration test passed with no failures or errors. It covers creation, tag search, a partial update, owner lookup, duplicate email, missing records and invalid input.
- A separate API run confirmed that a PUT update returned the updated listing.
- The updated listing and its owner ID were retrieved after restarting the application with the same file-backed test database.

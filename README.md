# Farm Backend Microservice

Spring Boot microservice to support a farm frontend, with management of:
- Fields (area, map location, boundaries, images)
- Cattle (identity, field assignment, last known map location, images)
- Crops (type, planting date, field association, revenue)

MongoDB is used as the primary datastore.

## Tech
- Java 21
- Spring Boot 3
- MongoDB
- Maven
- OpenAPI (Swagger UI)

## API Overview
- `POST /api/v1/auth/register` (create user + get JWT)
- `POST /api/v1/auth/login` (get JWT)
- `GET/POST /api/v1/fields`
- `GET/PUT/DELETE /api/v1/fields/{id}`
- `POST /api/v1/fields/{id}/images` (multipart image upload)
- `GET/POST /api/v1/cattle`
- `GET/PUT/DELETE /api/v1/cattle/{id}`
- `POST /api/v1/cattle/{id}/move` (move cattle to another field and store movement history)
- `POST /api/v1/cattle/{id}/images` (multipart image upload)
- `GET/POST /api/v1/crops`
- `GET/PUT/DELETE /api/v1/crops/{id}`
- `GET /api/v1/media/{filename}` (serve uploaded image)
- `GET /api/v1/audit-logs` (admin only, list all audit logs)
- `GET /api/v1/audit-logs/user/{username}` (admin only, filter by user)
- `GET /api/v1/audit-logs/endpoint?path=...` (admin only, filter by endpoint)
- `GET /api/v1/audit-logs/method/{method}` (admin only, filter by HTTP method)
- `GET /api/v1/audit-logs/date-range?startTime=...&endTime=...` (admin only, filter by date range)
- `GET /api/v1/audit-logs/user-date-range?username=...&startTime=...&endTime=...` (admin only, filter by user and date)

All endpoints except `/api/v1/auth/**`, Swagger docs, and `GET /api/v1/media/**` require:
- `Authorization: Bearer <accessToken>`

**Audit Logging**:
- Every REST API call is automatically tracked and persisted to MongoDB.
- Tracked data: HTTP method, endpoint path, query string, response status, username, timestamp, response time (ms), client IP.
- Audit logs are queryable via `/api/v1/audit-logs` endpoints (admin access only).

Asset visibility rule:
- Users with `ROLE_ADMIN` can access all fields, cattle, and crops.
- Non-admin users can only access assets created by their own username.

## Run
```bash
mvn spring-boot:run
```

Swagger UI:
- `http://localhost:8080/swagger-ui/index.html`

Static OpenAPI file (resources):
- `src/main/resources/static/swagger/openapi.yaml`
- Served at: `http://localhost:8080/swagger/openapi.yaml`

## Example JSON
Register user:
```json
{
  "username": "farm-admin",
  "password": "MyStrongPass123",
  "roles": ["ADMIN"]
}
```

Login:
```json
{
  "username": "farm-admin",
  "password": "MyStrongPass123"
}
```

Create field:
```json
{
  "name": "North Field",
  "description": "Main grazing area",
  "areaHectares": 12.5,
  "centerLocation": { "latitude": 40.421, "longitude": -8.123 },
  "boundaryCoordinates": [
    { "latitude": 40.420, "longitude": -8.124 },
    { "latitude": 40.422, "longitude": -8.124 },
    { "latitude": 40.422, "longitude": -8.122 }
  ]
}
```

Create cattle:
```json
{
  "tagNumber": "PT-0001",
  "name": "Mimosa",
  "breed": "Holstein",
  "birthDate": "2024-03-18",
  "fieldId": "<fieldId>",
  "lastKnownLocation": { "latitude": 40.421, "longitude": -8.123 }
}
```

Create crop:
```json
{
  "cropType": "CORN",
  "plantDate": "2025-03-18",
  "collectDate": "2025-08-20",
  "fieldId": "<fieldId>",
  "revenue": 12500.00
}
```

Move cattle:
```json
{
  "targetFieldId": "<fieldId>"
}
```

Each cattle response now includes `fieldMovements`, an ordered history of previous field transfers with timestamps and field names/ids.

Each crop response includes `fieldRegistrations`, an ordered history of crop-to-field associations keyed by year.

`revenue` is optional and `collectDate` is optional, but when provided it cannot be earlier than `plantDate`.

Each field response includes `cropRegistrations`, the crop history recorded for that field by year.

Allowed `cropType` enum values: `CORN`, `WHEAT`, `BARLEY`, `SOYBEAN`, `POTATO`, `RICE`, `SUNFLOWER`, `GRASS`, `OTHER`.

## Notes
- Uploaded files are stored on local disk under `uploads/` by default.
- In production, replace local storage with object storage (S3, Azure Blob, etc.) and front with a CDN.
- Replace `app.security.jwt.secret` with an environment-specific value before production rollout.


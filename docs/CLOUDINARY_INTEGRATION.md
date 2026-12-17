# Cloudinary Media Storage — Vivek Tent House Backend

This document is the source of truth for the Cloudinary gallery upload API, environment setup,
Postman testing and deployment notes. The existing Google Drive gallery endpoints are unchanged.

---

## 1. What changed (summary)

- Added official SDK `com.cloudinary:cloudinary-http5:2.7.0` (current stable release at 2026-12-17).
- Added a Spring-managed `CloudinaryConfig` that creates one reusable, HTTPS-only, server-side client.
- Added a dedicated multipart upload endpoint and a multipart replacement endpoint.
- Added `GalleryMediaValidator` — validates extension **and** file signature, rejects empty and
  oversized files, and detects images vs. videos.
- Added `CloudinaryStorageService` — the only component that calls Cloudinary. Uses
  `resource_type=image|video`, unique public IDs, and folders
  `vivek-tent-house/gallery/images` / `vivek-tent-house/gallery/videos`. Videos use chunked upload.
- Extended `GalleryImage` and `GalleryImageResponse` with media metadata; the existing fields and
  all existing routes/JSON DTOs are preserved.
- Added Flyway migration `V14__add_gallery_cloudinary_metadata.sql` (additive only).
- Deletion uses the **stored provider and public ID**, never URL parsing. Legacy Google Drive rows
  are never sent to Cloudinary.

---

## 2. Environment variables

Required — the application fails at startup with a safe message if any are missing:

```text
CLOUDINARY_CLOUD_NAME=
CLOUDINARY_API_KEY=
CLOUDINARY_API_SECRET=
```

Optional overrides:

```text
GALLERY_MAX_IMAGE_SIZE=10485760      # 10 MB
GALLERY_MAX_VIDEO_SIZE=104857600     # 100 MB
GALLERY_UPLOAD_CHUNK_SIZE=10485760   # 10 MB chunks for videos
APP_CORS_ALLOWED_ORIGINS=https://your-frontend.vercel.app
```

### Local (PowerShell)

```powershell
$env:CLOUDINARY_CLOUD_NAME = "your-cloud-name"
$env:CLOUDINARY_API_KEY = "your-api-key"
$env:CLOUDINARY_API_SECRET = "your-api-secret"
$env:JAVA_HOME = "C:\Users\vivek\.jdks\openjdk-25.0.2"
.\mvnw spring-boot:run
```

Never commit these values. Do not create a `.env` file containing real values.

### Railway

1. Open the service → **Variables**.
2. Add `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET`.
3. Add `APP_CORS_ALLOWED_ORIGINS` with the deployed Vercel origin (comma-separated if several).
4. Redeploy. Flyway applies `V14` automatically on startup.

Credentials are only read server-side. No Cloudinary credential, signature, or upload preset is
ever returned by an API or written to logs.

---

## 3. Upload API contract (new)

### `POST /api/v1/gallery/upload`

| Item | Value |
| --- | --- |
| Method | `POST` |
| Endpoint | `/api/v1/gallery/upload` |
| Content-Type | `multipart/form-data` |
| Authorization | `Authorization: Bearer <JWT>` with `ROLE_ADMIN` |
| Success | `201 Created` |

Multipart fields:

| Field | Type | Required | Rules |
| --- | --- | --- | --- |
| `file` | binary | yes | JPG/JPEG/PNG/WEBP images or MP4/MOV/WEBM videos; content signature checked |
| `title` | text | yes | non-blank, max 150 chars |
| `category` | text | yes | one of `WEDDING, RECEPTION, BIRTHDAY, ANNIVERSARY, ENGAGEMENT, BABY_SHOWER, CORPORATE, OTHER` |
| `description` | text | no | max 5000 chars |
| `featured` | text | no | `true` / `false` (default `false`) |
| `displayOrder` | text | no | integer >= 0 (default `0`) |

Size limits: images 10 MB, videos 100 MB. Files above the servlet ceiling (120 MB) are rejected
with `413`. New records are created unpublished; publish them with the existing
`PATCH /api/v1/gallery/admin/{id}/publish` endpoint.

Successful response (same `GalleryImageResponse` shape as all existing gallery endpoints, with
new fields appended):

```json
{
  "id": 42,
  "title": "Wedding Decor",
  "description": "Mandap decoration",
  "category": "WEDDING",
  "imageUrl": "https://res.cloudinary.com/<cloud>/image/upload/v<version>/vivek-tent-house/gallery/images/<uuid>.jpg",
  "driveFileId": null,
  "mediaType": "IMAGE",
  "storageProvider": "CLOUDINARY",
  "cloudinaryPublicId": "vivek-tent-house/gallery/images/<uuid>",
  "format": "jpg",
  "originalFilename": "wedding.jpg",
  "featured": false,
  "published": false,
  "displayOrder": 0,
  "createdAt": "2026-12-17T16:10:00",
  "updatedAt": "2026-12-17T16:10:00"
}
```

For a video, `mediaType` is `VIDEO`, `imageUrl` is the `video/upload` secure URL, and the public ID
is under `vivek-tent-house/gallery/videos/`.

`imageUrl` is deliberately reused as the single URL field in the API contract. For Cloudinary rows
it holds the HTTPS `secure_url`; for legacy rows it still holds the Google Drive display URL.

### `PUT /api/v1/gallery/admin/{id}/media` (replacement, optional)

Same multipart fields; `title` and `category` are optional here (omitted values keep the current
values). Only records with `storageProvider = CLOUDINARY` can be replaced. The old Cloudinary asset
is deleted **after** the new upload and DB update succeed. Legacy Google Drive records are not
modified in place — create a new Cloudinary upload instead.

### Existing endpoints (unchanged)

- `POST /api/v1/gallery` — JSON body, Google Drive URL only (unchanged validation).
- `GET /api/v1/gallery`, `GET /api/v1/gallery/{id}`, `/category/{category}`, `/featured`, `/search` — public.
- `GET /api/v1/gallery/admin`, `GET /api/v1/gallery/admin/{id}`, `PUT /admin/{id}`,
  `DELETE /api/v1/gallery/admin/{id}`, `PATCH /admin/{id}/publish|unpublish|featured|order` — admin only.

---

## 4. Error responses

Consistent envelope for gallery errors:

```json
{
  "timestamp": "2026-12-17T16:10:00",
  "status": 400,
  "error": "Bad Request",
  "message": "File content is not a supported image or video.",
  "path": "/api/v1/gallery/upload"
}
```

| Condition | HTTP | `message` |
| --- | --- | --- |
| Unsupported type / content mismatch / empty file | 400 | descriptive, safe message |
| Missing `title` / `category` / `file` | 400 | `Validation failed` + `fieldErrors` |
| Over configured per-type limit | 413 | `... exceeds the maximum allowed size of ... MB.` |
| Over servlet multipart limit | 413 | `Uploaded file exceeds the maximum allowed request size` |
| Cloudinary upload rejected | 502 | `Media upload failed. Please try again later.` |
| Cloudinary unreachable | 503 | `Media storage is temporarily unavailable. Please try again later.` |
| Cloudinary credentials rejected | 500 | `Media storage authentication failed. Check the server configuration.` |
| Cloudinary delete failed | 502 | `Media deletion failed. Please try again later.` |
| DB constraint violation | 409 | `Gallery operation violates a data integrity constraint` |
| Anonymous / wrong role | 401 / 403 | existing security error handler |

Bean-validation failures additionally include `fieldErrors`, e.g.
`"fieldErrors": {"title": "title is required"}`.

---

## 5. Frontend compatibility

**No frontend change is required to keep working.** Existing GET endpoints still return all
previous fields; five extra fields (`mediaType`, `storageProvider`, `cloudinaryPublicId`, `format`,
`originalFilename`) are additive and ignored by typical JS clients. Existing Google Drive URLs keep
rendering exactly as before, and the old JSON create/update endpoints are untouched.

To offer uploads, the React admin UI only needs a new form that posts `multipart/form-data` to
`/api/v1/gallery/upload` with the fields in section 3. Deletion continues to call the same
`DELETE /api/v1/gallery/admin/{id}`.

Remember to add the Vercel origin to `APP_CORS_ALLOWED_ORIGINS` in Railway; otherwise the browser
will block the multipart request even though the API is correct.

---

## 6. Postman testing

1. Log in with `POST /api/v1/auth/login` and copy the `token` from the response.
2. Create request `POST {{baseUrl}}/api/v1/gallery/upload`.
3. Authorization tab → **Bearer Token** → paste the token.
4. Body tab → **form-data**:
   - `file` — change the row type to **File**, pick a `.jpg` (or `.mp4`).
   - `title` — text, e.g. `Wedding Decor`.
   - `category` — text, e.g. `WEDDING`.
   - `description` — optional text.
   - `featured` — optional text `false`.
   - `displayOrder` — optional text `0`.
5. Send → expect `201` and the JSON in section 3.
6. Verify: `GET {{baseUrl}}/api/v1/gallery/42` returns the record with the HTTPS URL.
7. Delete: `DELETE {{baseUrl}}/api/v1/gallery/admin/42` → `204`; then check the same GET → `404`.
8. Negative checks: repeat the upload with `a)` no file, `b)` a `.exe`, `c)` a `.jpg` renamed HTML
   file, `d)` a >10 MB image / >100 MB video — expect 400/413.
9. Authorization checks: send the upload with no token (401) and with a STAFF token (403).

No real Cloudinary credits are used by automated tests; the smoke test in Postman is the only step
that performs a real upload.

---

## 7. Build / test results

Verified on 2026-12-17 with JDK 25.0.2 and Maven 3.10.0:

```text
mvnw clean package
Tests run: 61, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

The full-context test confirms Flyway migration V14 applies and Hibernate `ddl-auto=validate`
accepts the extended entity. Unit tests mock the Cloudinary SDK.

---

## 8. Workflows

### Upload

1. Validate title/category and the multipart file (signature + size).
2. Stream the file to a temporary file (never fully into heap memory).
3. Upload with a generated public ID and the correct `resource_type`; images use `upload`,
   videos use chunked `uploadLarge`.
4. Persist a new `gallery_images` row with the returned HTTPS `secure_url`, public ID, format,
   original filename, `mediaType=IMAGE|VIDEO`, `storageProvider=CLOUDINARY`.
5. If persistence fails, delete the just-uploaded asset (best effort) and return an error.

### Delete

1. Load the record.
2. If `storageProvider=CLOUDINARY` and a public ID is stored, call `destroy` with the **stored**
   public ID and the **stored** resource type. "not found" counts as success.
3. Only after that succeeds, delete the DB row. A Cloudinary failure keeps the row intact.
4. If `storageProvider=GOOGLE_DRIVE`, skip Cloudinary entirely and delete only the DB row.

---

## 9. Remaining manual configuration / limitations

- Set the three Cloudinary variables locally and in Railway; no real credentials are committed.
- Add the Vercel origin to `APP_CORS_ALLOWED_ORIGINS`.
- Set `JAVA_HOME` to a JDK 25 installation before running Maven (the machine default was JDK 21).
- A real end-to-end Cloudinary upload/delete smoke test in Postman is still required; automated
  tests deliberately mock the SDK and do not use real credentials or credits.
- MOV/WEBM support depends on the Cloudinary account's enabled formats; unsupported formats are
  rejected by Cloudinary with a 502 even if local validation passes.
- HEIC/AVIF are intentionally not supported.
- The pre-existing local datasource password in `application.properties` is unchanged; use
  environment-backed datasource variables in deployed environments.
- An existing modification to `customer/entity/Customer.java` was present before this work and was
  left untouched.
- Rare consistency edge cases: if the DB transaction commit fails after a successful Cloudinary
  `destroy`, the row can reference a deleted asset; if a replacement commit fails, the newly
  uploaded asset can be orphaned. Both are logged and require manual cleanup.

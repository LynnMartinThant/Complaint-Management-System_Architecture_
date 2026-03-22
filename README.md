# ABC Complaint Web Application

Spring Boot web application for submitting and managing customer complaints. It provides a Thymeleaf UI for users and admins, a JSON API for read access with output encoding, and layered security controls (input validation, ownership checks, audit logging, environment-based configuration, bcrypt-ready password hashing).

## Requirements

- **Java** 17+
- **Maven** 3.9+ (or use the included `./mvnw`)
- **MySQL** 8.x with a database (e.g. `complaint_db`) for local runs using the default profile

## Configuration

Database settings are **not** hard-coded for passwords. Set credentials via environment variables or your shell:

| Variable | Purpose |
|----------|---------|
| `SPRING_DATASOURCE_URL` | JDBC URL (default: `jdbc:mysql://localhost:3306/complaint_db`) |
| `SPRING_DATASOURCE_USERNAME` | DB user (default: `root`) |
| `SPRING_DATASOURCE_PASSWORD` | DB password (**required** unless your MySQL user has no password) |

Example:

```bash
export SPRING_DATASOURCE_PASSWORD='your_secure_password'
./mvnw spring-boot:run
```

Optional: create `application-local.properties` (gitignored) for machine-specific overrides—do not commit secrets.

## Build and run

```bash
./mvnw clean package
java -jar target/ABC_FComplaintWebapp-0.0.1-SNAPSHOT.jar
```

Or:

```bash
./mvnw spring-boot:run
```

Application base URL: **http://localhost:8080/**

## Web UI routes

| Path | Description |
|------|-------------|
| `GET /complaints/create` | Create complaint form |
| `POST /complaints/create` | Submit complaint (acting user should match `userId`; see headers below) |
| `GET /complaints/my-complaints/{userId}` | List complaints for that user |
| `GET /complaints/admin/all` | Admin: all complaints (optional `?status=`) |
| `GET /complaints/admin/update/{id}` | Admin: form to update response (UUID `id`) |
| `POST /complaints/admin/update/{id}` | Admin: save response and status |

**`X-User-Id` header:** When present, it identifies the acting user for ownership checks (create and “my complaints”). If omitted, the app falls back to the user id from the form or URL (suitable for demos only; use a gateway or real authentication in production).

## JSON API

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/complaints/{id}` | Returns complaint fields with HTML entity encoding for safe use in non-HTML consumers |

## Case study: implemented security fixes (evidence in repository)

Each row below ties the weakness/fix IDs from the case study table to **real code or configuration** in this repo (not theoretical). **Commit and push** these files to GitHub to satisfy the “visible in the repository” requirement.

### Summary table: fix, ASVS, STRIDE, and files touched

| Fix ID | Weakness ID | Implemented mitigation (D3FEND ref.) | Primary ASVS control (OWASP ASVS 4.x) | STRIDE threat reduced | Files modified or added (evidence) |
|--------|-------------|----------------------------------------|----------------------------------------|-------------------------|-------------------------------------|
| **Fix_001** | Wk_001 | Bcrypt password hashing with salt and work factor (**D3-PH**) | **V2.1** Authentication—passwords verified with approved one-way hashing | **Information disclosure** (credential theft if passwords were stored reversibly); supports resistance to **tampering** of stored credentials | `pom.xml` (dependency `spring-security-crypto`); `src/main/java/com/ABC/ABC_FComplaintWebapp/security/PasswordEncodingService.java`; `src/test/java/com/ABC/ABC_FComplaintWebapp/security/PasswordEncodingServiceTest.java` |
| **Fix_002** | Wk_002 | HTML entity encoding for API-safe complaint fields (**D3-OTV**) | **V5.3** Output encoding and injection prevention | **Tampering** (e.g. XSS altering user-visible content / session context in browsers); limits injection impact in JSON consumers | `src/main/java/com/ABC/ABC_FComplaintWebapp/security/OutputEncodingUtil.java`; `ComplaintSafeResponse.java`; `controller/ComplaintApiController.java`; `src/main/resources/templates/my-complaints.html` (explicit null-safe conditions compatible with Spring 7 / safe `th:text` output) |
| **Fix_003** | Wk_003 | UUID identifiers + service-layer ownership checks (**D3-AAC**) | **V4.1** General access control design; **V4.2** Operation-level access enforcement | **Information disclosure** (enumeration/guessing of records); **elevation of privilege** (IDOR when acting user ≠ owner) | `src/main/java/com/ABC/ABC_FComplaintWebapp/model/Complaint.java`; `repositories/ComplaintRepo.java`; `service/ComplaintService.java`; `controller/ComplaintController.java`; `src/main/resources/templates/my-complaints.html`; Thymeleaf admin templates under `templates/` bind `complaint.id` into URLs (UUID at runtime); tests under `src/test/java/...` updated for UUID and ownership APIs |
| **Fix_004** | Wk_004 | Structured audit logging for complaint operations (**D3-LM**) | **V7.1** Log content—security events including user context | **Repudiation** (accountability for create/read/update paths logged with user id, action, resource id, timestamp) | `src/main/java/com/ABC/ABC_FComplaintWebapp/service/ComplaintService.java` (logger `SECURITY_AUDIT_COMPLAINT` and `audit(...)` calls on service entry points) |
| **Fix_005** | Wk_005 | Secrets and DB settings from environment (**D3-SCF**) | **V14.2** Configuration—no default credentials in application configuration; align with **V8** / deployment hardening | **Information disclosure** (secrets in repo or images); **tampering** (easier pivot if static credentials leak) | `src/main/resources/application.properties` (`SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` placeholders) |

### Additional control aligned with the case study (input / domain validation)

| Label | Implemented mitigation | ASVS | STRIDE | Files |
|-------|------------------------|------|--------|--------|
| **Fix F1 / W1** (server-side validation) | Trim / null-byte removal, allow-listed category and status (**D3-DLV**) | **V5.1** Input validation | **Tampering** (unexpected or malicious field content); **injection** classes of abuse at persistence boundary | `src/main/java/com/ABC/ABC_FComplaintWebapp/security/InputSanitizationUtil.java`; `service/ComplaintService.java` (calls on create/update) |

### How to cite “clear evidence” in the codebase

- **Fix_001:** See `PasswordEncodingService.encodePassword` / `matches` and `BCryptPasswordEncoder(12)` in `PasswordEncodingService.java`.
- **Fix_002:** See `OutputEncodingUtil.htmlEscape` and `toSafeApiResponse`; `ComplaintApiController.getById` returns `ComplaintSafeResponse`.
- **Fix_003:** See `Complaint.id` as `UUID` with `@JdbcTypeCode(SqlTypes.VARCHAR)`; `ComplaintService.createComplaint` / `getComplaintsByUserId` ownership checks; `ComplaintController.resolveActingUserId` and `X-User-Id` header handling.
- **Fix_004:** Search for `SECURITY_AUDIT_COMPLAINT` and `audit(` in `ComplaintService.java`.
- **Fix_005:** See commented block and `${SPRING_DATASOURCE_*}` entries in `application.properties`.

### GitHub submission checklist

1. **Modify** the application source as in the table (already reflected in this tree).
2. **Evidence:** Use the file lists above in your report; optionally run `git status` / `git diff` to list what you commit.
3. **Commit** all listed paths and **push** to your GitHub remote so assessors can browse the same files.

## Security features (summary)

- **Password hashing (bcrypt):** `PasswordEncodingService` for future or auxiliary credential storage (`spring-security-crypto`).
- **Server-side input validation / sanitization:** Plain-text fields normalized before persistence; categories and statuses allow-listed where applicable.
- **Resource IDs:** Complaints use UUID primary keys to reduce guessable sequential identifiers.
- **Ownership:** Service layer requires the acting user to match the complaint owner for create and per-user listing.
- **Audit logging:** Logger name `SECURITY_AUDIT_COMPLAINT` records action, user id, resource id, timestamp, and detail for service operations.
- **Configuration:** Datasource credentials supplied via environment (see above).

Structured audit lines use SLF4J; tune `logging.level` for `SECURITY_AUDIT_COMPLAINT` if you need quieter or more verbose output.

## Tests

```bash
# Unit and slice tests (in-memory H2 where applicable; no MySQL required)
./mvnw test -Dtest='!ComplaintIntegrationTest'
```

Integration tests that target MySQL (`ComplaintIntegrationTest`) expect a running database and the `test` profile (`src/test/resources/application-test.properties`). Run them when MySQL is available:

```bash
./mvnw test -Dtest=ComplaintIntegrationTest
```

## Project layout (main)

- `src/main/java/.../controller` — MVC controllers and REST API
- `src/main/java/.../service` — Domain logic, validation, audit hooks
- `src/main/java/.../security` — Output encoding, input helpers, password encoding
- `src/main/java/.../model` — JPA entities
- `src/main/resources/templates` — Thymeleaf HTML

## License

See repository or team policy for license terms.

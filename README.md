# CourseHub QA — Testing, Debugging & API Validation

A separate QA release of the CourseHub course enrollment application (different from MeetSpace and ServiceDesk). It combines a responsive HTML/CSS/JavaScript browser dashboard, Spring Boot REST APIs, Spring Data JPA/Hibernate, H2 persistence, BCrypt password hashing, role-based permissions and automated testing.

## Run in VS Code (Windows)

Extract the ZIP and open **CourseHubQA**, the folder containing pom.xml.

### 1. Test before running the application
Run each command separately in the VS Code PowerShell terminal:

    .\test-backend.bat
    .\test-frontend.bat

The backend script uses Maven from PATH or the previously installed Windows Maven 3.9.9 path. It runs `clean verify`, including all JUnit and integration tests and JaCoCo reporting. The frontend script uses Node.js (no npm installation). Optional independent policy checks (Java and Python):

    .\test-domain.bat

Java 17/21/25: Spring Boot 3.5.16, Mockito 5.20.0, Byte Buddy 1.17.8, JaCoCo 0.8.14. The test design avoids mocking concrete Java classes (the class-mocking issue previously seen in MeetSpaceQA on JDK 25). MockMvc is a real Spring MVC test harness, not a mocked domain model. Actual full Maven execution on Java 25 must be verified on your computer.

### 2. Run the application
Use two different local passwords, each 12 or more characters and at most 72 UTF-8 bytes. In PowerShell:

    $admin = Read-Host "Choose admin password" -AsSecureString
    $env:APP_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new("", $admin).Password
    $registrar = Read-Host "Choose registrar password" -AsSecureString
    $env:APP_REGISTRAR_PASSWORD = [System.Net.NetworkCredential]::new("", $registrar).Password
    .\run.bat

Wait for "Started CourseHubApplication". Open **http://localhost:8086/**. Sign in as **admin** or **registrar** with the corresponding password. There is no separate frontend server and no npm build. Fresh database includes four students, three instructors, three courses and five enrollments.

The passwords are not stored in the repository. The server is loopback-only by default; the in-memory accounts use BCrypt. Stop the server with Ctrl+C.

## Roles and API

| Resource/action | ADMIN | REGISTRAR |
|---|---|---|
| View/search courses, students, instructors, enrollments | Yes | Yes |
| Update master data | Yes | No |
| Enroll and cancel | Yes | Yes |
| Record grades | Yes | No |

| HTTP | Route |
|---|---|
| GET | /api/health (public) |
| GET | /api/session (role and CSRF token) |
| GET | /api/summary |
| GET, POST | /api/students, /api/instructors, /api/courses |
| GET, PUT, DELETE | /api/students/{id}, /api/instructors/{id}, /api/courses/{id} |
| GET | /api/courses/availability |
| GET, POST | /api/enrollments |
| GET, DELETE | /api/enrollments/{id} |
| PATCH | /api/enrollments/{id}/grade |

Requests use structured DTOs and return status codes 200, 201, 204, 400, 401, 403, 404 and 409. CSRF is enabled for mutations. API accepts Basic credentials for local Postman use and form-login sessions for the dashboard.

## Tests and QA evidence

- Unit: enrollment rules, invalid capacities and grade limits, entity update atomicity.
- Service + integration: JPA CRUD, database conflicts, rollback, pagination, relationship queries, concurrent last-seat enrollment.
- API: normal, malformed, extra fields, fractional grades, authorization, invalid credentials, CSRF.
- Frontend: permission presentation, number boundaries, query encoding, request headers, error and 204 handling.

Actual independently compiled Java policy probe: 11 passed and 2 failed before; **13 passed and 0 failed after**. Node tests: **8 passed and 0 failed**. The Maven suite contains 31 planned JUnit test invocations. Full Spring/Maven, Postman, UI browser rendering, and coverage are pending local execution (Maven and dependencies were not available here); no pass or coverage claim is made for those.

After successful verify, inspect `target/surefire-reports` and open `target/site/jacoco/index.html`. Tests use isolated in-memory H2 databases, not the application database.

## Postman

Import `docs/CourseHubQA.postman_collection.json`, fill in adminPassword and registrarPassword collection variables locally, and clear cookies for localhost:8086 before the run. Run all 37 requests in order. Authentication is Basic; the collection fetches the CSRF token from the session API and preserves cookies. The run creates temporary data, checks invalid and forbidden requests, then cleans up. Do not export passwords. If a failure occurs, inspect its actual response and correct before continuing.

## Database

H2 creates coursehub-qa-db.mv.db in the application directory. Demo seed runs only on an empty database. Default server port 8086, configured through PORT. DB_URL, DB_USERNAME, DB_PASSWORD and APP_SEED_DEMO are configurable. Avoid deleting the live database. Production deployment would require HTTPS, managed identity, database migration and security review.

The service locks the course row before checking availability, inserting, cancelling or changing capacity. Composite uniqueness avoids duplicate enrollments. Relationships are LAZY and list methods fetch to-one relationships via entity graphs. Report uses a grouped aggregate query and pagination. See test plan and defect log.

## GitHub submission

Create an empty GitHub repository named CourseHubQA, then run:

    git init
    git add .
    git commit -m "CourseHub testing debugging and API validation"
    git branch -M main
    git remote add origin https://github.com/udaykumaroggu/CourseHubQA.git
    git push -u origin main

If origin already exists: `git remote set-url origin https://github.com/udaykumaroggu/CourseHubQA.git`. GitHub Actions runs Java/Node tests and uploads test/coverage artifacts. The project is ready to upload, not already published.

## Documentation
- docs/TEST_PLAN.md
- docs/TEST_CASES.csv
- docs/DEFECT_LOG.md
- docs/VALIDATION.md
- docs/PROJECT_REPORT.md
- docs/evidence/ (actual output)

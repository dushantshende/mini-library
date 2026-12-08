# Mini Library Manager (Spring Boot + HTML/JS)

## Run locally
1. Install JDK 17+, Maven (or use IntelliJ), MySQL.
2. Set DB password: edit `src/main/resources/application.properties` or env `DB_PASSWORD`.
3. Run `LibraryApplication` (or `mvn spring-boot:run`).
4. Open http://localhost:8080 , register (first user = Admin).

## API
- POST /api/auth/register, GET /api/auth/me
- GET /api/books?q= | POST, PUT /{id}, DELETE /{id} (Admin)
- POST /api/issues/{bookId} | POST /api/issues/{id}/return | GET /api/issues/my

## Deploy (Render + free PostgreSQL e.g. Supabase/Neon)
Use the Dockerfile. Environment variables:
- SPRING_PROFILES_ACTIVE=prod
- DB_URL=jdbc:postgresql://HOST:5432/DBNAME?sslmode=require
- DB_USER, DB_PASSWORD

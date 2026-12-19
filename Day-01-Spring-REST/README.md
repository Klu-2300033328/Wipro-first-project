# Day 01 — Spring Boot Setup & REST API

## What Was Covered
- Configured the Spring Boot `3.2.5` Maven project (Java 17 target) with Web, Data JPA, Validation, and H2 dependencies.
- Added file-based H2 database configuration and enabled the H2 web console (`/h2-console`).
- Built the `StudentController` REST API supporting full CRUD operations and search queries.

## Files Included
- `pom.xml`
- `src/main/java/com/example/studentmanagement/StudentManagementApplication.java`
- `src/main/java/com/example/studentmanagement/controller/StudentController.java`
- `src/main/resources/application.properties`

## REST Endpoints
- `GET /api/students?q=text` — list all students or filter by query
- `GET /api/students/{id}` — get a student by ID
- `POST /api/students` — create a new student (returns `201 Created` or `409 Conflict` for duplicate email)
- `PUT /api/students/{id}` — update an existing student
- `DELETE /api/students/{id}` — delete a student (returns `204 No Content`)

## Screenshots
Place API/browser screenshots for Day 01 inside `screenshots/`.

## Running the Full App
From the repository root:
```bash
cd student-management
mvn spring-boot:run
```

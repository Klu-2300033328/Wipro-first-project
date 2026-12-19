# Day 02 — Spring Data JPA & H2 Data Seeding

## What Was Covered
- Designed the `Student` JPA entity mapped to the `students` table with unique email constraint and Bean Validation rules (`@NotBlank`, `@Email`, `@Min`/`@Max`, `@DecimalMin`/`@DecimalMax`).
- Created `StudentRepository` extending `JpaRepository<Student, Long>` with case-insensitive duplicate-email checks and a custom JPQL `search` query across first name, last name, email, and course.
- Added `DataLoader` (`CommandLineRunner`) to seed 8 sample student records (plus the default admin account) on first launch against an empty database.

## Files Included
- `src/main/java/com/example/studentmanagement/model/Student.java`
- `src/main/java/com/example/studentmanagement/repository/StudentRepository.java`
- `src/main/java/com/example/studentmanagement/DataLoader.java`

## Database Details
- File-based H2 database stored at `./data/studentdb`
- Console URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:file:./data/studentdb`, user `sa`, empty password

## Screenshots
Place H2 console or seeded data screenshots inside `screenshots/`.

## Running the Full App
From the repository root:
```bash
cd student-management
mvn spring-boot:run
```

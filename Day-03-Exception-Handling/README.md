# Day 03 — Global Exception Handling & Validation

## What Was Covered
- Added centralized REST exception handling using `@RestControllerAdvice` in `GlobalExceptionHandler`.
- Handled `MethodArgumentNotValidException` to return HTTP `400 Bad Request` with a clear top-level `message` and field-level error map (`fields`) consumed directly by the frontend forms.
- Handled `ResponseStatusException` so API errors (`401`, `404`, `409`) return consistent JSON `{ "message": "..." }` payloads instead of default HTML error pages.

## Files Included
- `src/main/java/com/example/studentmanagement/controller/GlobalExceptionHandler.java`

## Example Error Payload
```json
{
  "message": "Please fix the highlighted fields",
  "fields": {
    "email": "Enter a valid email address",
    "gpa": "GPA must be between 0 and 10"
  }
}
```

## Screenshots
Place validation / error response screenshots inside `screenshots/`.

## Running the Full App
From the repository root:
```bash
cd student-management
mvn spring-boot:run
```

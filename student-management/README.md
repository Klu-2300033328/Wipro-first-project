# Student Management (Spring Boot + vanilla JS)

Requirements: JDK 17+ and Maven 3.8+ (or open the folder in IntelliJ / Eclipse / VS Code).

Run:
    mvn spring-boot:run

Open http://localhost:8080

REST API
    GET    /api/students?q=text
    GET    /api/students/{id}
    POST   /api/students
    PUT    /api/students/{id}
    DELETE /api/students/{id}

Database: file-based H2 in ./data (console at /h2-console, JDBC URL jdbc:h2:file:./data/studentdb, user sa, empty password).
To use MySQL instead, swap the H2 dependency in pom.xml and edit application.properties.

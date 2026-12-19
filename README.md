# Wipro First Project — Student Management (Spring Boot + Vanilla JS)

Daily submission repository structured following the WTN FullStack Practice format, dividing the completed **Student Management** application into 5 focused daily milestones (`Day-01` through `Day-05`).

## Repository Structure

```text
Wipro-first-project/
├── Day-01-Spring-REST/                 # Spring Boot setup, config & Student REST controller
│   ├── src/
│   ├── screenshots/
│   └── README.md
├── Day-02-Spring-Data-JPA/             # Student JPA entity, repository search & sample data loader
│   ├── src/
│   ├── screenshots/
│   └── README.md
├── Day-03-Exception-Handling/          # Global validation & REST error handling
│   ├── src/
│   ├── screenshots/
│   └── README.md
├── Day-04-Frontend-Dashboard/          # Responsive Student Management web UI (HTML/CSS/JS)
│   ├── src/
│   ├── screenshots/
│   └── README.md
├── Day-05-Authentication-And-Login/    # User accounts, PBKDF2 hashing, auth filter & login page
│   ├── src/
│   ├── screenshots/
│   └── README.md
└── student-management/                 # Complete runnable Maven/Spring Boot application
```

## Run the Complete Application

Requirements: JDK 17+ and Maven 3.8+.

```bash
cd student-management
mvn spring-boot:run
```

Open **http://localhost:8080** in your browser (redirects to `/login.html` until signed in).

- **Demo Admin Login:** `admin@campus.edu` / `admin123`
- **H2 Console:** http://localhost:8080/h2-console (`jdbc:h2:file:./data/studentdb`, user `sa`, empty password)
- **API Endpoints:**
  - `POST /api/auth/login`, `POST /api/auth/register`, `POST /api/auth/logout`, `GET /api/auth/me`
  - `GET /api/students?q=text`, `GET /api/students/{id}`, `POST /api/students`, `PUT /api/students/{id}`, `DELETE /api/students/{id}`

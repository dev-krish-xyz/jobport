# JobPort — Full Stack Job Portal

**Academic Project | Spring Boot + Thymeleaf + MySQL**

A clean, modern job portal web application connecting students with recruiters. Built with Java Spring Boot, MVC architecture, and a premium glassmorphism UI.

---

## Tech Stack

| Layer       | Technology                    |
|-------------|-------------------------------|
| Language    | Java 17                       |
| Framework   | Spring Boot 3.2               |
| MVC / View  | Spring MVC + Thymeleaf        |
| ORM         | Spring Data JPA / Hibernate   |
| Database    | MySQL 8                       |
| Security    | BCrypt (spring-security-crypto) + Session Auth |
| Frontend    | HTML5, CSS3, Bootstrap 5, Vanilla JS |
| Build Tool  | Maven                         |

---

## Features

### Student
- Register / Login
- Browse and search jobs (keyword + job type filter)
- View job details
- Apply with resume upload + cover letter
- Dashboard: view all applications with status

### Recruiter
- Post new jobs
- Edit / delete job listings
- View all received applications
- Update application status (Pending → Accepted/Rejected)

### Admin
- Admin panel with platform statistics
- View and delete any user
- Toggle job active/inactive status
- Delete any job

---

## Project Structure

```
src/main/java/com/jobport/
├── config/
│   ├── DataInitializer.java   ← Seeds demo data on startup
│   └── WebConfig.java         ← MVC config, interceptors, static resources
├── controller/
│   ├── HomeController.java
│   ├── AuthController.java
│   ├── JobController.java
│   ├── DashboardController.java
│   └── AdminController.java
├── interceptor/
│   └── AuthInterceptor.java   ← Session-based auth guard
├── model/
│   ├── User.java
│   ├── Job.java
│   ├── Application.java
│   ├── Role.java
│   ├── JobType.java
│   └── ApplicationStatus.java
├── repository/
│   ├── UserRepository.java
│   ├── JobRepository.java
│   └── ApplicationRepository.java
└── service/
    ├── UserService.java
    ├── JobService.java
    └── ApplicationService.java

src/main/resources/
├── templates/
│   ├── index.html
│   ├── auth/        (login, register)
│   ├── jobs/        (list, detail, post, edit)
│   ├── dashboard/   (student, recruiter)
│   ├── admin/       (panel)
│   └── fragments/   (navbar, footer)
├── static/
│   ├── css/style.css
│   └── js/main.js
└── application.properties
```

---

## Database Schema

Three main tables: `users`, `jobs`, `applications`

```
users ──┐
        ├─< jobs ──< applications
users ──┘
```

- `users.role` = STUDENT | RECRUITER | ADMIN
- `jobs.job_type` = FULL_TIME | PART_TIME | INTERNSHIP | CONTRACT | REMOTE
- `applications.status` = PENDING | REVIEWED | ACCEPTED | REJECTED

---

## Setup & Run

### Prerequisites
- Java 17+
- MySQL 8.0+
- Maven 3.8+

### Step 1: Create Database

```sql
CREATE DATABASE jobport_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### Step 2: Configure Database

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/jobport_db?useSSL=false&serverTimezone=UTC
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### Step 3: Run the Application

```bash
# Clone and enter project directory
cd jobport

# Build and run
mvn spring-boot:run
```

### Step 4: Access the App

Open browser → `http://localhost:8080`

Tables are auto-created by Hibernate (`spring.jpa.hibernate.ddl-auto=update`).
Demo data is seeded automatically on first startup.

---

## Demo Credentials

| Role      | Email                    | Password      |
|-----------|--------------------------|---------------|
| Admin     | admin@jobport.com        | admin123      |
| Recruiter | recruiter@techcorp.com   | recruiter123  |
| Student   | student@test.com         | student123    |

---

## Key Design Decisions

| Decision | Reason |
|----------|--------|
| No Spring Security | Simpler session-based auth easier to understand for viva |
| BCryptPasswordEncoder | Industry-standard password hashing |
| Thymeleaf fragments | Reusable navbar/footer components |
| `@PrePersist` for timestamps | Auto-set createdAt without manual code |
| `CommandLineRunner` for seed | Demo data loads automatically on first run |
| File upload to local disk | Simple; no cloud dependency for academic setup |

---

## Architecture Flow

```
Browser Request
    ↓
AuthInterceptor (check session)
    ↓
@Controller → @Service → @Repository → MySQL
    ↑
Thymeleaf Template (HTML rendered server-side)
    ↑
Browser Response
```

---

## Viva Talking Points

1. **MVC Pattern**: Controller handles HTTP, Service has business logic, Repository does DB
2. **Session Auth**: `HttpSession` stores userId after login; `AuthInterceptor` checks it on every protected request
3. **BCrypt**: One-way hash; never store plain passwords; `matches()` compares hash
4. **JPA Relationships**: `@ManyToOne` between Application→Job and Application→User; lazy loading avoids N+1
5. **JPQL Query**: Custom search query in `JobRepository` uses `LOWER()` for case-insensitive search
6. **Form Validation**: `@Valid` + `BindingResult` + `@NotBlank/@Email` annotations from Jakarta Validation
7. **File Upload**: `MultipartFile` in controller, stored to disk, path saved in DB

---

## Screenshots

(Run the app and capture these pages for submission)
- `/` — Home with featured jobs
- `/jobs` — Browse/search jobs
- `/jobs/{id}` — Job detail + apply modal
- `/dashboard/student` — Student applications
- `/dashboard/recruiter` — Recruiter job management
- `/admin` — Admin panel

---

*Built for academic submission. Clean code, beginner-friendly architecture.*

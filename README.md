# AI-Powered College Complaint Management System

Full-stack **College Complaint Management System** built with **Java 17**, **Spring Boot 3.2**, **Spring Security**, **Spring Data JPA / Hibernate**, **MySQL**, and the integrated **HTML5 / CSS3 / JavaScript (Fetch API)** frontend.

## Architecture & Project Structure

- `src/main/java/com/college/complaint/`
  - `controller/` — REST Controllers (`AuthController`, `UserController`, `ComplaintController`, `MessageController`, `LocationController`, `AdminController`, `DashboardController`)
  - `service/` — Business logic & AI analyzer (`AuthService`, `UserService`, `ComplaintService`, `MessageService`, `LocationService`, `CategoryService`, `DashboardService`, `AiComplaintAnalyzerService`)
  - `repository/` — Spring Data JPA repositories
  - `entity/` — JPA entities (`User`, `Complaint`, `Message`, `Location`, `ComplaintCategory`)
  - `dto/request/` & `dto/response/` — Clean request/response DTOs
  - `enums/` — `Role` (`STUDENT`, `SOLVER`, `ADMIN`), `SolverType` (`ELECTRICIAN`, `PLUMBER`, `CARETAKER`, `WARDEN`), `ComplaintStatus` (`PENDING`, `IN_PROGRESS`, `RESOLVED`, `ESCALATED`)
  - `security/` — Session-based Spring Security configuration, `BCryptPasswordEncoder`, RBAC
  - `exception/` — Custom domain exceptions & `GlobalExceptionHandler`
  - `config/` — `CorsConfig`, `WebConfig`, `DataInitializer`
- `src/main/resources/`
  - `application.properties` — MySQL datasource & Spring Boot configuration
  - `database.sql` — MySQL schema & reference seed data
  - `static/` — Integrated HTML (`pages/`), CSS (`css/`), and JavaScript (`js/`) frontend

## Database Setup (MySQL)

1. Ensure MySQL Server 8.0 is running on `localhost:3306`.
2. Update `spring.datasource.username` and `spring.datasource.password` in `src/main/resources/application.properties` (or set `DB_USERNAME` and `DB_PASSWORD` environment variables).
3. Optional manual SQL setup: execute `src/main/resources/database.sql` in MySQL Workbench. Otherwise Hibernate creates/updates tables automatically and `DataInitializer` seeds default accounts, campus locations, and categories on first startup.

## Default Seeded Accounts (for Testing)

| Role | Email | Password | Specialization |
| --- | --- | --- | --- |
| ADMIN | `admin@college.com` | `Admin@123` | - |
| SOLVER | `electrician@college.com` | `Solver@123` | `ELECTRICIAN` |
| SOLVER | `plumber@college.com` | `Solver@123` | `PLUMBER` |
| SOLVER | `caretaker@college.com` | `Solver@123` | `CARETAKER` |
| SOLVER | `warden@college.com` | `Solver@123` | `WARDEN` |
| STUDENT | `aman@college.edu` | `Student@123` | Roll: `CS2024001` |

## Running the Application

Run via Maven or your IDE (`CollegeComplaintApplication.java`), then open:
`http://localhost:8080/`

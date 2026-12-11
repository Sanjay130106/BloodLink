# BloodLink — Blood Donation & Emergency Assistance Platform

> **Project Status: Work in Progress (Active Development)**
> BloodLink is an unfinished full-stack application currently published to share ongoing engineering progress. Authentication and donor profile management are implemented, donor verification is partially scaffolded at the schema/entity layer, and emergency blood requests, donor search/matching, and verification workflows are still under development.

---

## Project Overview

BloodLink is designed to connect blood donors, recipients, and administrators on a unified platform for emergency blood assistance. The current codebase establishes the decoupled React + Spring Boot architecture, stateless JWT security, Flyway-managed MySQL persistence, and initial donor profile workflows.

---

## Technology Stack

| Layer | Technology | Version / Configuration |
| :--- | :--- | :--- |
| **Frontend** | React, JavaScript, HTML5, CSS3 | React 18.3.1, Webpack 5.98.0, Babel 7 (Non-Vite setup) |
| **Backend** | Java, Spring Boot, Maven | Spring Boot 3.4.3, Java 21 target (`maven.compiler.release=21`) |
| **Security** | Spring Security, JJWT, BCrypt | Stateless JWT (`jjwt` 0.12.6), BCrypt password hashing |
| **Database** | MySQL, Spring Data JPA, Flyway | MySQL 8.0 (`bloodlink_db`), Flyway SQL migrations, HikariCP |
| **Testing** | JUnit 5, Spring MockMvc, H2 | `spring-boot-starter-test`, H2 in MySQL compatibility mode |

---

## Current Architecture

```text
React Frontend (Port 3000, Webpack DevServer)
   │  /api/* proxy (webpack.config.js)
   ▼
Spring Boot REST API (Port 8080)
   ├── SecurityConfig (Stateless JWT + CORS + BCrypt + Role Rules)
   ├── Controllers (HealthController, AuthController, DonorProfileController)
   ├── Services (AuthService, DonorProfileService)
   ├── Repositories (Spring Data JPA)
   └── Flyway Migrations (V1, V2)
         │
         ▼
MySQL 8.0 Database (bloodlink_db)
```

### Repository Structure

```text
BloodLink/
├── .env.example                                   # Environment variable template
├── .gitignore                                     # Excludes build artifacts, dependencies, secrets, backups
├── README.md                                      # Project documentation
├── database/
│   └── init-db.sql                                # Database creation script (bloodlink_db)
├── backend/
│   ├── pom.xml                                    # Maven configuration (Spring Boot 3.4.3, Java 21)
│   └── src/
│       ├── main/
│       │   ├── java/com/bloodlink/
│       │   │   ├── BloodLinkApplication.java
│       │   │   ├── config/                        # SecurityConfig, CorsConfig, AdminBootstrapRunner
│       │   │   ├── controller/                    # HealthController, AuthController, DonorProfileController
│       │   │   ├── dto/                           # Auth & DonorProfile request/response DTOs
│       │   │   ├── entity/                        # User, DonorProfile, HealthDeclaration, Verification*
│       │   │   ├── enums/                         # Role, AccountStatus, BloodGroup, Verification*
│       │   │   ├── exception/                     # GlobalExceptionHandler
│       │   │   ├── repository/                    # JPA repositories
│       │   │   ├── security/                      # JwtTokenProvider, JwtAuthenticationFilter, handlers
│       │   │   └── service/                       # AuthService, DonorProfileService
│       │   └── resources/
│       │       ├── application.properties         # Core config (reads env vars)
│       │       ├── application-mysql.properties.example
│       │       └── db/migration/
│       │           ├── V1__create_users_and_donor_profiles.sql
│       │           └── V2__add_donor_verification.sql
│       └── test/
│           ├── java/com/bloodlink/BloodLinkApplicationTests.java
│           └── resources/application.properties   # H2 MySQL-mode test config
└── frontend/
    ├── package.json
    ├── webpack.config.js                          # Webpack 5 + DevServer /api proxy to :8080
    ├── public/index.html
    └── src/
        ├── App.js / App.css
        ├── index.js / index.css
        ├── components/                            # Navbar, AuthModal, DonorDashboard
        ├── context/AuthContext.js                 # Auth state & token lifecycle
        └── services/api.js                        # Fetch API wrapper
```

---

## Feature Implementation Status

### Implemented Features
- **System Health & Diagnostics:** `GET /api/health` endpoint reporting service status, Java/OS metadata, and live MySQL connection verification (`SELECT 1`), paired with a React System Health dashboard tab and JSON inspector.
- **User Authentication & Role Sanitization:**
  - `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/logout`, and `GET /api/auth/me`.
  - BCrypt password hashing and stateless JWT authentication (`JwtTokenProvider`, `JwtAuthenticationFilter`, `JwtAuthenticationEntryPoint`).
  - Public registration restricts self-selected roles to `ROLE_DONOR` or `ROLE_RECIPIENT` (cannot self-assign `ROLE_ADMIN`).
  - Frontend `AuthModal` and `AuthContext` with `localStorage` token persistence.
- **Donor Profile Management:**
  - `GET /api/donor-profile/me`, `POST /api/donor-profile`, `PUT /api/donor-profile`, and `PATCH /api/donor-profile/availability`.
  - Flyway `V1` schema for `users` and `donor_profiles`.
  - React `DonorDashboard` supporting profile creation, editing, availability toggling, and emergency contact consent.

### Partially Implemented Features (Under Development)
- **Donor Verification Foundation (Backend Schema & Entities Only):**
  - Flyway `V2__add_donor_verification.sql` adds verification columns to `donor_profiles` and creates `health_declarations`, `verification_documents` (`LONGBLOB`), and `verification_review_history`.
  - JPA entities, enums, and repositories (`HealthDeclaration`, `VerificationDocument`, `VerificationReviewHistory`, `VerificationStatus`, `VerificationEventType`) and `verificationStatus`/`reviewReason` fields on `DonorProfileResponse`.
  - `SecurityConfig` defines route guards for `/api/verification/**` (`ROLE_DONOR`) and `/api/admin/**` (`ROLE_ADMIN`), plus `JwtAccessDeniedHandler`.
  - `AdminBootstrapRunner` provides dev/local-profile-only admin creation via environment variables (explicitly blocked if `prod` or `production` profile is active).
  - *Not yet built:* Verification submission endpoints, document upload/download endpoints, admin review endpoints/services, and verification/admin frontend UI.

### Planned / Not Yet Implemented Features
- Complete donor verification workflow (API controllers, services, document handling, and admin review UI).
- Emergency blood request creation, tracking, and fulfillment workflows.
- Donor search and matching by blood group, location, availability, and verification status.
- Dedicated recipient dashboard and workflows (recipients can currently register/login, but the UI only displays `DonorDashboard`).
- Real-time notifications / alerts.

---

## Environment Variable Configuration

Copy `.env.example` for reference or set variables directly in your shell before running the backend. Never commit real credentials or secrets.

| Variable | Required | Default | Description |
| :--- | :--- | :--- | :--- |
| `JWT_SECRET` | **Yes** (Backend) | *None* | Signing key for JWTs (minimum 32 characters / 256 bits). Application fails to start if omitted. |
| `SPRING_DATASOURCE_PASSWORD` | **Yes** (MySQL) | Empty | MySQL user password. |
| `SPRING_DATASOURCE_URL` | No | `jdbc:mysql://localhost:3306/bloodlink_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` | JDBC connection string. |
| `SPRING_DATASOURCE_USERNAME` | No | `root` | MySQL username. |
| `JWT_EXPIRATION_MS` | No | `86400000` (24h) | JWT expiration in milliseconds. |
| `SERVER_PORT` | No | `8080` | Spring Boot HTTP port. |
| `SPRING_PROFILES_ACTIVE` | No | `default` | Set to `dev` or `local` to enable dev-only features such as `AdminBootstrapRunner`. |
| `BLOODLINK_ADMIN_EMAIL` | No (Dev only) | *Unset* | Dev admin email (only runs when `dev`/`local` profile is active and all 3 admin vars are set). |
| `BLOODLINK_ADMIN_NAME` | No (Dev only) | *Unset* | Dev admin display name. |
| `BLOODLINK_ADMIN_PASSWORD` | No (Dev only) | *Unset* | Dev admin password (hashed with BCrypt at runtime, never logged). |

### Generating a Secure Local `JWT_SECRET`

**PowerShell:**
```powershell
$env:JWT_SECRET = [Convert]::ToBase64String([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
```

**OpenSSL (Linux/macOS/Git Bash):**
```bash
export JWT_SECRET=$(openssl rand -base64 32)
```

> **Security Note:** Do not reuse any placeholder or legacy development JWT secret that may appear in older commits; treat any previously committed development secret as compromised and generate a fresh key for your environment.

---

## Installation & Execution Instructions

### Prerequisites
- Java 21+ JDK (project compiles targeting Java 21)
- Apache Maven 3.9+
- Node.js 18+ / npm
- MySQL 8.0+

### 1. Initialize the MySQL Database
Run the initialization script using MySQL CLI or Workbench:
```powershell
mysql -u root -p < database/init-db.sql
```

### 2. Run the Spring Boot Backend (Port 8080)
In PowerShell from the repository root:
```powershell
$env:SPRING_DATASOURCE_PASSWORD = "your_mysql_password"
$env:JWT_SECRET = [Convert]::ToBase64String([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(32))

# Optional: enable dev profile and admin bootstrap
# $env:SPRING_PROFILES_ACTIVE = "dev"
# $env:BLOODLINK_ADMIN_EMAIL = "admin@example.local"
# $env:BLOODLINK_ADMIN_NAME = "BloodLink Dev Admin"
# $env:BLOODLINK_ADMIN_PASSWORD = "YourStrongDevPassword"

mvn spring-boot:run -f backend/pom.xml
```
Flyway automatically applies `V1` and `V2` migrations on startup when connected to MySQL. The API will listen on `http://localhost:8080`.

### 3. Install Dependencies & Run the React Frontend (Port 3000)
In a separate terminal:
```powershell
cd frontend
npm install
npm start
```
The frontend launches on `http://localhost:3000` and proxies `/api/*` requests to `http://localhost:8080`.

To build the frontend production bundle:
```powershell
cd frontend
npm run build
```

---

## Testing Instructions

Backend integration tests in `backend/src/test/java/com/bloodlink/BloodLinkApplicationTests.java` run against an isolated in-memory H2 database (configured in MySQL compatibility mode in `backend/src/test/resources/application.properties`) with Flyway disabled and a test-only `JWT_SECRET` default, so no external MySQL instance is required:

```powershell
mvn test -f backend/pom.xml
```

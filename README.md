# BugTracker Product Service

Spring Boot microservice that handles bug tracking and project management. Built with a **multi-tenant architecture** — each client company gets its own isolated PostgreSQL database, routed dynamically at runtime based on the authenticated user.

## Responsibilities

- User registration and JWT-based authentication
- Multi-tenant database routing (dynamic datasource per client)
- Project creation and management
- Bug lifecycle management (create, assign, update status, attach images)
- Email notifications

## Tech Stack

- Java 17
- Spring Boot 3.4.0
- Spring Security + JWT (jjwt 0.12.6)
- Spring Data JPA + PostgreSQL
- Dynamic DataSource routing (multi-tenancy)
- Flyway/Hibernate schema migration per tenant
- Spring Cloud Netflix Eureka Client
- Spring Cloud OpenFeign
- Spring Mail + Thymeleaf templates
- Maven

## Port

`8082`

## Database

PostgreSQL — **one database per client tenant**, provisioned and routed dynamically.

### Tables (auto-created per tenant via Hibernate `ddl-auto=create`)

| Table | Description |
|-------|-------------|
| `users` | Product users with token-based identity |
| `projects` | Client projects |
| `project_members` | Many-to-many: users ↔ projects |
| `project_status_model` | Project status snapshots |
| `bugs` | Bug records with severity and status |
| `bug_image_model` | Bug attachments (Cloudinary URLs) |
| `black_list_token_model` | Invalidated JWT tokens |

### Bug Severity

`Minor` | `Major` | `Critical` | `ShowsTopper`

### Bug Status

`Open` → `InProgress` → `ToBeTested` → `Closed` / `ReOpen`

## API Endpoints

### Authentication

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/auth/admin/signup` | Register a new user |
| POST | `/api/auth/admin/signin` | User login, returns JWT |

### Bug Management

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/bug/create` | Create a new bug |
| POST | `/api/bug/show_project_bugs` | List bugs for a project (paginated) |
| POST | `/api/bug/show_user_bugs` | List bugs assigned to the current user |
| POST | `/api/bug/info` | Get details of a specific bug |
| POST | `/api/bug/change_status` | Update bug status |
| POST | `/api/bug/change_assignee` | Reassign a bug to another user |

### Project Management

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/project/create` | Create a project (MANAGER role required) |
| POST | `/api/project/show` | List projects accessible to the current user |
| POST | `/api/project/delete` | Delete a project (MANAGER role required) |

## Configuration

Create `src/main/resources/application.properties` with the following (replace placeholder values):

```properties
spring.application.name=BugTracker
server.port=8082

# JWT
security.jwt.secret-Key=YOUR_JWT_SECRET_MIN_64_CHARS
security.jwt.expiration-time=86400000

# Eureka
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/

# Gmail SMTP
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=YOUR_GMAIL_ADDRESS
spring.mail.password=YOUR_GMAIL_APP_PASSWORD
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# Cloudinary (image uploads)
cloudinary.cloud-name=YOUR_CLOUD_NAME
cloudinary.upload-preset=YOUR_UPLOAD_PRESET
```

> **Note:** The Admin service supplies per-tenant database credentials at runtime. No default `spring.datasource.*` is needed here — datasources are registered dynamically.

## Multi-Tenancy

Each client onboarded through the Admin service gets its own PostgreSQL database. When a user authenticates:

1. The JWT token carries the tenant identifier.
2. `DynamicRoutingDataSource` resolves the correct datasource for that tenant.
3. `SchemaMigrator` ensures the tenant's schema is up to date.
4. All JPA queries execute against that tenant's database.

This means complete data isolation between client companies.

## Running Locally

### Prerequisites

- Java 17+
- Maven
- PostgreSQL running
- Eureka Registry running on port 8761
- Admin service running on port 8081 (provides tenant DB credentials)

### Steps

```bash
# Build
mvn clean install

# Run
mvn spring-boot:run
```

Or run the JAR directly:

```bash
java -jar target/BugTracker-0.0.1-SNAPSHOT.jar
```

## Docker

```bash
# Build image
docker build -t bugtracker-product .

# Run container
docker run -p 8082:8082 bugtracker-product
```

## Security

- JWT tokens validated on every protected request
- Tokens blacklisted on logout
- Role-based access control: `MANAGER` (create/delete projects), `USER` (standard access)
- CORS configured to allow requests from the Angular frontend

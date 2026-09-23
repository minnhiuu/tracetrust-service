# TraceTrust Backend (Spring Boot Application)

A robust, enterprise-grade traceability and authentication Spring Boot service utilizing Spring Security, MongoDB, and JWT.

## 🚀 Tech Stack

- **Core**: Java 21, Spring Boot 3.x
- **Database**: MongoDB (via Spring Data MongoDB)
- **Security**: Spring Security 6 (Stateless JWT token filter, custom CORS enablement)
- **Token Handling**: JJWT (Java JWT library)
- **Utilities**: Lombok, MapStruct

---

## 📂 Project Structure

```text
src/main/java/iuh/fit/ktpm18a/
├── config/              # Security configurations, Database connections, Seed initializers
├── constant/            # Application constants and static response message codes
├── controller/          # REST Endpoints (Authentication, Health checks)
├── dto/                 # Data Transfer Objects (Requests, Responses, API formats)
├── entity/              # Database entities mapping to MongoDB collections
├── repository/          # Spring Data MongoDB Repository layers
├── security/            # JWT token filters and Spring Security custom loaders
├── service/             # Business logics (Token management, Introspection logic)
└── util/                # Cryptographic utility functions (JwtTokenUtil)
```

---

## ⚙️ Configuration & Environment Variables

Make sure MongoDB is running at port `27017` locally, then configure standard details inside `src/main/resources/application.properties` or environment variables:

```properties
server.port=8080
server.servlet.context-path=/api/v1

# MongoDB Configuration
spring.data.mongodb.uri=mongodb://localhost:27017/tracetrust_db

# JWT settings
jwt.secret=5367566B59703373367639792F423F4528482B4D6251655468576D5A71347437
jwt.access-expiration-ms=3600000
jwt.refresh-expiration-ms=604800000

# QR trace URL embedded in generated QR codes
trace.web-base-url=http://localhost:5173
```

### Email notification for organization registration

When a Regulator approves an organization registration, TraceTrust creates the representative account and sends the login information to the registered representative email. Rejected registrations also receive an email with the review note.

Email is disabled by default so local demo flows do not fail when SMTP is not configured. Enable it with:

```properties
APP_MAIL_ENABLED=true
APP_MAIL_FROM=your-sender@example.com
APP_LOGIN_URL=http://localhost:3000/login

MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-sender@example.com
MAIL_PASSWORD=your-app-password
MAIL_SMTP_AUTH=true
MAIL_SMTP_STARTTLS_ENABLE=true
```

For local testing without sending real email, run a local SMTP inbox such as Mailpit and open `http://localhost:8025`:

```powershell
docker run --rm -p 1025:1025 -p 8025:8025 axllent/mailpit
$env:APP_MAIL_ENABLED="true"
$env:MAIL_HOST="localhost"
$env:MAIL_PORT="1025"
```

---

## QR Trace Flow

Generate and save a QR code after the batch reaches `PACKAGED`:

```text
POST /api/v1/batches/{batchId}/qr-code
Authorization: Bearer <slaughter-token>
```

Read the saved QR code without login:

```text
GET /api/v1/public/trace/{batchId}/qr-code
```

The QR content points to:

```text
{trace.web-base-url}/trace/{batchId}
```

For phone testing, set `TRACE_WEB_BASE_URL` to the computer LAN URL, for example:

```text
TRACE_WEB_BASE_URL=http://192.168.1.10:5173
```

---

## 🧪 Database Seeding (First Run)

On application startup, `DataInitializer.java` detects if the user collections are empty and automatically seeds dynamic permissions, groups, and a default admin user account:

- **Default Admin Username (Email)**: `admin@tracetrust.com`
- **Default Admin Password**: `admin123456`

---

## 🛠️ Build & Run Commands

Using Maven wrapper (`mvnw` / `mvnw.cmd`):

| Command | Action |
| :--- | :--- |
| `.\mvnw.cmd spring-boot:run` | Start the local Spring Boot application |
| `.\mvnw.cmd compile` | Compile Java source files |
| `.\mvnw.cmd clean package` | Package application into an executable `.jar` file |
| `.\mvnw.cmd test` | Run Spring test suites |

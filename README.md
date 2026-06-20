# 🔐 Vaultdrop

Vaultdrop is a secure, self-destructing secret sharing web application built with a modern technology stack. It allows users to create encrypted secrets that can only be viewed once and self-destruct after viewing or after a configurable expiry duration (1 to 168 hours).

The project is structured as a monorepo containing:
1. **[vaultdrop-backend](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-backend)**: A secure Spring Boot REST API backed by PostgreSQL, using Spring Security, JWT, and AES-256-GCM encryption.
2. **[vaultdrop-frontend](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-frontend)**: A React SPA built using Vite, styled with Tailwind CSS v4, featuring a modern, dark cybersecurity ambient aesthetic with micro-animations and route protection.

---

## 🚀 Key Features

*   **AES-256-GCM Encryption**: Secure zero-knowledge-like storage of secrets using AES-GCM (No Padding) with cryptographically random initialization vectors (IVs) generated per secret.
*   **One-Time Share Links**: Secrets are automatically marked as viewed and deleted upon decryption request, ensuring they can only be viewed exactly once.
*   **Time-To-Live (TTL) Expirations**: Configurable expiration times ranging from 1 to 168 hours.
*   **Automated Cleanup**: A scheduled cron job that runs every 30 minutes to purge expired secrets.
*   **JWT Security with Refresh Tokens**: Full user registration and login workflows. API requests are authenticated using JWT Access Tokens, and session renewal is supported via secure Refresh Tokens.
*   **Ambient Cybersecurity Aesthetic**: Responsive dashboard featuring glassmorphic forms, smooth micro-animations, glowing gradients, and toast notifications.

---

## 🛠️ Tech Stack & Technologies

### Backend ([vaultdrop-backend](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-backend))
*   **Core**: Java 17, Spring Boot 4.0.6 (Spring Web MVC)
*   **Database**: PostgreSQL
*   **Persistence**: Spring Data JPA & Hibernate
*   **Security & Auth**: Spring Security, JSON Web Tokens (`jjwt`), BCrypt Password Encoding
*   **Cryptography**: BouncyCastle Provider (`bcprov-jdk15on`), `javax.crypto` (AES-GCM-NoPadding)
*   **Utility**: Lombok, Jakarta Validation

### Frontend ([vaultdrop-frontend](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-frontend))
*   **Core**: React 19, Vite
*   **Routing**: React Router DOM (v7)
*   **Styling**: Tailwind CSS v4 (Vanilla CSS workflow via `@tailwindcss/vite`)
*   **HTTP Client**: Axios with Authorization interceptors
*   **Notifications**: React Hot Toast

---

## 📂 Project Architecture & Code Links

### Backend Architecture
*   **Entrypoint**: [VaultdropApplication.java](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-backend/src/main/java/com/vaultdrop/vaultdrop/VaultdropApplication.java) launches the Spring Boot application and enables scheduling.
*   **Security Config**: [SecurityConfig.java](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-backend/src/main/java/com/vaultdrop/vaultdrop/config/SecurityConfig.java) defines stateless request filtering, CORS settings, BCrypt password encoder, and URL path access controls.
*   **JWT Filter**: [JwtAuthFilter.java](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-backend/src/main/java/com/vaultdrop/vaultdrop/filter/JwtAuthFilter.java) validates JWT tokens on every authenticated incoming request.
*   **Controllers**:
    *   [AuthController.java](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-backend/src/main/java/com/vaultdrop/vaultdrop/controller/AuthController.java): Handles register, login, JWT refresh, and logout.
    *   [SecretController.java](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-backend/src/main/java/com/vaultdrop/vaultdrop/controller/SecretController.java): REST endpoints to create secrets and retrieve/decrypt them.
*   **Services**:
    *   [SecretService.java](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-backend/src/main/java/com/vaultdrop/vaultdrop/services/SecretService.java): Coordinates secret creation validation, key generation, database storage, and retrieval.
    *   [EncryptionService.java](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-backend/src/main/java/com/vaultdrop/vaultdrop/services/EncryptionService.java): Encapsulates low-level AES-256-GCM cipher logic.
    *   [CleanupServices.java](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-backend/src/main/java/com/vaultdrop/vaultdrop/services/CleanupServices.java): Purges expired secrets on request and via a cron scheduler.
*   **Entities (Database Tables)**:
    *   [Users.java](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-backend/src/main/java/com/vaultdrop/vaultdrop/model/entity/Users.java): Stores username, email, hashed password, and status. Indexed on email and username.
    *   [Secrets.java](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-backend/src/main/java/com/vaultdrop/vaultdrop/model/entity/Secrets.java): Stores secret keys, Base64 encrypted payloads, initialization vectors (IVs), expiration dates, and view state.
    *   [RefreshToken.java](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-backend/src/main/java/com/vaultdrop/vaultdrop/model/entity/RefreshToken.java): Maps active sessions to refresh tokens with individual expirations.

### Frontend Architecture
*   **Routing & Entry**: [main.jsx](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-frontend/src/main.jsx) renders the React app; [App.jsx](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-frontend/src/App.jsx) declares routes and sets up the protected route wrapping.
*   **API Wrapper**: [api.js](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-frontend/src/service/api.js) configures the base Axios client, intercepts requests to append JWT bearer tokens, and maps authentication and secret requests.
*   **Pages**:
    *   [login.jsx](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-frontend/src/pages/login.jsx): Form for authentication.
    *   [register.jsx](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-frontend/src/pages/register.jsx): Form for account creation.
    *   [dashboard.jsx](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-frontend/src/pages/dashboard.jsx): Secret submission and configuration.
    *   [secret.jsx](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-frontend/src/pages/secret.jsx): Interface displaying decrypted secrets with validation and warnings before consumption.

---

## 🔒 Security Specifications

### Encryption Routine
Vaultdrop uses AES in **Galois/Counter Mode (GCM)** without padding (`AES/GCM/NoPadding`).
1. **Encryption key**: A 256-bit static master key configured on the server.
2. **IV (Initialization Vector)**: A cryptographically secure 12-byte random byte sequence generated for each secret.
3. **Payload**: Authenticated with a 128-bit authentication tag automatically bundled by AES-GCM.
4. **Storage**: Both the encrypted data and the IV are encoded in Base64 and stored in the database.

### Authentication Routine
1. **Password Hashing**: User passwords are encrypted using Spring Security's `BCryptPasswordEncoder` prior to persistence.
2. **JWT access tokens**: 5-minute lifespan (`jwt.expiration=300000`).
3. **Refresh tokens**: Stored securely in the database to request new access tokens when they expire.

---


<img width="892" height="847" alt="image" src="https://github.com/user-attachments/assets/74b93a85-5606-4d84-95c5-308b659403f2" />

---

## 🔌 API Documentation

### Authentication Endpoints
All auth endpoints are prefixed by `/api/auth`.

*   **`POST /register`**: Register a new user account.
    *   *Payload*: `{ "username": "...", "email": "...", "password": "..." }`
*   **`POST /login`**: Logs in and returns access and refresh tokens.
    *   *Payload*: `{ "username": "...", "password": "..." }`
    *   *Response*: `{ "accessToken": "...", "refreshToken": "...", "username": "..." }`
*   **`POST /refresh`**: Refreshes expired access tokens.
    *   *Header*: `Authorization: Bearer <RefreshToken>`
    *   *Response*: `{ "accessToken": "...", "refreshToken": "..." }`
*   **`GET /logout`**: Invalidates/revokes the refresh token.
    *   *Header*: `Authorization: Bearer <RefreshToken>`

### Secret Endpoints
All secret endpoints are prefixed by `/api`.

*   **`POST /secrets`**: Create an encrypted secret. Requires JWT authorization header.
    *   *Payload*: `{ "content": "Secret Message Content Here", "expiryHours": 24 }`
    *   *Response*: `{ "secretKey": "some-generated-url-safe-key", "link": "http://localhost:8080/api/secrets/some-generated-url-safe-key" }`
*   **`GET /secrets/{key}`**: Retrieve and decrypt a secret. Requires JWT authorization header.
    *   *Response*: `{ "content": "Secret Message Content Here" }`
    *   *Note*: Reading a secret successfully flips `viewed = true` and triggers immediate database cleanup, making the key invalid for subsequent visits.

---

## ⚙️ Configuration & Setup

### Prerequisites
*   **Java JDK 17** or higher
*   **Maven** installed (or use the packaged wrapper `./mvnw`)
*   **Node.js 18+** & **npm**
*   **PostgreSQL** instance

### 1. Database Setup
Create a PostgreSQL database named `vaultdrop_db`. Update [application.properties](file:///d:/Projects/new_projects/springboot/vaultdrop/vaultdrop-backend/src/main/resources/application.properties) with your connection details:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/vaultdrop_db
spring.datasource.username=your_pg_user
spring.datasource.password=your_pg_password
```

### 2. Backend Setup
1. Open a terminal and navigate to the backend directory:
   ```bash
   cd vaultdrop-backend
   ```
2. Build the project using Maven:
   ```bash
   ./mvnw clean install
   ```
3. Run the Spring Boot application:
   ```bash
   ./mvnw spring-boot:run
   ```
   *The backend will boot up and listen on port **`8090`**.*

### 3. Frontend Setup
1. Open a new terminal and navigate to the frontend directory:
   ```bash
   cd vaultdrop-frontend
   ```
2. Install dependencies:
   ```bash
   npm install
   ```
3. Run the development server:
   ```bash
   npm run dev
   ```
   *The React app will launch on Vite's default dev port (typically `http://localhost:5173`).*

---

## 🧪 Running Tests
To run unit and integration tests inside the backend directory:
```bash
./mvnw test
```

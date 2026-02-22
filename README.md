# PawaTask

PawaTask is a high-performance, modern task management system built with **Java 25** and **Spring Boot 4.0.3**. It provides a secure and intuitive API to manage daily tasks, supporting features like priority levels, due dates, and task comments.

## 🚀 Features

-   **Task Management**: CRUD operations with support for soft deletes and completion toggles.
-   **Advanced Filtering**: Dynamic SQL query building for filtering tasks by status, priority, and date range.
-   **Secure Authentication**: Custom session-based authentication backed by **Redis**.
-   **Identity Protection**: Ownership validation to prevent Insecure Direct Object Reference (IDOR).
-   **Persistent Auditing**: Task comments and metadata tracking.

## 🛠 Tech Stack

-   **Runtime**: Java 25
-   **Framework**: Spring Boot 4.0.3
-   **Database**: MySQL 8.4
-   **Session Store**: Redis
-   **Persistence**: Spring Data JDBC (JdbcClient)
-   **Security**: Spring Security (Custom Filter & Session Management)
-   **Migrations**: Liquibase
-   **Mapping**: MapStruct
-   **Testing**: JUnit 5, Testcontainers, RestClient (Fluent API)

## 📁 Project Structure

```text
src/main/java/iwo/wintech/pawatask/
├── config/           # Application-wide configurations
├── entity/           # Domain entities (Java Records)
├── exception/        # Global exception handling
├── persistence/      # Data access layer
│   ├── common/       # Query builders & shared persistence logic
│   ├── dto/          # Data Transfer Objects
│   ├── pawatask/     # Task repositories
│   └── user/         # User repositories
├── rest/             # Web layer (Controllers & Converters)
├── security/         # Authentication & Session filters
└── service/          # Business logic & Mapping
    ├── auth/         # Session & Token services
    ├── business/     # Use case orchestrators
    └── mapper/       # MapStruct mappers
```

## 🔐 Security & Authentication

PawaTask uses a stateful session-based approach with Redis:
1.  **Login**: On successful login, a random `x-pawa-token` is generated and stored in Redis.
2.  **Cookie/Header**: The token is sent to the client via an `HttpOnly` cookie or a custom header.
3.  **Validation**: A `PawaSessionFilter` validates every request against Redis and populates the `SecurityContext`.
4.  **Logout**: The session is explicitly invalidated in Redis, ensuring immediate revocation.

## 🚦 Getting Started

### Prerequisites
-   Docker and Docker Compose
-   JDK 25

### Running the Application
1.  **Start Infrastructure**:
    ```bash
    docker-compose up -d
    ```
2.  **Run the App**:
    ```bash
    ./gradlew bootRun
    ```

### Running Tests
The project uses Testcontainers for reliable integration testing:
```bash
./gradlew test
```

## 🧪 Testing with the Fluent Client

For development and automated testing, use the included `PawaTaskRestClient`:

```java
try (var session = client.register(newUser).startSession("username", "password")) {
    var task = session.client().tasks().create(new PawaTaskDto("Title", "Desc", Priority.HIGH));
    session.client().tasks().markAsCompleted(task.id());
} // Auto-logout on close
```

## 📝 API Endpoints (v1)

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/auth/register` | Register a new user |
| `POST` | `/auth/login` | Login and receive session |
| `POST` | `/auth/logout` | Invalidate current session |
| `GET` | `/api/v1/tasks` | List all tasks for current user |
| `POST` | `/api/v1/tasks` | Create a new task |
| `GET` | `/api/v1/tasks/{id}` | Get task details |
| `PUT` | `/api/v1/tasks/{id}` | Update task |
| `PATCH` | `/api/v1/tasks/{id}/complete` | Mark task as completed |
| `DELETE` | `/api/v1/tasks/{id}` | Soft-delete a task |

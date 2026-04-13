# Do-It API - Backend

Spring Boot 3.3.0 REST API with PostgreSQL and JPA.

## Prerequisites

- Java 21
- Maven 3.9+
- PostgreSQL 14+

## Project Structure

```
src/
├── main/
│   ├── java/com/example/doitapi/
│   │   ├── controller/     # REST endpoints
│   │   ├── service/        # Business logic
│   │   ├── entity/         # JPA entities
│   │   ├── repository/     # Data access layer
│   │   └── DoItApiApplication.java  # Main class
│   └── resources/
│       └── application.yml # Configuration
└── test/
    └── java/com/example/doitapi/
```

## Setup

### 1. Database Setup

Using Docker (recommended):
```bash
cd ..
docker-compose up -d
```

Or manually create PostgreSQL database:
```sql
CREATE DATABASE do_it_db;
```

### 2. Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run

# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

JWT configuration behavior:
- `application.yml` keeps `JWT_SECRET` mandatory (prod-safe default).
- `application-dev.yml` adds a local fallback only when profile `dev` is active.

The API will be available at: `http://localhost:8080/api`

## Configuration

Configuration is defined in `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/do_it_db
    username: postgres
    password: postgres
  jpa:
    hibernate:
      ddl-auto: update
```

## API Documentation

### Task Endpoints

All endpoints are prefixed with `/api/tasks`

#### Get All Tasks
```http
GET /api/tasks
```

#### Get Task by ID
```http
GET /api/tasks/{id}
```

#### Create Task
```http
POST /api/tasks
Content-Type: application/json

{
  "title": "Task Title",
  "description": "Task description",
  "completed": false
}
```

#### Update Task
```http
PUT /api/tasks/{id}
Content-Type: application/json

{
  "title": "Updated Title",
  "description": "Updated description",
  "completed": true
}
```

#### Delete Task
```http
DELETE /api/tasks/{id}
```

## Dependencies

- **Spring Boot Starter Web**: REST API support
- **Spring Boot Starter Data JPA**: ORM and database access
- **PostgreSQL Driver**: PostgreSQL connector
- **Spring Boot DevTools**: Hot reload during development
- **Lombok**: Reduce boilerplate code
- **Spring Boot Starter Validation**: Bean validation

## Development

### IDE Setup (IntelliJ IDEA)

1. Open project root
2. Maven will auto-detect `pom.xml`
3. Enable Lombok annotation processing: 
   - Settings → Build, Execution, Deployment → Compiler → Annotation Processors
   - Check "Enable annotation processing"

### Testing

Run all tests:
```bash
mvn test
```

Run specific test:
```bash
mvn test -Dtest=TaskControllerTest
```

## Troubleshooting

### Database Connection Error
- Ensure PostgreSQL is running
- Check credentials in `application.yml`
- Verify database exists: `do_it_db`

### JWT Secret Missing (`Could not resolve placeholder 'JWT_SECRET'`)
- Development: run with profile `dev`:
  - `mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"`
- Production: set `JWT_SECRET` as an environment variable before startup.

### Port Already in Use
Change port in `application.yml`:
```yaml
server:
  port: 8081
```

### Lombok Not Working
- Ensure IDE has Lombok plugin installed
- Enable annotation processing in IDE settings
- Run: `mvn clean install` to regenerate classes

## Future Enhancements

- User authentication with Spring Security
- Task categories and tags
- Due dates and reminders
- API documentation with Springdoc OpenAPI
- Unit and integration tests
- Pagination and filtering


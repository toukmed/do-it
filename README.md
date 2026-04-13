# Do-It - Task Management Application

A full-stack task management application with Angular 19 frontend and Spring Boot backend.

## Project Structure

```
do-it/
├── front/          # Angular 19 + Tailwind CSS
└── back/           # Spring Boot + PostgreSQL
```

## Prerequisites

- **Frontend**: Node.js (18+), npm
- **Backend**: Java 21, Maven
- **Database**: PostgreSQL

## Quick Start

### Frontend Setup

```bash
cd front

# Install dependencies
npm install

# Start development server
npm start

# Build for production
npm run build
```

Frontend runs on: `http://localhost:4200`

### Backend Setup

```bash
cd back

# Install dependencies
mvn install

# Run the application
mvn spring-boot:run
```

Backend runs on: `http://localhost:8080/api`

### Database Setup

1. Ensure PostgreSQL is running locally
2. Create the database:
```sql
CREATE DATABASE do_it_db;
```

3. Default connection details (configured in `application.yml`):
   - Host: localhost
   - Port: 5432
   - Database: do_it_db
   - Username: postgres
   - Password: postgres

## Features

- ✅ Create tasks
- ✅ View all tasks
- ✅ Update tasks
- ✅ Mark tasks as complete
- ✅ Delete tasks
- ✅ CORS enabled for frontend-backend communication

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/tasks` | Get all tasks |
| GET | `/api/tasks/{id}` | Get task by ID |
| POST | `/api/tasks` | Create new task |
| PUT | `/api/tasks/{id}` | Update task |
| DELETE | `/api/tasks/{id}` | Delete task |

## Technologies Used

### Frontend
- Angular 19
- TypeScript
- Tailwind CSS
- RxJS

### Backend
- Spring Boot 3.3.0
- Spring Data JPA
- PostgreSQL
- Maven

## Development

### Frontend Development
```bash
cd front

# Run development server
npm start

# Run tests
npm test

# Build for production
npm run build
```

### Backend Development
```bash
cd back

# Build
mvn clean install

# Run with hot reload
mvn spring-boot:run

# Run tests
mvn test
```

## License

MIT


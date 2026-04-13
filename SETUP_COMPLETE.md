# Do-It Project Setup Complete ✅

## Project Overview

You now have a fully configured full-stack task management application with two independent repositories:

### Frontend Repository (`/front`)
- **Framework**: Angular 19 (latest)
- **Styling**: Tailwind CSS 3 (pre-configured)
- **Port**: http://localhost:4200
- **Dependencies**: Already installed ✅

### Backend Repository (`/back`)
- **Framework**: Spring Boot 3.3.0
- **Database**: PostgreSQL
- **Port**: http://localhost:8080/api
- **Build Tool**: Maven
- **Java Version**: 21

## Quick Start Guide

### Step 1: Start PostgreSQL Database

Option A - Using Docker (Recommended):
```bash
cd /Users/mac/Desktop/Projects/do-it
docker-compose up -d
```

Option B - Manual PostgreSQL setup:
```sql
CREATE DATABASE do_it_db;
```

Verify connection:
```bash
psql -U postgres -d do_it_db
```

### Step 2: Start Backend (Spring Boot)

```bash
cd /Users/mac/Desktop/Projects/do-it/back
mvn clean install
mvn spring-boot:run
```

Backend will be available at: `http://localhost:8080/api`

### Step 3: Start Frontend (Angular)

In a new terminal:
```bash
cd /Users/mac/Desktop/Projects/do-it/front
npm start
```

Frontend will be available at: `http://localhost:4200`

## Project Structure

```
/Users/mac/Desktop/Projects/do-it/
├── front/                          # Angular 19 + Tailwind
│   ├── src/
│   │   ├── app/
│   │   ├── index.html
│   │   └── styles.css             # Global Tailwind styles
│   ├── package.json
│   ├── angular.json
│   ├── tailwind.config.js
│   ├── postcss.config.js
│   └── README_SETUP.md
│
├── back/                           # Spring Boot + PostgreSQL
│   ├── src/main/java/com/example/doitapi/
│   │   ├── controller/             # REST Controllers
│   │   ├── service/                # Business Logic
│   │   ├── entity/                 # JPA Entities
│   │   ├── repository/             # Data Access
│   │   └── DoItApiApplication.java
│   ├── src/main/resources/
│   │   └── application.yml         # Configuration
│   ├── pom.xml
│   └── README.md
│
├── README.md                       # Main project documentation
├── docker-compose.yml              # PostgreSQL Docker setup
└── .gitignore                      # Git ignore patterns
```

## API Endpoints

All endpoints are prefixed with `/api/tasks`:

| Method | Endpoint | Purpose |
|--------|----------|---------|
| GET | `/api/tasks` | Get all tasks |
| GET | `/api/tasks/{id}` | Get specific task |
| POST | `/api/tasks` | Create new task |
| PUT | `/api/tasks/{id}` | Update task |
| DELETE | `/api/tasks/{id}` | Delete task |

## Key Technologies

### Frontend
- ✅ Angular 19 (with latest features)
- ✅ Tailwind CSS (for utility-first styling)
- ✅ TypeScript (for type safety)
- ✅ RxJS (for reactive programming)
- ✅ Angular Router (for navigation)

### Backend
- ✅ Spring Boot 3.3.0
- ✅ Spring Data JPA (ORM)
- ✅ Spring Web (REST API)
- ✅ PostgreSQL Driver
- ✅ Lombok (reduce boilerplate)
- ✅ Maven (build tool)

## Database Configuration

**File**: `back/src/main/resources/application.yml`

Current configuration:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/do_it_db
    username: postgres
    password: postgres
```

To change credentials, update this file and restart the backend.

## Development Workflow

### Frontend Development
```bash
cd front

# Hot reload development server
npm start

# Run tests
npm test

# Build production
npm run build
```

### Backend Development
```bash
cd back

# Build and run with hot reload
mvn spring-boot:run

# Run tests
mvn test

# Build only
mvn clean install
```

## Features Implemented

✅ Task CRUD Operations
✅ PostgreSQL Database
✅ REST API with Spring Boot
✅ Angular Frontend with Routing
✅ Tailwind CSS Styling
✅ CORS Configuration for frontend-backend communication
✅ Docker Compose for database setup
✅ Lombok for reducing boilerplate
✅ JPA Entity with timestamps

## Next Steps

1. **Start PostgreSQL**: `docker-compose up -d`
2. **Build Backend**: `cd back && mvn clean install`
3. **Start Backend**: `mvn spring-boot:run`
4. **Start Frontend**: `cd front && npm start`
5. **Access Application**: Open browser to `http://localhost:4200`

## Useful Commands

### Frontend
```bash
# Install a new package
npm install package-name

# Update packages
npm update

# Check for vulnerabilities
npm audit

# Format code
npm run format

# Lint code
npm run lint
```

### Backend
```bash
# Build only
mvn clean install

# Run tests
mvn test

# Skip tests during build
mvn clean install -DskipTests

# Check for dependency updates
mvn versions:display-dependency-updates
```

## Troubleshooting

### Backend won't start
```bash
# Check if port 8080 is in use
lsof -i :8080

# Kill process and retry
kill -9 <PID>
mvn spring-boot:run
```

### Frontend won't build
```bash
# Clear npm cache
npm cache clean --force

# Reinstall dependencies
rm -rf node_modules package-lock.json
npm install
```

### Database connection error
```bash
# Check PostgreSQL status
docker ps

# Restart database
docker-compose restart postgres

# Or check local PostgreSQL
psql -U postgres
```

## Environment Variables

Create `.env` file in project root if needed:
```
# Backend
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/do_it_db
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres
SPRING_PROFILES_ACTIVE=dev

# Frontend
NG_API_URL=http://localhost:8080/api
```

## Documentation Files

- **Main README**: `/README.md` - Overview and setup
- **Frontend README**: `/front/README_SETUP.md` - Angular-specific info
- **Backend README**: `/back/README.md` - Spring Boot specific info

## Support

For issues or questions:
1. Check the relevant README file
2. Verify database connection
3. Check that both services are running on correct ports
4. Review application logs

---

**Setup completed on**: April 9, 2026
**Node Version**: Check with `node --version`
**Java Version**: 21 (required for backend)
**Maven Version**: Check with `mvn --version`

Happy coding! 🚀


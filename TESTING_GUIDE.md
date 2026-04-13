# Testing and Verification Guide

## Pre-Flight Checklist

Before running the full application, verify your system setup:

```bash
# Check Node.js and npm
node --version      # Should be 18+ 
npm --version       # Should be 9+

# Check Java
java --version      # Should be 21+

# Check Maven
mvn --version       # Should be 3.9+

# Check Docker (if using docker-compose)
docker --version
docker-compose --version
```

## Starting the Application Stack

### Option 1: Complete Setup with Docker (Recommended)

```bash
# 1. Start PostgreSQL database
docker-compose up -d

# 2. Build and start backend (in new terminal)
cd back
mvn clean install
mvn spring-boot:run

# 3. Start frontend (in another new terminal)
cd front
npm start
```

### Option 2: Manual Setup

```bash
# 1. Start PostgreSQL manually
# Use your PostgreSQL client to create database:
# CREATE DATABASE do_it_db;

# 2. Build and start backend
cd back
mvn clean install
mvn spring-boot:run

# 3. Start frontend
cd front
npm start
```

## Verification Steps

### 1. Backend Health Check

```bash
# Test backend API is running
curl http://localhost:8080/api/tasks

# Expected response: [] (empty array, since no tasks yet)
```

### 2. Frontend Health Check

- Open browser: http://localhost:4200
- You should see the Angular application loaded
- No errors in browser console

### 3. Database Connection

```bash
# Verify PostgreSQL connection
psql -U postgres -d do_it_db

# Should connect successfully
```

## Testing the API

### Using curl

```bash
# Get all tasks (should be empty initially)
curl http://localhost:8080/api/tasks

# Create a new task
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Test Task",
    "description": "This is a test",
    "completed": false
  }'

# Get all tasks (should show your new task)
curl http://localhost:8080/api/tasks

# Get specific task (replace ID with actual ID)
curl http://localhost:8080/api/tasks/1

# Update task
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Updated Task",
    "completed": true
  }'

# Delete task
curl -X DELETE http://localhost:8080/api/tasks/1
```

### Using Postman/Thunder Client

Import this collection:

```json
{
  "requests": [
    {
      "name": "Get All Tasks",
      "method": "GET",
      "url": "http://localhost:8080/api/tasks"
    },
    {
      "name": "Create Task",
      "method": "POST",
      "url": "http://localhost:8080/api/tasks",
      "headers": {"Content-Type": "application/json"},
      "body": {
        "title": "New Task",
        "description": "Test",
        "completed": false
      }
    }
  ]
}
```

## Frontend Component Testing

### Manual Testing

1. **Load Application**
   - Navigate to http://localhost:4200
   - Check console for errors (F12 → Console)

2. **Test Task Creation**
   - Fill in task form (if UI exists)
   - Submit
   - Verify task appears in list

3. **Test Task Listing**
   - Load application
   - Should display all tasks from backend

4. **Test Responsive Design**
   - Resize browser window
   - Tailwind CSS should adapt layout

## Backend Testing

### Running Unit Tests

```bash
cd back

# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=TaskControllerTest

# Run with coverage
mvn test jacoco:report
```

### Manual Spring Boot Testing

```bash
cd back

# Start with debug logging
mvn spring-boot:run -Dspring-boot.run.arguments="--debug"

# Check logs for errors or warnings
# Press Ctrl+C to stop
```

## Common Issues and Solutions

### Issue: Port 8080 Already in Use

```bash
# Find process using port 8080
lsof -i :8080

# Kill the process
kill -9 <PID>

# Try again
mvn spring-boot:run
```

### Issue: Port 4200 Already in Use

```bash
# Use different port
npm start -- --port 4201
```

### Issue: PostgreSQL Connection Refused

```bash
# Check if Docker container is running
docker ps | grep postgres

# Restart if needed
docker-compose restart postgres

# Or check local PostgreSQL service
brew services list | grep postgres
```

### Issue: CORS Errors in Browser Console

- This means backend is not accepting requests from frontend
- Check `application.yml` has CORS configured for http://localhost:4200
- Restart backend after any configuration changes

### Issue: npm install Fails

```bash
# Clear npm cache
npm cache clean --force

# Delete node_modules and reinstall
rm -rf node_modules package-lock.json
npm install
```

## Performance Testing

### Frontend Performance

```bash
# Check bundle size
npm run build

# Angular production build should be under 500KB gzipped
```

### Backend Performance

```bash
# Load testing with Apache Bench (requires installation)
ab -n 100 -c 10 http://localhost:8080/api/tasks
```

## Clean Up

### Stop All Services

```bash
# Stop frontend (Ctrl+C in frontend terminal)

# Stop backend (Ctrl+C in backend terminal)

# Stop Docker containers
docker-compose down

# Remove volumes to reset database
docker-compose down -v
```

## Debugging

### Frontend Debugging

1. Open DevTools (F12 or Right-click → Inspect)
2. Check Console tab for errors
3. Check Network tab to see API calls
4. Use Angular DevTools browser extension

### Backend Debugging

1. Enable debug logging in `application.yml`:
```yaml
logging:
  level:
    root: DEBUG
```

2. Set breakpoints in IDE
3. Run with debug mode: `mvn spring-boot:run -Dagentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005`

## Next Steps After Verification

1. ✅ Verify all services are running
2. ✅ Test basic CRUD operations
3. ✅ Build frontend UI components
4. ✅ Add authentication/authorization
5. ✅ Implement advanced features
6. ✅ Deploy to production

---

**Last Updated**: April 9, 2026


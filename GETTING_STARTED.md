# 🚀 Getting Started - Do-It Application

This file will get you up and running in 5 minutes!

## Prerequisites Check

Before starting, verify you have:

```bash
# Check Node.js (need 18+)
node --version

# Check Java (need 21+)
java --version

# Check Maven
mvn --version

# Check Docker (optional, for PostgreSQL)
docker --version
```

---

## ⚡ 5-Minute Quick Start

### Terminal 1: Start Database

```bash
cd /Users/mac/Desktop/Projects/do-it

# Option A: Using Docker (recommended)
docker-compose up -d

# Option B: Using local PostgreSQL
# Create database: CREATE DATABASE do_it_db;
```

**Verify**: `docker ps` should show PostgreSQL container running

### Terminal 2: Start Backend

```bash
cd /Users/mac/Desktop/Projects/do-it/back

# Build (first time only, ~2-3 minutes)
mvn clean install

# Run
mvn spring-boot:run
```

**Verify**: You should see `Started DoItApiApplication` in logs

### Terminal 3: Start Frontend

```bash
cd /Users/mac/Desktop/Projects/do-it/front

# Start dev server
npm start
```

**Verify**: Browser opens automatically to `http://localhost:4200`

---

## ✅ Verify Everything Works

### Test Backend API

```bash
# Open new terminal and run:
curl http://localhost:8080/api/tasks

# Should return: []
```

### Test Frontend

- Open: http://localhost:4200
- Check browser console (F12) - should have no red errors
- The Angular application should load

### Create First Task (via curl)

```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Learn Angular & Spring Boot",
    "description": "Building awesome full-stack apps",
    "completed": false
  }'
```

---

## 📋 What You Have

```
✅ Frontend: Angular 19 with Tailwind CSS
✅ Backend: Spring Boot 3.3.0 with PostgreSQL
✅ Database: PostgreSQL in Docker
✅ API: Full REST API for task management
✅ CORS: Configured for frontend-backend communication
✅ Documentation: Complete setup and troubleshooting guides
```

---

## 📂 File Locations

| Item | Location |
|------|----------|
| Frontend source | `/Users/mac/Desktop/Projects/do-it/front/src/` |
| Backend source | `/Users/mac/Desktop/Projects/do-it/back/src/` |
| Database config | `/Users/mac/Desktop/Projects/do-it/back/src/main/resources/application.yml` |
| Tailwind config | `/Users/mac/Desktop/Projects/do-it/front/tailwind.config.js` |

---

## 🔧 Common Commands

### Frontend
```bash
npm start          # Start dev server (port 4200)
npm run build      # Build for production
npm test           # Run tests
npm run lint       # Check code quality
```

### Backend
```bash
mvn spring-boot:run    # Run application
mvn test               # Run tests
mvn clean package      # Build JAR
```

### Database
```bash
# Connect to database
docker exec -it do-it-postgres psql -U postgres -d do_it_db

# View logs
docker logs do-it-postgres

# Stop/Start database
docker-compose stop
docker-compose start

# Reset everything
docker-compose down -v
```

---

## 🎨 Next: Build Your UI

Navigate to `/Users/mac/Desktop/Projects/do-it/front/src/app/` and:

1. Update `app.html` to create your task UI
2. Use Tailwind CSS classes for styling
3. Create Angular components as needed
4. Connect to backend via HttpClient

Example Tailwind button:
```html
<button class="px-4 py-2 bg-blue-500 text-white rounded hover:bg-blue-600">
  Add Task
</button>
```

---

## 📚 Documentation

| Doc | Purpose |
|-----|---------|
| `/README.md` | Project overview |
| `/SETUP_COMPLETE.md` | Detailed setup info |
| `/SETUP_SUMMARY.md` | Complete reference |
| `/TESTING_GUIDE.md` | Testing & verification |
| `/front/README_SETUP.md` | Angular guide |
| `/back/README.md` | Spring Boot guide |

---

## 🆘 Troubleshooting

**Backend won't start?**
```bash
# Check if port 8080 is in use
lsof -i :8080

# Kill process if needed
kill -9 <PID>
```

**Frontend won't load?**
```bash
# Clear cache
rm -rf node_modules package-lock.json
npm install
npm start
```

**Database connection error?**
```bash
# Restart database
docker-compose restart postgres
```

**See TESTING_GUIDE.md for more help**

---

## 🎯 Project URLs

| Service | URL |
|---------|-----|
| Frontend | http://localhost:4200 |
| Backend | http://localhost:8080/api |
| Database | localhost:5432 |

---

## 💾 Saving Your Work

The project is ready for version control:

```bash
cd /Users/mac/Desktop/Projects/do-it

# Initialize git
git init

# Add all files
git add .

# Initial commit
git commit -m "Initial commit: Angular 19 + Spring Boot setup"
```

---

## 🎉 You're Ready!

Your full-stack development environment is ready. Start with Terminal 1, 2, and 3 commands above, then begin building!

**Questions?** Check the documentation files or review the README.md in each folder.

---

**Happy Coding! 🚀**


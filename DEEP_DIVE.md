# 📘 Do-It — Deep Dive Documentation

> **A comprehensive learning guide to understand every feature, architectural decision, and technical concept behind the Do-It application.**

---

## Table of Contents

1. [Application Overview](#1-application-overview)
2. [Architecture & Tech Stack](#2-architecture--tech-stack)
3. [Authentication System](#3-authentication-system)
4. [Task Management (Todos)](#4-task-management-todos)
5. [Milestones & Progress Tracking](#5-milestones--progress-tracking)
6. [Labels System](#6-labels-system)
7. [Recurring Tasks & Occurrences Engine](#7-recurring-tasks--occurrences-engine)
8. [Kanban Board](#8-kanban-board)
9. [Calendar View](#9-calendar-view)
10. [Pomodoro Timer](#10-pomodoro-timer)
11. [🧠 Learning Engine (Smart Digest System)](#11--learning-engine-smart-digest-system)
12. [🔬 Digestion System — In Depth](#12--digestion-system--in-depth)
13. [Notification & Celebration Systems](#13-notification--celebration-systems)
14. [Theme System (Dark Mode)](#14-theme-system-dark-mode)
15. [Frontend Architecture Deep Dive](#15-frontend-architecture-deep-dive)
16. [Backend Architecture Deep Dive](#16-backend-architecture-deep-dive)
17. [Database & Schema Management](#17-database--schema-management)
18. [Security Architecture](#18-security-architecture)
19. [API Reference](#19-api-reference)
20. [Data Flow Diagrams](#20-data-flow-diagrams)
21. [Key Design Patterns Used](#21-key-design-patterns-used)
22. [Glossary](#22-glossary)

---

## 1. Application Overview

**Do-It** is a full-stack personal productivity application that combines:

- ✅ **Task management** with statuses, criticality levels, and due dates
- 🔁 **Recurring tasks** with an occurrence-based tracking system
- 🏁 **Milestones** for breaking down large tasks into sub-goals
- 🏷️ **Labels** for organizing and categorizing tasks
- 📋 **Kanban board** for visual workflow management
- 📅 **Calendar view** for date-based task planning
- 🍅 **Pomodoro timer** with configurable durations and session tracking
- 🧠 **Learning Engine** that auto-generates daily study digests from your sources using AI
- 🌙 **Dark mode** with system preference detection
- 🎉 **Celebration animations** when you complete tasks

The app is designed as a **single-user, multi-concern productivity tool** — it doesn't just manage tasks, it helps you *learn*, *focus*, and *celebrate progress*.

---

## 2. Architecture & Tech Stack

### High-Level Architecture

```
┌────────────────────────┐     HTTP/JSON      ┌────────────────────────┐
│                        │  ←───────────────→  │                        │
│   Angular 19 SPA       │   JWT via Cookie    │   Spring Boot 3.3 API  │
│   (localhost:4200)     │                     │   (localhost:8080)     │
│                        │                     │                        │
│  • Standalone          │                     │  • REST Controllers    │
│    Components          │                     │  • Service Layer       │
│  • Signals for state   │                     │  • JPA Repositories    │
│  • Tailwind CSS        │                     │  • Spring Security     │
│  • RxJS observables    │                     │  • Scheduled Jobs      │
└────────────────────────┘                     └───────────┬────────────┘
                                                           │
                                                           │ JDBC
                                                           ▼
                                               ┌────────────────────────┐
                                               │   PostgreSQL 16        │
                                               │   (Docker)             │
                                               │                        │
                                               │   Schema: do_it_db     │
                                               │   Managed by Liquibase │
                                               └────────────────────────┘
                                               
                        External Services (optional):
                        • OpenAI API (or Azure AI) → digest generation
                        • Google Custom Search API → source content fetching
```

### Frontend Stack

| Technology | Version | Purpose |
|---|---|---|
| **Angular** | 19.x | SPA framework with standalone components |
| **TypeScript** | 5.x | Type-safe JavaScript |
| **Tailwind CSS** | 3.x | Utility-first CSS framework |
| **RxJS** | 7.x | Reactive programming for HTTP & async |
| **Angular Signals** | — | Fine-grained reactivity (replaces most RxJS for state) |
| **canvas-confetti** | — | Celebration animations |

### Backend Stack

| Technology | Version | Purpose |
|---|---|---|
| **Spring Boot** | 3.3.0 | Application framework |
| **Java** | 21 | Language (with records, sealed classes, etc.) |
| **Spring Security** | 6.x | Authentication & authorization |
| **Spring Data JPA** | — | ORM / data access layer |
| **Hibernate** | 6.x | JPA implementation |
| **PostgreSQL** | 16 | Relational database |
| **Liquibase** | — | Database schema migration |
| **Lombok** | — | Boilerplate reduction |
| **Jsoup** | — | HTML parsing for web scraping |
| **jjwt** | — | JWT token generation & validation |

### Infrastructure

| Technology | Purpose |
|---|---|
| **Docker / Docker Compose** | PostgreSQL container |
| **Maven** | Build tool & dependency management |
| **npm** | Frontend dependency management |

---

## 3. Authentication System

### How It Works

The authentication system uses **JWT tokens stored in HTTP-only cookies** — this is a security-first approach that prevents JavaScript from accessing the token (protecting against XSS attacks).

### The Flow

```
                    Registration / Login Flow
                    ═════════════════════════

  Browser                  Angular                   Spring Boot               Database
    │                        │                          │                         │
    │  Fill form & submit    │                          │                         │
    │───────────────────────>│                          │                         │
    │                        │  POST /api/auth/login    │                         │
    │                        │─────────────────────────>│                         │
    │                        │                          │  findByUsername()        │
    │                        │                          │────────────────────────>│
    │                        │                          │  <── User entity        │
    │                        │                          │<────────────────────────│
    │                        │                          │                         │
    │                        │                          │ Verify password (BCrypt)│
    │                        │                          │ Generate JWT token      │
    │                        │                          │ Create HTTP-only cookie │
    │                        │                          │                         │
    │                        │  200 OK + Set-Cookie     │                         │
    │                        │<─────────────────────────│                         │
    │                        │                          │                         │
    │                        │  Store user in Signal    │                         │
    │                        │  Navigate to /calendar   │                         │
    │  Page updates          │                          │                         │
    │<───────────────────────│                          │                         │
```

### Backend Components

**1. `AuthController`** (`/api/auth`)
- `POST /register` — Creates a new user, hashes password with BCrypt, returns JWT cookie
- `POST /login` — Validates credentials, returns JWT cookie
- `POST /logout` — Clears the JWT cookie
- `GET /me` — Returns the current authenticated user (used to restore sessions)

**2. `JwtTokenProvider`**
- Generates JWT tokens with HMAC-SHA signing
- Tokens contain the username as `subject` and have a configurable expiration (default: 24h)
- Secret key is Base64-decoded from the environment variable `JWT_SECRET`

**3. `JwtCookieUtil`**
- Creates `ResponseCookie` objects with security settings:
  - `httpOnly(true)` — JavaScript can't read the cookie
  - `secure(configurable)` — HTTPS only in production
  - `sameSite("Strict")` — CSRF protection
  - `path("/")` — Cookie sent with all requests

**4. `JwtAuthenticationFilter`**
- A `OncePerRequestFilter` that runs on every request
- Extracts the JWT from the cookie, validates it, and sets the Spring Security context
- If the token is invalid or missing, the request proceeds unauthenticated

**5. `SecurityConfig`**
- Stateless session management (`SessionCreationPolicy.STATELESS`)
- `/api/auth/**` endpoints are public
- All other endpoints require authentication
- CORS configured for `localhost:4200` (Angular dev server)

### Frontend Components

**1. `AuthService`** (Angular)
- Uses **Angular Signals** for reactive state:
  ```typescript
  private currentUser = signal<User | null>(null);
  readonly isAuthenticated = computed(() => this.currentUser() !== null);
  ```
- `checkAuthStatus()` — Called at app startup via `APP_INITIALIZER` to restore sessions
- The user state is a signal, so any component reading `isAuthenticated()` auto-updates

**2. `authInterceptor`** (Functional interceptor)
- Clones every HTTP request with `withCredentials: true` — this tells the browser to send cookies
- Catches 401 errors and redirects to `/login`

**3. `authGuard`** (Functional guard)
- Protects all routes inside the layout shell
- Reads `isAuthenticated()` signal synchronously — works because `APP_INITIALIZER` runs before routing

### Key Concept: APP_INITIALIZER

```typescript
// app.config.ts
{
  provide: APP_INITIALIZER,
  useFactory: initializeAuth,  // calls authService.checkAuthStatus()
  deps: [AuthService],
  multi: true
}
```

This ensures the app **waits** for the auth check to complete before rendering. Without this, the auth guard would always redirect to `/login` on page refresh because the signal would be `null`.

---

## 4. Task Management (Todos)

### Data Model

A `Todo` is the central entity of the application. Here's the complete structure:

```
Todo
├── id: Long (auto-generated)
├── title: String (required)
├── description: String (TEXT, optional)
├── status: TodoStatus [TODO | IN_PROGRESS | PAUSED | DONE]
├── criticality: Criticality [LOW | MEDIUM | HIGH | CRITICAL]
├── dueDate: LocalDate (optional)
├── startTime: LocalDateTime (optional)
├── estimatedDuration: Integer (minutes, optional)
├── recurrenceType: RecurrenceType [NONE | DAILY | WEEKLY | MONTHLY | CUSTOM_DAYS]
├── recurrenceDays: Set<Integer> (1=Monday ... 7=Sunday)
├── recurrenceEndDate: LocalDate (optional)
├── user: User (many-to-one, required)
├── milestones: List<Milestone> (one-to-many)
├── labels: Set<Label> (many-to-many)
├── occurrences: List<TodoOccurrence> (one-to-many)
├── createdAt: LocalDateTime (auto, from BaseEntity)
└── updatedAt: LocalDateTime (auto, from BaseEntity)
```

### Status Lifecycle

```
    ┌──────────┐     start     ┌─────────────┐
    │   TODO   │──────────────>│ IN_PROGRESS  │
    └──────────┘               └──────┬───────┘
         ▲                            │
         │         ┌──────────┐       │ pause
         │         │  PAUSED  │<──────┘
         │         └─────┬────┘
         │               │ resume
         │               ▼
         │         ┌─────────────┐
         └─────────│ IN_PROGRESS │
                   └──────┬──────┘
                          │ complete
                          ▼
                   ┌──────────┐
                   │   DONE   │
                   └──────────┘
```

### Criticality Levels

Tasks have 4 priority levels that affect their visual styling:

| Level | Meaning | Typical Color |
|---|---|---|
| `LOW` | Nice to do | Green |
| `MEDIUM` | Standard priority (default) | Blue |
| `HIGH` | Important, needs attention | Orange |
| `CRITICAL` | Urgent, must be done ASAP | Red |

### Backend Service Layer

`TodoService` is the core business logic class. Key methods:

- **`createTodo(TodoRequest)`** — Creates a new task. If it has recurrence (`recurrenceType != NONE`), it immediately generates occurrences for the next 3 months.
- **`updateTodo(Long, TodoRequest)`** — Updates all fields. If the recurrence configuration changed, it deletes future pending occurrences and regenerates them.
- **`updateTodoStatus(Long, TodoStatus)`** — Smart status update: for recurring tasks, it updates *today's occurrence* instead of the shared todo status.
- **`markTodoCompleted(Long)`** — Marks as DONE. For recurring tasks, only marks today's occurrence as done.
- **`deleteTodo(Long)`** — Cascading delete removes milestones, labels, and occurrences.

### Ownership Model

Every query includes a user check. The pattern is:

```java
private Todo getTodoForCurrentUser(Long id) {
    User user = currentUserService.getCurrentUser();
    return todoRepository.findByIdAndUserId(id, user.getId())
            .orElseThrow(() -> new EntityNotFoundException("Todo non trouvé"));
}
```

This ensures **tenant isolation** — a user can never access another user's data.

---

## 5. Milestones & Progress Tracking

### Concept

Milestones are **sub-tasks** attached to a todo. They allow you to break a large task into smaller, trackable steps.

```
Todo: "Build authentication system"
├── Milestone: "Setup JWT provider"         ✅ completed
├── Milestone: "Create login endpoint"      ✅ completed
├── Milestone: "Create register endpoint"   ☐ pending
└── Milestone: "Add auth guard on frontend" ☐ pending
   
   Progress: 50% (2/4 milestones completed)
```

### Progress Calculation

The progress percentage is calculated on the backend:

```java
private int calculateProgress(List<Milestone> milestones) {
    if (milestones == null || milestones.isEmpty()) return 0;
    long completed = milestones.stream().filter(Milestone::isCompleted).count();
    return (int) Math.round((double) completed / milestones.size() * 100);
}
```

This value is included in every `TodoResponse` as `progressPercentage` and is used by the frontend to render progress bars.

### Data Model

```
Milestone
├── id: Long
├── title: String
├── completed: boolean (default: false)
├── todo: Todo (many-to-one)
├── createdAt: LocalDateTime
└── updatedAt: LocalDateTime
```

---

## 6. Labels System

### Concept

Labels are **color-coded tags** that you can attach to any todo. They're user-scoped (each user has their own set of labels) and use a **many-to-many** relationship with todos.

```
Label
├── id: Long
├── name: String (max 100 chars)
├── color: String (HEX format: #RRGGBB)
├── user: User (many-to-one)
├── createdAt: LocalDateTime
└── updatedAt: LocalDateTime
```

### Relationship

The `todo_labels` join table connects todos and labels:

```
todos ←── todo_labels ──→ labels
  (M)                       (M)
```

A todo can have multiple labels, and a label can be attached to multiple todos.

### API

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/labels` | Get all labels for current user |
| POST | `/api/labels` | Create a new label |
| PUT | `/api/labels/{id}` | Update a label |
| DELETE | `/api/labels/{id}` | Delete a label |

---

## 7. Recurring Tasks & Occurrences Engine

This is one of the most complex features in the app. It allows tasks to **repeat** on a schedule while tracking completion **independently per day**.

### Recurrence Types

| Type | Behavior |
|---|---|
| `NONE` | Standard one-off task |
| `DAILY` | Repeats every day |
| `WEEKLY` | Repeats on selected days of the week |
| `MONTHLY` | Repeats once a month |
| `CUSTOM_DAYS` | Repeats on specifically chosen days (1=Mon to 7=Sun) |

### How Occurrences Work

When a recurring task is created, the system pre-generates **occurrence records** for the next 3 months:

```
Todo: "Morning workout" (WEEKLY, Mon/Wed/Fri)

Occurrences generated:
├── 2026-04-14 (Mon) — pending
├── 2026-04-16 (Wed) — pending
├── 2026-04-18 (Fri) — pending
├── 2026-04-21 (Mon) — pending
├── ... (up to 3 months ahead)
```

Each occurrence has its own independent status:

```
TodoOccurrence
├── id: Long
├── todo: Todo (many-to-one)
├── occurrenceDate: LocalDate
├── isCompleted: Boolean (null=pending, true=completed, false=missed)
├── currentStatus: TodoStatus (live per-occurrence status)
├── finalStatus: TodoStatus (captured at midnight by the scheduler)
├── completedAt: LocalDateTime
└── createdAt: LocalDateTime
```

### Key Design Decision: Per-Occurrence Status

For recurring tasks, the `status` of the parent `Todo` entity is **not used**. Instead, each day's occurrence has its own `currentStatus`. This means:

- Marking "Morning workout" as DONE on Monday doesn't affect Wednesday's occurrence
- The calendar can show which specific days you completed vs. missed
- Historical data is preserved per day

### Three Backend Services

**1. `OccurrenceGeneratorService`**
- `generateOccurrencesForTodo(Long todoId)` — Generates occurrences for the next 3 months based on the recurrence pattern
- `deleteFutureOccurrences(Long todoId)` — Removes future pending occurrences (used when recurrence is changed or disabled)
- Contains separate generation methods for each recurrence type (daily, weekly, monthly, custom)

**2. `OccurrenceSchedulerService`** (Scheduled Job)
- Runs **every day at midnight** (Europe/Paris timezone)
- Closes yesterday's pending occurrences:
  - Sets `finalStatus` to the occurrence's `currentStatus` (or the todo's status as fallback)
  - Sets `isCompleted = true` if status was DONE, otherwise keeps the actual status
  - Resets the parent todo's status to `TODO` for the next day

**3. `TodoService`** (Status update logic)
- When `updateTodoStatus()` is called on a recurring task, it updates `currentStatus` on today's occurrence
- If no occurrence exists for today (edge case), one is created on-the-fly

### Data Flow: Completing a Recurring Task

```
User clicks "Done" on a recurring task
        │
        ▼
Frontend: todoService.updateTodoStatus(todoId, 'DONE')
        │
        ▼
Backend: PATCH /api/todos/{id}/status { status: "DONE" }
        │
        ▼
TodoService.updateTodoStatus():
   Is it recurring? YES
        │
        ▼
   Find today's TodoOccurrence
   (or create one on-the-fly)
        │
        ▼
   Set occurrence.currentStatus = DONE
   Set occurrence.isCompleted = true
   Set occurrence.finalStatus = DONE
   Set occurrence.completedAt = now()
        │
        ▼
   Return updated TodoResponse
   (effective status = today's occurrence status)
```

---

## 8. Kanban Board

The Kanban board provides a **visual workflow** view of your tasks, organized in columns by status.

### Columns

```
┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐
│     TODO     │  │ IN_PROGRESS  │  │    PAUSED    │  │     DONE     │
│              │  │              │  │              │  │              │
│  ┌────────┐  │  │  ┌────────┐  │  │  ┌────────┐  │  │  ┌────────┐  │
│  │ Task A │  │  │  │ Task C │  │  │  │ Task E │  │  │  │ Task F │  │
│  └────────┘  │  │  └────────┘  │  │  └────────┘  │  │  └────────┘  │
│  ┌────────┐  │  │  ┌────────┐  │  │              │  │  ┌────────┐  │
│  │ Task B │  │  │  │ Task D │  │  │              │  │  │ Task G │  │
│  └────────┘  │  │  └────────┘  │  │              │  │  └────────┘  │
└──────────────┘  └──────────────┘  └──────────────┘  └──────────────┘
```

### How It Works

- The frontend fetches all todos and groups them by `status`
- Tasks can be moved between columns by changing their status
- For recurring tasks, the status change affects today's occurrence only
- Each card shows: title, criticality badge, due date, progress bar, labels

---

## 9. Calendar View

The calendar view is the **default view** after login (route: `/calendar`). It displays tasks organized by date, with special handling for recurring tasks.

### Key Features

- Shows tasks on their due dates
- Recurring tasks appear on each occurrence date
- Color-coded by criticality
- Status badges show current state
- Click a task to navigate to its detail view

---

## 10. Pomodoro Timer

### What Is the Pomodoro Technique?

The Pomodoro Technique is a time management method:
1. **Work** for 25 minutes (one "pomodoro")
2. Take a **short break** (5 minutes)
3. Repeat 4 times
4. Take a **long break** (15 minutes)
5. Start over

### Implementation

The Pomodoro system is built with **Angular Signals** for reactive state management and **localStorage** for persistence across page reloads.

#### `PomodoroService` — The Heart of the Timer

```typescript
// Core state signals
private _phase = signal<PomodoroPhase>('WORK');        // Current phase
private _timeRemaining = signal<number>(25 * 60);       // Seconds left
private _totalTime = signal<number>(25 * 60);            // Total seconds for current phase
private _isRunning = signal<boolean>(false);              // Is timer active?
private _sessionsCompleted = signal<number>(0);           // Work sessions done
private _focusMode = signal<boolean>(false);              // Full-screen focus mode

// Computed values (auto-update when dependencies change)
readonly progress = computed(() => /* percentage 0-100 */);
readonly formattedTime = computed(() => /* "MM:SS" */);
readonly sessionsUntilLongBreak = computed(() => 4 - (sessions % 4));
```

#### Phase Cycle

```
WORK (25min) → SHORT_BREAK (5min) → WORK → SHORT_BREAK → WORK → SHORT_BREAK → WORK → LONG_BREAK (15min) → WORK → ...
                                                                                  ▲
                                                                           4th session
```

The `advancePhase()` method determines the next phase:

```typescript
private advancePhase(): void {
    if (current === 'WORK') {
        next = (sessionsCompleted % 4 === 0 && sessionsCompleted > 0)
            ? 'LONG_BREAK' : 'SHORT_BREAK';
    } else {
        next = 'WORK';
    }
}
```

#### State Persistence

The timer state is saved to `localStorage` after every action:

```typescript
interface PersistedState {
    phase: PomodoroPhase;
    endTime: number;           // epoch ms when timer should end
    totalTime: number;         // total duration in seconds
    isRunning: boolean;
    sessionsCompleted: number;
    pausedRemaining: number | null;  // seconds left if paused
}
```

On app restart, `restoreState()`:
1. Reads the persisted state
2. If the timer was running, calculates remaining time: `(endTime - now) / 1000`
3. If time has elapsed while away → auto-completes the phase
4. If paused → restores the exact remaining time

#### Session Tracking

When a phase completes, the session is **saved to the backend**:

```typescript
const request: PomodoroSessionRequest = {
    type: completedPhase,          // 'WORK', 'SHORT_BREAK', or 'LONG_BREAK'
    durationMinutes: Math.round(totalTime / 60)
};
this.http.post(API_URL, request).subscribe();
```

The backend records:
- `type` — What kind of session
- `durationMinutes` — How long it lasted
- `startedAt` — Calculated retroactively: `now() - duration`
- `completedAt` — Current timestamp
- `user` — Who did it

#### User-Configurable Durations

Users can customize timer durations in Settings:

```
User entity:
├── pomodoroDuration: int (default: 25 minutes)
├── shortBreakDuration: int (default: 5 minutes)
└── longBreakDuration: int (default: 15 minutes)
```

The `getDuration()` method reads from the authenticated user's settings:

```typescript
private getDuration(phase: PomodoroPhase): number {
    const user = this.authService.user();  // Angular signal
    switch (phase) {
        case 'WORK': return (user?.pomodoroDuration || 25) * 60;
        case 'SHORT_BREAK': return (user?.shortBreakDuration || 5) * 60;
        case 'LONG_BREAK': return (user?.longBreakDuration || 15) * 60;
    }
}
```

---

## 11. 🧠 Learning Engine (Smart Digest System)

This is the most innovative feature of Do-It. The Learning Engine turns the app from a simple task manager into a **personal learning assistant**.

### The Big Idea

```
You tell the app WHAT you want to learn
        │
        ▼
You provide SOURCES (URLs, search queries)
        │
        ▼
Every day at 5:00 AM, the engine:
  1. Fetches fresh content from your sources
  2. Sends it to an AI (OpenAI/Azure)
  3. Generates a structured, readable DIGEST
  4. Saves it for you to read that day
        │
        ▼
You read your daily digest, then write a REFLECTION
to consolidate your understanding
```

### Why This Matters

The Learning Engine implements a concept from educational psychology: **spaced, structured information consumption**. Instead of binge-reading articles, you get a curated daily dose sized to your study goal (e.g., 15 minutes of reading).

### Entity Model

```
User
 └── LearningTopic (1:N)
      ├── name: "Spring Security"
      ├── description: "Deep dive into Spring Security 6..."
      ├── dailyStudyGoalMinutes: 15
      ├── active: true
      │
      ├── LearningSource (1:N)
      │    ├── sourceType: URL
      │    │   value: "https://spring.io/guides/gs/securing-web/"
      │    ├── sourceType: URL
      │    │   value: "https://docs.spring.io/spring-security/reference/"
      │    └── sourceType: SEARCH_QUERY
      │        value: "Spring Security 6 best practices 2024"
      │
      └── LearningDigest (1:N)
           ├── digestDate: 2026-04-13
           │   content: "# 📚 Digest: Spring Security\n\n## Key Points..."
           │   reflection: "I learned that..."
           │   generatedAt: 2026-04-13T05:00:12
           │
           └── digestDate: 2026-04-12
               content: "# 📚 Digest: Spring Security\n\n## Today's Focus..."
               reflection: null
```

### Source Types

| Type | What it does |
|---|---|
| `URL` | The engine fetches the web page, strips HTML (nav, footer, scripts), and extracts the text content |
| `SEARCH_QUERY` | The engine performs a Google Custom Search, gets the top 3 results, and fetches their content |

### Step-by-Step: How a Digest Is Generated

#### Step 1: Content Fetching (`ContentFetcherService`)

```java
public String fetchContentForSources(List<LearningSource> sources) {
    StringBuilder aggregated = new StringBuilder();
    for (LearningSource source : sources) {
        if (source.getSourceType() == SourceType.URL) {
            content = fetchUrl(source.getValue());      // Jsoup HTML parsing
        } else {
            content = fetchSearchResults(source.getValue()); // Google API + Jsoup
        }
        aggregated.append(content);
    }
    return aggregated.toString();
}
```

**URL Fetching** uses Jsoup:
- Connects to the URL with a 10-second timeout
- Uses a custom user agent: `"Mozilla/5.0 (compatible; DoItBot/1.0)"`
- Removes `<script>`, `<style>`, `<nav>`, `<footer>`, `<header>`, `<aside>` tags
- Extracts the body text
- Truncates to 8,000 characters per source

**Search Query Fetching** uses Google Custom Search API:
- Calls `https://www.googleapis.com/customsearch/v1` with the query
- Gets the top 3 results
- Fetches each result URL's full text via Jsoup
- Aggregates snippets + full text

#### Step 2: AI Summarization (`OpenAiSummaryService`)

The raw aggregated text is sent to an OpenAI-compatible API:

```java
String systemPrompt = String.format(
    "Tu es un assistant pédagogique expert. Tu dois créer un digest d'apprentissage quotidien " +
    "sur le sujet « %s ». Le digest doit être structuré, clair et lisible en environ %d minutes. " +
    "Utilise le format Markdown avec des titres, des points clés, et un résumé. " +
    "Termine par 2-3 questions de réflexion pour approfondir la compréhension.",
    topicName, studyMinutes
);
```

Key parameters:
- **Model**: Configurable via `OPENAI_MODEL` (default: `gpt-4o-mini`)
- **Base URL**: Configurable — works with OpenAI, Azure AI, GitHub Models
- **Max tokens**: `min(4000, studyMinutes * 200)` — scales with study goal
- **Temperature**: `0.7` — balanced creativity/accuracy

#### Step 3: Fallback Mode

If no API key is configured, the engine generates a **basic fallback digest**:
- Shows the raw content (truncated to 2,000 chars)
- Adds generic reflection questions
- Includes a note that AI summarization is unavailable

#### Step 4: Storage

The generated digest is saved as a `LearningDigest`:
- `topic` — Which learning topic this belongs to
- `digestDate` — Today's date
- `content` — The Markdown-formatted digest text
- `generatedAt` — Exact generation timestamp
- `reflection` — Initially null, filled in by the user later

### Uniqueness Constraint

```java
@Table(name = "learning_digests",
       uniqueConstraints = @UniqueConstraint(columnNames = {"topic_id", "digest_date"}))
```

Only **one digest per topic per day** is allowed. If a digest already exists for today, the generator skips it.

---

## 12. 🔬 Digestion System — In Depth

The digestion system is the **scheduled automation** that powers the Learning Engine. Let's break down every piece.

### The Scheduler (`DigestGeneratorScheduler`)

```java
@Scheduled(cron = "0 0 5 * * *", zone = "Europe/Paris")
@Transactional
public void generateDailyDigests() { ... }
```

**Runs every day at 5:00 AM (Europe/Paris)**. Here's the complete algorithm:

```
START generateDailyDigests()
│
├── Fetch all active topics: topicRepository.findByActiveTrue()
│
├── For each active topic:
│   │
│   ├── Does a digest already exist for today?
│   │   └── YES → Skip (idempotent)
│   │
│   ├── Does the topic have at least one source?
│   │   └── NO → Skip (nothing to fetch)
│   │
│   ├── Fetch raw content from all sources
│   │   └── ContentFetcherService.fetchContentForSources(sources)
│   │
│   ├── Is the fetched content blank?
│   │   └── YES → Skip (nothing to summarize)
│   │
│   ├── Generate digest via AI
│   │   └── OpenAiSummaryService.generateDigest(topicName, rawContent, studyMinutes)
│   │
│   ├── Save digest to database
│   │   └── new LearningDigest(topic, today, digestContent, now())
│   │
│   └── Catch any exception → log error, continue to next topic
│
└── Log summary: "X digests created, Y skipped out of Z active topics"
```

### On-Demand Generation

Users can also trigger digest generation manually from the UI:

```
POST /api/learning/topics/{topicId}/digests/generate
```

This calls `digestGenerator.generateDigestForTopic(topicId)` which:
1. Returns the existing digest if one already exists for today (idempotent)
2. Otherwise follows the same fetch → summarize → save pipeline

### The Reflection System

After reading a digest, users can write a **reflection** — personal notes about what they learned, questions they have, or connections they made.

```
PATCH /api/learning/digests/{digestId}/reflection
Body: { "reflection": "Today I learned that JWT tokens..." }
```

This is saved on the `LearningDigest.reflection` field. The UI shows:
- A text area below the digest content
- A "Save" button that calls `saveReflection()`
- Previous reflections are visible when reviewing past digests

### Frontend: The Learning Hub

The `LearningHubComponent` has two tabs:

**Tab 1: Topics**
- List of all learning topics with their sources
- Create/edit/delete topics
- Add/remove sources per topic
- Expand a topic to see its sources
- "Generate Digest" button per topic
- "Generate All Digests" button for batch generation

**Tab 2: Digests**
- Shows today's digests for all topics
- Click a digest to read it
- Built-in Markdown renderer (no external dependency)
- Write and save reflections

### Markdown Rendering

The `LearningHubComponent` includes a lightweight Markdown-to-HTML converter:

```typescript
formatMarkdown(md: string): string {
    // Handles: h1-h3, bold, italic, code, blockquotes,
    // lists, links, horizontal rules, paragraphs
}
```

This avoids adding a heavy Markdown library — it's sufficient for the structured digest format.

### Configuration

The Learning Engine requires these environment variables:

| Variable | Required | Default | Purpose |
|---|---|---|---|
| `OPENAI_API_KEY` | No* | (empty) | API key for OpenAI/Azure AI |
| `OPENAI_MODEL` | No | `gpt-4o-mini` | LLM model to use |
| `OPENAI_BASE_URL` | No | `https://models.inference.ai.azure.com` | API endpoint |
| `GOOGLE_SEARCH_API_KEY` | No | (empty) | Google Custom Search API key |
| `GOOGLE_SEARCH_CX` | No | (empty) | Google Custom Search Engine ID |

\* Without `OPENAI_API_KEY`, digests are generated in fallback mode (raw content + generic questions).

### Complete Data Flow Diagram

```
 ┌─────────────────────────────────────────────────────────────────────────┐
 │                    DIGEST GENERATION PIPELINE                           │
 │                                                                         │
 │  ┌──────────┐     ┌──────────────────┐     ┌────────────────────┐      │
 │  │ Scheduler│────>│ For each active  │────>│ ContentFetcher     │      │
 │  │ 5:00 AM  │     │ topic with       │     │ Service            │      │
 │  │ daily    │     │ sources          │     │                    │      │
 │  └──────────┘     └──────────────────┘     │ ┌──────────────┐  │      │
 │       OR                                    │ │  URL source  │  │      │
 │  ┌──────────┐                               │ │  → Jsoup     │  │      │
 │  │ Manual   │                               │ │  → text      │  │      │
 │  │ trigger  │                               │ └──────────────┘  │      │
 │  │ via API  │                               │ ┌──────────────┐  │      │
 │  └──────────┘                               │ │  SEARCH src  │  │      │
 │                                             │ │  → Google API│  │      │
 │                                             │ │  → top 3 URLs│  │      │
 │                                             │ │  → Jsoup     │  │      │
 │                                             │ └──────────────┘  │      │
 │                                             └────────┬───────────┘      │
 │                                                      │                  │
 │                                               Raw text content          │
 │                                                      │                  │
 │                                                      ▼                  │
 │                                             ┌────────────────────┐      │
 │                                             │ OpenAiSummary      │      │
 │                                             │ Service            │      │
 │                                             │                    │      │
 │                                             │ System prompt:     │      │
 │                                             │ "Expert pedagogy   │      │
 │                                             │  assistant..."     │      │
 │                                             │                    │      │
 │                                             │ → Structured MD    │      │
 │                                             │ → Key points       │      │
 │                                             │ → Reflection Qs    │      │
 │                                             └────────┬───────────┘      │
 │                                                      │                  │
 │                                               Markdown digest           │
 │                                                      │                  │
 │                                                      ▼                  │
 │                                             ┌────────────────────┐      │
 │                                             │ LearningDigest     │      │
 │                                             │ (saved to DB)      │      │
 │                                             │                    │      │
 │                                             │ topic_id + date    │      │
 │                                             │ = unique           │      │
 │                                             └────────────────────┘      │
 │                                                      │                  │
 │                                                      ▼                  │
 │                                             ┌────────────────────┐      │
 │                                             │ User reads digest  │      │
 │                                             │ + writes reflection│      │
 │                                             └────────────────────┘      │
 └─────────────────────────────────────────────────────────────────────────┘
```

---

## 13. Notification & Celebration Systems

### Desktop Notifications (`NotificationService`)

Uses the browser's **Notification API** to send desktop notifications:

```typescript
// Request permission on first pomodoro start
async requestPermission(): Promise<boolean> {
    const result = await Notification.requestPermission();
    return result === 'granted';
}

// Send a notification
notify(title: string, body: string): void {
    const notification = new Notification(title, { body, icon: '/favicon.ico' });
    setTimeout(() => notification.close(), 5000);  // Auto-close after 5s
}
```

Used by the Pomodoro timer to alert when a phase ends:
- 🍅 "Pomodoro terminé !" — when a work session ends
- ⏰ "Pause terminée !" — when a break ends

### Celebration Service (`CelebrationService`)

Uses the **canvas-confetti** library to create confetti animations when tasks are completed.

The celebration is a **3-burst sequence**:
1. **Main burst** (t=0ms): 70 colorful particles, 60° spread
2. **Sparkle halo** (t=140ms): 28 white/pastel circles, 90° spread
3. **Ribbon pop** (t=260ms): 20 brand-colored squares, 40° spread

```typescript
celebrate(element?: HTMLElement | null): void {
    const origin = this.getOrigin(element);
    // Origin is calculated relative to the clicked element
    // or defaults to top-center of viewport
    
    confetti({ particleCount: 70, spread: 60, origin, colors: BRAND_COLORS, ... });
    setTimeout(() => confetti({ particleCount: 28, shapes: ['circle'], ... }), 140);
    setTimeout(() => confetti({ particleCount: 20, shapes: ['square'], ... }), 260);
}
```

### Toast Notifications (`ToastService`)

In-app toast messages for feedback (success, error, info). Used alongside desktop notifications for Pomodoro events and other user actions.

---

## 14. Theme System (Dark Mode)

### Implementation

The `ThemeService` uses Angular Signals with a side `effect()` for DOM manipulation:

```typescript
private darkMode = signal<boolean>(this.getInitialTheme());

constructor() {
    effect(() => {
        const isDark = this.darkMode();
        document.documentElement.classList.toggle('dark', isDark);
        localStorage.setItem('theme', isDark ? 'dark' : 'light');
    });
}
```

### Theme Detection Priority

1. **localStorage** — If user previously chose a theme, use it
2. **System preference** — `window.matchMedia('(prefers-color-scheme: dark)')`
3. **Default** — Light mode

### How It Works with Tailwind

Tailwind CSS is configured in `dark:` variant mode. When `<html class="dark">` is set:
- `bg-white` becomes `dark:bg-gray-900`
- `text-gray-900` becomes `dark:text-white`
- All components use Tailwind's dark variant classes

---

## 15. Frontend Architecture Deep Dive

### Standalone Components

Angular 19's **standalone components** are used throughout — no `NgModule` declarations needed:

```typescript
@Component({
    selector: 'app-learning-hub',
    standalone: true,
    imports: [CommonModule, FormsModule],
    templateUrl: './learning-hub.component.html',
})
```

### Signals vs RxJS

The app uses a **hybrid approach**:

| Use Case | Technology |
|---|---|
| UI state (loading, form values, toggles) | **Signals** |
| HTTP requests | **RxJS Observables** |
| Auth state | **Signals** (set from HTTP responses) |
| Pomodoro timer state | **Signals** |
| Computed/derived values | **Computed Signals** |

### Lazy Loading

All routes use **lazy loading** via `loadComponent`:

```typescript
{ path: 'learning', loadComponent: () => 
    import('./components/learning-hub/learning-hub.component')
    .then(m => m.LearningHubComponent) 
}
```

This means each page's code is only loaded when the user navigates to it, reducing initial bundle size.

### Route Structure

```
/login          → LoginComponent
/register       → RegisterComponent
/               → LayoutComponent (shell with sidebar/header)
  ├── /calendar    → TodoCalendarComponent (default)
  ├── /todos/:id   → TodoDetailComponent
  ├── /kanban      → KanbanBoardComponent
  ├── /pomodoro    → PomodoroComponent
  ├── /learning    → LearningHubComponent
  └── /settings    → SettingsComponent
```

### Logging Service

A custom `LoggingService` wraps `console.*` with:
- **Timestamps** in ISO format
- **Log levels** (debug, info, warn, error)
- **Context tags** per service/component
- **Configurable minimum level** via environment

```
[2026-04-13T10:30:15.123Z] [INFO] [AuthService] Connexion réussie : john
[2026-04-13T10:30:16.456Z] [DEBUG] [TodoService] 12 todos récupérés
```

### SCSS Architecture

The styles are organized with a modular SCSS system:

```
scss/
├── _variables.scss    → CSS custom properties (colors, spacing)
├── _reset.scss        → CSS reset/normalize
├── _typography.scss   → Font styles
├── _mixins.scss       → Reusable SCSS mixins
├── _buttons.scss      → Button styles
├── _forms.scss        → Form input styles
├── _cards.scss        → Card component styles
├── _modals.scss       → Modal/dialog styles
├── _badges.scss       → Status badges
├── _calendar.scss     → Calendar-specific styles
├── _pomodoro.scss     → Pomodoro timer styles
├── _layout.scss       → Layout & grid
├── _animations.scss   → CSS animations
└── _utilities.scss    → Utility classes
```

### Custom Pipes

Angular pipes encapsulate reusable display logic:

| Pipe | Purpose |
|---|---|
| `CriticalityPipe` | Converts criticality enum to display label/icon |
| `ProgressColorPipe` | Returns CSS color class based on progress percentage |
| `StatusBadgePipe` | Returns CSS class for status badges |
| `StatusLabelPipe` | Converts status enum to French label |

---

## 16. Backend Architecture Deep Dive

### Layered Architecture

```
Controller Layer (REST endpoints)
        │
        ▼
Service Layer (Business logic)
        │
        ▼
Repository Layer (Data access)
        │
        ▼
Entity Layer (Domain model)
```

### BaseEntity Pattern

All timestamped entities extend `BaseEntity`:

```java
@MappedSuperclass
public abstract class BaseEntity {
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
```

This ensures `createdAt` and `updatedAt` are automatically managed by JPA lifecycle callbacks.

### CurrentUserService

A centralized service for getting the authenticated user:

```java
@Service
@RequiredArgsConstructor
public class CurrentUserService {
    private final UserRepository userRepository;
    
    public User getCurrentUser() {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }
}
```

This is injected into every service that needs to scope queries to the current user.

### Mapper Layer

Dedicated mapper classes handle Entity → DTO conversion:

```
mapper/
├── LabelMapper.java
├── LearningDigestMapper.java
├── LearningTopicMapper.java
├── MilestoneMapper.java
└── TodoOccurrenceMapper.java
```

### Scheduled Jobs

The app has **two scheduled jobs** using Spring's `@Scheduled`:

| Job | Cron | Timezone | Purpose |
|---|---|---|---|
| `DigestGeneratorScheduler.generateDailyDigests()` | `0 0 5 * * *` | Europe/Paris | Generate learning digests at 5 AM |
| `OccurrenceSchedulerService.closeYesterdayOccurrences()` | `0 0 0 * * *` | Europe/Paris | Close pending occurrences at midnight |

### Transaction Management

The app uses `@Transactional` annotations:
- `@Transactional(readOnly = true)` — For read-only operations (enables JPA optimizations)
- `@Transactional` — For write operations
- Service methods that call multiple repositories are wrapped in transactions for consistency

---

## 17. Database & Schema Management

### Liquibase

The database schema is managed by **Liquibase** — a database migration tool:

```yaml
# application.yml
spring:
  liquibase:
    change-log: classpath:db/changelog/db.changelog-master.yaml
    default-schema: do_it_db
  jpa:
    hibernate:
      ddl-auto: validate  # Only validates, never modifies schema
```

**`ddl-auto: validate`** means Hibernate will verify the schema matches the entities at startup but will **never modify the database** — all changes go through Liquibase changelogs.

### Database Tables

```
do_it_db schema:
├── users
├── todos
├── milestones
├── todo_recurrence_days (ElementCollection)
├── labels
├── todo_labels (join table)
├── todo_occurrences
├── pomodoro_sessions
├── learning_topics
├── learning_sources
├── learning_digests
└── databasechangelog (Liquibase tracking)
```

### Entity Relationships

```
                    ┌──────────┐
                    │  users   │
                    └────┬─────┘
                         │ 1:N
          ┌──────────────┼──────────────┬────────────────┐
          ▼              ▼              ▼                ▼
    ┌──────────┐  ┌──────────┐  ┌──────────────┐  ┌───────────────┐
    │  todos   │  │  labels  │  │  pomodoro    │  │ learning      │
    │          │  │          │  │  _sessions   │  │ _topics       │
    └──┬───┬───┘  └──────────┘  └──────────────┘  └──┬────────┬──┘
       │   │         M:N                              │        │
       │   └──── todo_labels                          │        │
       │                                              ▼        ▼
       ├──→ milestones (1:N)                   learning   learning
       │                                       _sources   _digests
       └──→ todo_occurrences (1:N)             (1:N)      (1:N)
```

---

## 18. Security Architecture

### Defense Layers

```
Request from browser
        │
        ▼
   ┌────────────────────┐
   │  CORS Filter       │  Only allows localhost:4200/3000/8080
   └────────┬───────────┘
            │
            ▼
   ┌────────────────────┐
   │  JWT Auth Filter   │  Extracts & validates JWT from cookie
   └────────┬───────────┘
            │
            ▼
   ┌────────────────────┐
   │  Security Config   │  /api/auth/** = public, everything else = authenticated
   └────────┬───────────┘
            │
            ▼
   ┌────────────────────┐
   │  Ownership Checks  │  Every service method verifies user ownership
   └────────┬───────────┘
            │
            ▼
        Controller
```

### Security Best Practices Applied

| Practice | Implementation |
|---|---|
| Password hashing | BCrypt via `PasswordEncoder` |
| Token security | JWT in HttpOnly cookie (not accessible by JS) |
| CSRF prevention | Cookie `sameSite=Strict` + Stateless sessions |
| Tenant isolation | Every query filtered by `user.id` |
| Input validation | `@Valid` + Jakarta Validation on all DTOs |
| CORS restriction | Explicit allowed origins, methods, headers |
| Secret management | Environment variables for JWT_SECRET, DB credentials, API keys |

---

## 19. API Reference

### Authentication

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/api/auth/register` | ❌ | Register a new user |
| POST | `/api/auth/login` | ❌ | Login |
| POST | `/api/auth/logout` | ✅ | Logout (clears cookie) |
| GET | `/api/auth/me` | ✅ | Get current user profile |

### Todos

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/todos` | List all todos for current user |
| GET | `/api/todos/{id}` | Get a single todo with milestones, labels, occurrences |
| POST | `/api/todos` | Create a new todo |
| PUT | `/api/todos/{id}` | Update a todo |
| DELETE | `/api/todos/{id}` | Delete a todo |
| PATCH | `/api/todos/{id}/status` | Update todo status |
| PATCH | `/api/todos/{id}/complete` | Mark todo as DONE |
| GET | `/api/todos/{id}/occurrences` | List occurrences for a todo |
| PATCH | `/api/todos/{id}/occurrences/{occId}/status` | Update a specific occurrence status |

### Milestones

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/todos/{id}/milestones` | Add a milestone to a todo |
| PUT | `/api/milestones/{id}` | Update a milestone |
| DELETE | `/api/milestones/{id}` | Delete a milestone |

### Labels

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/labels` | List all labels |
| POST | `/api/labels` | Create a label |
| PUT | `/api/labels/{id}` | Update a label |
| DELETE | `/api/labels/{id}` | Delete a label |

### Pomodoro

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/pomodoro/sessions` | List all sessions |
| POST | `/api/pomodoro/sessions` | Record a completed session |

### Settings

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/settings` | Get user settings |
| PUT | `/api/settings` | Update user settings |

### Learning Engine

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/learning/topics` | List all learning topics |
| GET | `/api/learning/topics/{id}` | Get a topic with sources |
| POST | `/api/learning/topics` | Create a topic |
| PUT | `/api/learning/topics/{id}` | Update a topic |
| DELETE | `/api/learning/topics/{id}` | Delete a topic (cascades) |
| GET | `/api/learning/topics/{id}/sources` | List sources for a topic |
| POST | `/api/learning/topics/{id}/sources` | Add a source |
| DELETE | `/api/learning/topics/{id}/sources/{sourceId}` | Remove a source |
| GET | `/api/learning/digests/today` | Get today's digests |
| GET | `/api/learning/topics/{id}/digests` | List all digests for a topic |
| GET | `/api/learning/topics/{id}/digests/date?date=YYYY-MM-DD` | Get digest by date |
| POST | `/api/learning/topics/{id}/digests/generate` | Manually trigger digest generation |
| PATCH | `/api/learning/digests/{id}/reflection` | Save a reflection on a digest |

---

## 20. Data Flow Diagrams

### Creating a Recurring Task

```
User fills form (title, recurrence=WEEKLY, days=[1,3,5])
        │
        ▼
Frontend: todoService.createTodo(request)
        │
        ▼
Backend: POST /api/todos
        │
        ▼
TodoService.createTodo():
   1. Build Todo entity
   2. Save to DB
   3. recurrenceType != NONE?
      YES → occurrenceGeneratorService.generateOccurrencesForTodo(id)
             │
             ▼
        Delete any existing future occurrences
        Generate dates for next 3 months where dayOfWeek ∈ {1,3,5}
        Create TodoOccurrence for each date
        Save all occurrences
   4. Return TodoResponse with occurrences
```

### Reading Today's Learning Digest

```
User opens Learning Hub → "Digests" tab
        │
        ▼
Frontend: learningService.getTodayDigests()
        │
        ▼
Backend: GET /api/learning/digests/today
        │
        ▼
LearningDigestService.getTodayDigests():
   1. Get current user
   2. Query: findByTopicUserIdAndDigestDate(userId, today)
   3. Map each LearningDigest → LearningDigestResponse
   4. Return list
        │
        ▼
Frontend: Display digests
   - Render Markdown content with formatMarkdown()
   - Show reflection input if user wants to write one
```

---

## 21. Key Design Patterns Used

### 1. Builder Pattern
All entities use a custom builder for construction:
```java
Todo.builder()
    .title("Learn Angular")
    .status(TodoStatus.TODO)
    .user(user)
    .build();
```

### 2. Repository Pattern
Spring Data JPA repositories abstract database access:
```java
public interface TodoRepository extends JpaRepository<Todo, Long> {
    List<Todo> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<Todo> findByIdAndUserId(Long id, Long userId);
}
```

### 3. Interceptor / Filter Pattern
- **Backend**: `JwtAuthenticationFilter` intercepts every request for authentication
- **Frontend**: `authInterceptor` adds credentials and handles 401 errors

### 4. Guard Pattern
Angular's `authGuard` prevents unauthenticated access to protected routes.

### 5. Signal-Based Reactive State
```typescript
// State is declared as signals
private _phase = signal<PomodoroPhase>('WORK');
// Derived state auto-updates
readonly phaseLabel = computed(() => { /* derived from _phase */ });
```

### 6. Mapper Pattern
Dedicated mapper classes decouple entities from DTOs:
```java
@Component
public class LearningDigestMapper {
    public LearningDigestResponse mapDigestToResponse(LearningDigest digest) { ... }
}
```

### 7. Scheduler Pattern
Spring's `@Scheduled` for automated tasks (digest generation, occurrence cleanup).

### 8. Strategy Pattern (Implicit)
The `OccurrenceGeneratorService` uses different strategies per recurrence type:
```java
switch (todo.getRecurrenceType()) {
    case DAILY   -> generateDailyOccurrences(...);
    case WEEKLY  -> generateWeeklyOccurrences(...);
    case MONTHLY -> generateMonthlyOccurrences(...);
    case CUSTOM_DAYS -> generateCustomDayOccurrences(...);
}
```

### 9. Fallback Pattern
The `OpenAiSummaryService` gracefully degrades when the API key is missing:
```java
if (apiKey.isBlank()) {
    return generateFallbackDigest(topicName, rawContent, studyMinutes);
}
```

---

## 22. Glossary

| Term | Definition |
|---|---|
| **Todo** | A task or action item with a title, status, and optional metadata |
| **Milestone** | A sub-task within a todo, contributes to progress percentage |
| **Occurrence** | A single instance of a recurring task on a specific date |
| **Label** | A color-coded tag for categorizing todos |
| **Criticality** | Priority level of a task (LOW, MEDIUM, HIGH, CRITICAL) |
| **Pomodoro** | A timed work session, typically 25 minutes |
| **Phase** | The current pomodoro stage (WORK, SHORT_BREAK, LONG_BREAK) |
| **Learning Topic** | A subject the user wants to learn about |
| **Source** | A URL or search query attached to a learning topic |
| **Digest** | An AI-generated daily summary of learning material |
| **Reflection** | User's personal notes written after reading a digest |
| **Fallback Digest** | A basic digest generated when AI is not available |
| **JWT** | JSON Web Token — used for stateless authentication |
| **Signal** | Angular's fine-grained reactivity primitive (replaces BehaviorSubject) |
| **Standalone Component** | An Angular component that doesn't need a NgModule |
| **Liquibase** | Database migration tool that tracks schema changes |
| **Jsoup** | Java library for parsing HTML from web pages |

---

> **Last updated**: April 13, 2026  
> **App version**: Do-It v1.0  
> **Author**: Auto-generated deep dive documentation


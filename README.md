# BookNest — Online Bookstore Catalogue with Personalized Recommendations and Gemini Chatbot

BookNest is a full-stack bookstore application: a Spring Boot 3 / Java 17 backend with
JWT auth, MySQL, a rule-based recommendation engine, and a Gemini-backed chatbot; and a
React (Vite) frontend with a custom-designed dashboard.

## ⚠️ Read this first — how this project was built

This project was built entirely inside a sandboxed environment with **no internet
access and no Maven/MySQL installed**. That means:

- I wrote all backend Java files and frontend files by hand, and reviewed them
  manually (including a cross-check of every DTO field name against every place the
  frontend consumes it).
- I was **not able to run** `mvn test`, `mvn package`, `npm install`, or `npm run build`
  myself, because Maven Central and the npm registry were both unreachable from that
  sandbox, and there was no local MySQL server.
- Backend integration tests run against an **in-memory H2 database** (Spring profile
  `test`), specifically so you can verify most of the backend without MySQL if you want
  a fast first check.

**You are the first real compiler/test runner this code will meet.** Section 3 below
gives you the exact commands. If something fails, send me the error/stack trace and
I'll fix the underlying code — I won't pretend it already passed.

---

## 1. Project layout

```
booknest/
├── backend/    Java 17, Spring Boot 3, MySQL, JWT, Gemini chatbot
│   ├── mvnw, mvnw.cmd       Maven wrapper (see note below)
│   ├── pom.xml
│   ├── .env.example
│   └── src/main/java/com/booknest/{config,controller,dto,entity,exception,repository,security,service}
└── frontend/   React 18 + Vite, custom BookNest design system
    ├── package.json
    ├── .env.example
    └── src/{components,pages,services,context,hooks,styles}
```

## 2. Prerequisites (Windows)

1. **Java 17+ (JDK)** — https://adoptium.net (Temurin 17). Verify: `java -version`
2. **Maven** — https://maven.apache.org/download.cgi, add its `bin` folder to PATH.
   Verify: `mvn -version`
   *(A Maven Wrapper is included at `backend/mvnw.cmd`. I reproduced it from the
   standard Apache Maven Wrapper template from memory, without internet access to
   verify it byte-for-byte — if it doesn't work on your machine, just use `mvn`
   directly, which you've already installed. Every command below is shown with
   plain `mvn`; substitute `mvnw.cmd` if you prefer and confirm it works.)*
3. **Node.js 18+** — https://nodejs.org. Verify: `node -v` and `npm -v`
4. **MySQL 8.x** — https://dev.mysql.com/downloads/installer/. Remember your root
   password.
5. **(Optional) Gemini API key** — https://aistudio.google.com/apikey. Not required —
   the chatbot works in fallback mode without one (see Section 6).

## 3. Setup and run

### 3.1 Create the database

```
mysql -u root -p
CREATE DATABASE booknest;
exit;
```

Hibernate creates/updates all tables automatically on first backend startup
(`spring.jpa.hibernate.ddl-auto=update`) — you don't need to run any schema SQL.

### 3.2 Configure environment variables

Copy `backend/.env.example` and `frontend/.env.example` for reference. Spring Boot and
Vite don't auto-load `.env` files from a plain `mvn`/`npm` invocation, so set these as
real environment variables. Easiest in PowerShell (run once per terminal session, or
set permanently via *System Properties → Environment Variables*):

```powershell
$env:DB_HOST="localhost"
$env:DB_PORT="3306"
$env:DB_NAME="booknest"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your-mysql-root-password"
$env:JWT_SECRET="a-long-random-dev-string-at-least-32-characters"
$env:GEMINI_API_KEY=""   # leave blank to run the chatbot in fallback mode
```

For the frontend, create `frontend/.env` (Vite *does* read this one):

```
VITE_API_BASE_URL=http://localhost:8080/api
```

### 3.3 Backend — test, then run

From the `backend/` folder, with the environment variables above still set:

```powershell
cd backend
mvn clean test          # runs against in-memory H2 - no MySQL needed for this step
mvn spring-boot:run      # starts the real API against MySQL on http://localhost:8080
```

On first startup against MySQL you should see log lines like:
```
Seeded USER account: user@booknest.local
Seeded ADMIN account: admin@booknest.local
Seeded 119 fictional books across 17 categories.
```

Leave this terminal running.

### 3.4 Frontend — install and run

In a **new** terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. Sign in with one of the seeded accounts (Section 5).

### 3.5 Frontend production build

```powershell
npm run build
npm run preview   # optional local preview of the production build
```

## 4. Environment variables reference

| Variable | Where | Purpose | Default |
|---|---|---|---|
| `DB_HOST` / `DB_PORT` / `DB_NAME` / `DB_USERNAME` / `DB_PASSWORD` | backend | MySQL connection | `localhost` / `3306` / `booknest` / `root` / `root` |
| `JWT_SECRET` | backend | HMAC signing key for JWTs (32+ chars recommended) | dev placeholder - override in real use |
| `JWT_EXPIRATION_MS` | backend | Token lifetime | `86400000` (24h) |
| `GEMINI_API_KEY` | backend | Enables real Gemini responses; blank = fallback mode | blank |
| `GEMINI_API_MODEL` | backend | Gemini model name | `gemini-1.5-flash` |
| `CORS_ALLOWED_ORIGINS` | backend | Allowed frontend origin(s) | `http://localhost:5173` |
| `SERVER_PORT` | backend | Backend port | `8080` |
| `VITE_API_BASE_URL` | frontend (`.env`) | Backend API base URL | `http://localhost:8080/api` |

## 5. Demo accounts (seeded automatically)

| Role | Email | Password |
|---|---|---|
| User | `user@booknest.local` | `User@123` |
| Admin | `admin@booknest.local` | `Admin@123` |

Admin can manage the catalogue at `/admin/books` in the frontend.

## 6. Gemini chatbot — with and without a key

- **With `GEMINI_API_KEY` set**: `POST /api/chat` queries the real book catalogue for
  matching titles, sends them to Gemini with an instruction to only reference those
  real books, and returns Gemini's natural-language reply plus the matched books.
- **Without a key (or if Gemini is unreachable)**: the endpoint still returns `200 OK`
  with a deterministic fallback reply ("AI service is currently unavailable. I can
  still help you browse the BookNest catalogue.") plus the same real matched books -
  the backend never crashes and the rest of the app is unaffected.

Try it via the "AI Assistant" tab, e.g.: "Find beginner Java books under Rs 500",
"What should I read next?", "Show highly rated Python books".

## 7. API overview

| Method | Path | Auth |
|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login` | public |
| GET | `/api/books`, `/api/books/{id}`, `/api/books/search`, `/api/books/category/{c}` | public |
| POST/PUT/DELETE | `/api/books...` | ADMIN |
| GET/POST/PUT/DELETE | `/api/cart...` | USER |
| GET/POST/DELETE | `/api/wishlist...` | USER |
| POST/GET | `/api/orders/checkout`, `/api/orders...` | USER |
| GET | `/api/recommendations` | USER |
| GET | `/api/dashboard/summary` | USER |
| POST | `/api/chat` | USER |
| GET | `/api/health` | public |

## 8. Local verification checklist

This maps to the spec's required verification steps. Checked items were confirmed by
careful manual code review (I could not execute them in my sandbox). Unchecked items
can only be confirmed by actually running the commands above on your machine.

- [ ] Backend compiles (`mvn clean compile`)
- [ ] Backend tests pass (`mvn test`) - covers auth, books, search, cart, orders,
      recommendations, chat fallback (see `backend/src/test/java/com/booknest/`)
- [ ] Backend starts against MySQL and `/api/health` returns `{"status":"UP"}`
- [ ] MySQL connection + schema creation succeeds
- [ ] Seed data appears (2 accounts, 119 books) - check the startup logs
- [ ] Register/login work end-to-end from the UI
- [ ] JWT-protected endpoints reject requests without a token (401) and accept them with one
- [ ] Book search/category/price/difficulty filters return correct results
- [ ] Recommendations change after viewing/purchasing books in different categories
- [ ] Cart, wishlist, and checkout work from the UI and update order history
- [ ] Frontend builds (`npm run build`) with no errors
- [ ] Frontend talks to the backend (network tab shows successful `/api/...` calls)
- [ ] Chatbot returns real book results with a Gemini key configured
- [ ] Chatbot falls back gracefully without a key (try it right after `mvn spring-boot:run`
      with `GEMINI_API_KEY` blank)
- [x] DTO field names cross-checked between every backend response and every frontend
      consumer (e.g. `difficultyLevel`, `coverImage`, `totalAmount`, `aiGenerated`, etc.) -
      no naming mismatches found in review
- [x] Security rules reviewed: public endpoints match the spec, cart/wishlist/orders/
      recommendations/chat/dashboard all require auth, book writes require ADMIN

## 9. Troubleshooting

- **`Communications link failure` / can't connect to MySQL**: confirm MySQL is running
  (Services app -> look for "MySQL80" or similar) and `DB_PASSWORD` matches what you set
  during install.
- **Port already in use**: change `SERVER_PORT` (backend) or the Vite port in
  `frontend/vite.config.js`.
- **CORS errors in the browser console**: make sure `CORS_ALLOWED_ORIGINS` matches the
  exact origin the frontend is served from (default `http://localhost:5173`).
- **`mvnw.cmd` fails to download the wrapper jar**: use `mvn` directly instead - it's
  functionally identical for every command in this README.
- **Login fails with seeded accounts**: check the backend startup log for the
  "Seeded USER/ADMIN account" lines - if they're missing, the `users` table might
  already have rows in it from a previous run with different seed logic; drop and
  recreate the `booknest` database and restart.

## 10. What's intentionally simple (per spec)

No microservices, no Docker, no AWS, no ML models, no payment gateway - checkout is a
simulation. The recommendation engine is a transparent, explainable point-scoring
system (see `RecommendationService.java`), not machine learning. Book covers are
locally generated SVGs (`BookCover.jsx`), not external image URLs.

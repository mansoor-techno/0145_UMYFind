# UMYFind – Campus Lost & Found

**UMYFind – Aplikasi Pelaporan dan Pencarian Barang Hilang di Lingkungan Kampus**

UMYFind helps students of Universitas Muhammadiyah Yogyakarta report lost and found items, search them, and get them back after an admin verifies ownership.

| | |
| --- | --- |
| Student | Mohammed Mansoor Abdullah Abdo – NIM 20240140145 |
| Course | Mobile App Development 2026 |
| Lecturer | HARIS, S.T., M.Eng. |
| Theme | Lingkungan & Sosial |
| Requirements | [Software Requirement Specification (PDF)](docs/UMYFind_SRS.pdf) |

## Tech stack

| Part | Technology |
| --- | --- |
| Android app | Kotlin, Jetpack Compose, Material 3, Navigation Compose, MVVM (ViewModel + StateFlow) |
| Networking | Retrofit, OkHttp, Gson |
| Local storage | Preferences DataStore (tokens), JSON files (saved items, drafts) – no Room |
| Backend | Node.js 20, Express, REST API with JSON |
| Auth | JWT access token (15 min) + rotating refresh token (7 days), bcrypt |
| Database | MySQL 8.0 |

## Feature status

Updated every week (Guideline C.1 and E.5).

| SRS | Feature | Backend | Android | Status |
| --- | --- | --- | --- | --- |
| 3.1 | Register, login, JWT, refresh token, logout | Done | Done | Done (Week 1) |
| 3.2 | Role-based authorization (Student / Admin) | Done | Done | Done (Week 1) |
| 3.5 | Categories – list and search | Done | Done | Done (Week 1) |
| 3.5 | Categories – create, edit, delete (admin) | Done | Not started | In progress |
| 3.3 | Item reports CRUDS with dynamic fields | Not started | Not started | Week 2 |
| 3.7 | Saved items (local JSON file CRUDS) | – | Not started | Week 2 |
| 3.8 | Local photo and draft storage | – | Not started | Week 2 |
| 3.4 | Claim requests CRUDS + admin review | Not started | Not started | Week 3 |
| 3.6 | User management and profile | Not started | Not started | Week 3 |
| 3.9 | Admin dashboard and status management | Not started | Not started | Week 3 |

## Progress log

| Week | Work done |
| --- | --- |
| 1 | Project structure, MySQL schema and seed, auth API (register, login, refresh, logout, me), role middleware, categories API. Android: Compose project, theme, Navigation Compose with student and admin graphs, MVVM, Retrofit with automatic token refresh, Splash, Login, Register, student home and admin categories screens. |

## Project structure

```
backend/                 Node.js + Express REST API
  database/schema.sql    MySQL tables (SRS 6.1)
  database/seed.js       Admin account and default categories
  src/routes/            URL -> controller
  src/controllers/       Request handling and validation
  src/models/            SQL queries
  src/middleware/        JWT auth, role check, errors
android/                 Android Studio project (Kotlin + Jetpack Compose)
  app/src/main/java/id/ac/umy/umyfind/
    data/                Models, Retrofit API, DataStore, repositories
    di/                  App container and ViewModel factory
    navigation/          Routes and the NavHost
    ui/                  Screens and ViewModels, one package per feature
    util/                Form validators
docs/                    SRS document
```

## How to run

### 1. Database (MySQL 8)

Start MySQL (for example from XAMPP or MySQL Workbench).

### 2. Backend

```bash
cd backend
npm install
cp .env.example .env      # on Windows: copy .env.example .env
# open .env and set DB_PASSWORD and a long JWT_SECRET
npm run db:init           # creates the umyfind database and tables
npm run db:seed           # adds the admin account and categories
npm start                 # API on http://localhost:3000
```

Check it works: open http://localhost:3000/api/health in a browser.

### 3. Android app

1. Open the `android` folder in Android Studio and wait for Gradle sync.
2. Start an emulator and press Run.
3. The app calls the API at `http://10.0.2.2:3000/api/`, which is your computer as seen from the emulator.
   On a real phone, change `BASE_URL` in `android/app/build.gradle.kts` to your laptop's Wi-Fi IP and add that IP to `app/src/main/res/xml/network_security_config.xml`.

### Demo accounts

| Role | Email | Password |
| --- | --- | --- |
| Admin | admin@umyfind.ac.id | Admin12345 |
| Student | Register a new account in the app | |

## REST API

All responses use `{ "success": true, "message": "...", "data": ... }`. Errors use `success: false` and may include field `errors`.

| Method | Endpoint | Role | Status |
| --- | --- | --- | --- |
| GET | `/api/health` | Public | Done |
| POST | `/api/auth/register` | Public | Done |
| POST | `/api/auth/login` | Public | Done |
| POST | `/api/auth/refresh` | Public | Done |
| POST | `/api/auth/logout` | Logged in | Done |
| GET | `/api/auth/me` | Logged in | Done |
| GET | `/api/categories?q=` | Logged in | Done |
| GET | `/api/categories/:id` | Logged in | Done |
| POST / PUT / DELETE | `/api/categories`, `/api/categories/:id` | Admin | Done |
| | Reports, claims, users, dashboard | | Weeks 2–3 |

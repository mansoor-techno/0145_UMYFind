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
| Networking | Retrofit, OkHttp |
| JSON | kotlinx.serialization (API responses and local JSON files) |
| Local storage | Preferences DataStore (tokens), JSON files (saved items, drafts) – no Room |
| Backend | Node.js 20, Express, REST API with JSON |
| Auth | JWT access token (15 min) + rotating refresh token (7 days), bcrypt |
| Database | MySQL 8.0 |
| Images | Coil (Android), multer (backend uploads) |

## Feature status

Updated every week (Guideline C.1 and E.5).

| SRS | Feature | Backend | Android | Status |
| --- | --- | --- | --- | --- |
| 3.1 | Register, login, JWT, refresh token, logout | Done | Done | Done (Week 1) |
| 3.2 | Role-based authorization (Student / Admin) | Done | Done | Done (Week 1) |
| 3.5 | Categories CRUDS with dynamic fields (admin) | Done | Done | Done (Week 2) |
| 3.3 | Item reports CRUDS with photo and dynamic fields | Done | Done | Done (Week 2) |
| 3.3 | Home feed, search and filters, My Reports | Done | Done | Done (Week 2) |
| 3.7 | Saved items (local JSON file CRUDS) | – | Done | Done (Week 2) |
| 3.8 | Local photo and draft storage | – | Done | Done (Week 2) |
| 3.4 | Claim requests CRUDS + admin review | Not started | Not started | Week 3 |
| 3.6 | User management and profile editing | Not started | Not started | Week 3 |
| 3.9 | Admin dashboard and status management | Not started | Not started | Week 3 |

## Progress log

| Week | Work done |
| --- | --- |
| 2 | Aligned the code with the submitted SRS: JSON with kotlinx.serialization (SRS 4.3), seed.sql (SRS 6.2), package layout data / ui / navigation / util (SRS 6.2), category filter chips (SRS 3.5.2), field count on categories (CAT-2), "Load more" button (REP-6), phone shown only when the reporter allows it (REP-7, SEC-8), pull-to-refresh on all lists (SRS 4.1). Reports API with photo upload (multer), validation of category fields, search, filters and paging. Android: home feed with Lost / Found tabs, search with filter sheet, report detail, create and edit form with dynamic fields, camera or gallery photo compressed to a local file, drafts saved as JSON, My Reports, Saved Items stored in a local JSON file, admin category editor and admin reports list. |
| 1 | Project structure, MySQL schema and seed, auth API (register, login, refresh, logout, me), role middleware, categories API. Android: Compose project, theme, Navigation Compose with student and admin graphs, MVVM, Retrofit with automatic token refresh, Splash, Login, Register, student home and admin categories screens. |

## Project structure

```
backend/                 Node.js + Express REST API
  database/schema.sql    MySQL tables (SRS 6.1)
  database/seed.sql      Admin account and default categories
  database/init.js       Runs schema.sql or seed.sql (npm run db:init / db:seed)
  src/routes/            URL -> controller
  src/controllers/       Request handling and validation
  src/models/            SQL queries
  src/middleware/        JWT auth, role check, errors
android/                 Android Studio project (Kotlin + Jetpack Compose)
  app/src/main/java/id/ac/umy/umyfind/
    data/                Models, Retrofit API, local files, repositories, app container
    navigation/          Routes and the NavHost
    ui/                  Screens and ViewModels, one package per feature, ViewModel factory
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
# or import database/schema.sql and then database/seed.sql in phpMyAdmin
npm start                 # API on http://localhost:3000
```

Check it works: open http://localhost:3000/api/health in a browser.

### 3. Android app

1. Open the `android` folder in Android Studio and wait for Gradle sync.
2. Start an emulator and press Run.
3. The app calls the API at `http://10.0.2.2:3000/api/`, which is your computer as seen from the emulator.
   On a real phone, change `BASE_URL` in `android/app/build.gradle.kts` to your laptop's Wi-Fi IP and add that IP to `app/src/main/res/xml/network_security_config.xml`.

### Local files the app keeps on the phone

| File | What it holds |
| --- | --- |
| `files/saved_items_<userId>.json` | Saved items with personal notes |
| `files/report_draft_<userId>.json` | One unfinished report form |
| `files/report_images/*.jpg` | Photos compressed to 1280 px before upload |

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
| GET | `/api/reports?q=&type=&categoryId=&status=&from=&to=&page=` | Logged in | Done |
| GET | `/api/reports/mine` | Logged in | Done |
| GET | `/api/reports/:id` | Logged in | Done |
| POST | `/api/reports` (multipart, field `photo`) | Logged in | Done |
| PUT | `/api/reports/:id` (multipart) | Owner while OPEN, or admin | Done |
| DELETE | `/api/reports/:id` | Owner, or admin | Done |
| GET | `/uploads/:filename` | Public | Done |
| | Claims, users, dashboard, report status | | Week 3 |

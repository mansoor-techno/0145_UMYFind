# UMYFind – Campus Lost & Found

**UMYFind – Aplikasi Pelaporan dan Pencarian Barang Hilang di Lingkungan Kampus**

UMYFind helps students of Universitas Muhammadiyah Yogyakarta report lost and found items, search them, and get them back after an admin verifies ownership.

| | |
| --- | --- |
| Student | Mohammed Mansoor Abdullah Abdo – NIM 20240140145 |
| Course | Mobile App Development 2026 |
| Lecturer | HARIS, S.T., M.Eng. |
| Theme | Lingkungan & Sosial |
| Requirements | [Software Requirement Specification v1.1 (PDF)](docs/UMYFind_SRS.pdf) |
| Mobile repository | This repository (Android app) |
| API repository | [0145_API_UMYFind](https://github.com/mansoor-techno/0145_API_UMYFind) (Node.js + Express + PostgreSQL backend) |

## Screenshots

| Login | Home feed | Report detail |
| --- | --- | --- |
| <img src="docs/screenshots/login.jpg" width="230" alt="Login"> | <img src="docs/screenshots/home.jpg" width="230" alt="Home feed"> | <img src="docs/screenshots/report-detail.jpg" width="230" alt="Report detail"> |
| Report form with dynamic fields | My claims | Saved items (local file) |
| <img src="docs/screenshots/report-form.jpg" width="230" alt="Report form with dynamic fields"> | <img src="docs/screenshots/my-claims.jpg" width="230" alt="My claims"> | <img src="docs/screenshots/saved-items.jpg" width="230" alt="Saved items (local file)"> |
| Admin dashboard | Admin: review claims | Admin: reports, dark theme |
| <img src="docs/screenshots/admin-dashboard.jpg" width="230" alt="Admin dashboard"> | <img src="docs/screenshots/admin-claims.jpg" width="230" alt="Admin: review claims"> | <img src="docs/screenshots/admin-reports-dark.jpg" width="230" alt="Admin: reports, dark theme"> |

## Tech stack

| Part | Technology |
| --- | --- |
| Android app | Kotlin, Jetpack Compose, Material 3, Navigation Compose, MVVM (ViewModel + StateFlow) |
| Networking | Retrofit, OkHttp |
| JSON | kotlinx.serialization (API responses and local JSON files) |
| Local storage | Preferences DataStore (tokens), JSON files (saved items, drafts) – no Room |
| Backend ([API repository](https://github.com/mansoor-techno/0145_API_UMYFind)) | Node.js 20, Express, REST API with JSON |
| Auth | JWT access token (15 min) + rotating refresh token (7 days), bcrypt |
| Database | PostgreSQL in the cloud (Neon) |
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
| 3.4 | Claim requests CRUDS + admin review | Done | Done | Done (Week 3) |
| 3.6 | User management and profile editing | Done | Done | Done (Week 3) |
| 3.9 | Admin dashboard and status management | Done | Done | Done (Week 3) |

## Progress Mingguan (Weekly Progress)

The timeline of UMYFind, written from the real git commit history. Since week 2, every part is built on its own `feature/*` branch and merged into `develop`; `develop` is merged into `main` at the end of the week.

### 📅 Minggu 1 / Week 1 (30 Nov 2026 – 6 Dec 2026)

- **Project setup and documents** (`bc84509`, `8ba2128`): SRS document, `.gitignore`, Node.js project with `.env.example` configuration.
- **Database** (`a55d829`): MySQL schema for users, categories, item reports, claim requests and refresh tokens, with init and seed scripts.
- **Backend foundation** (`d900615`): JSON response envelope, input validators and central error handling.
- **Authentication API** (`018b9d0`): register, login, logout and `me`, 15-minute JWT access token and rotating 7-day refresh token, bcrypt passwords.
- **Authorization and categories API** (`41bb004`): role check middleware (Student / Admin), categories API and server entry point.
- **Android project and theme** (`631263d`, `857d7f2`): Jetpack Compose project setup and Material 3 theme.
- **Android data layer** (`4f6ca78`): Retrofit API, DataStore for tokens and automatic token refresh.
- **Shared code** (`174fd38`): form validators with unit tests and reusable UI components.
- **Auth screens (MVVM)** (`4bd8484`): Splash, Login and Register screens with ViewModels.
- **Navigation** (`ab06569`): Navigation Compose with separate student and admin graphs.
- **README** (`f18945e`): setup guide and week 1 feature status.

### 📅 Minggu 2 / Week 2 (14 Dec 2026 – 20 Dec 2026)

- **Aligning the code with the SRS** – `feature/srs-json-and-packages` (`3f2b28e`, `eb075d5`, `dcf377e`): JSON read and written with kotlinx.serialization (SRS 4.3), packages arranged as data / ui / navigation / util (SRS 6.2).
- **Seed data as SQL** – `feature/seed-sql` (`694e691`): `seed.sql` replaces `seed.js` (SRS 6.2).
- **Item reports API** – `feature/reports-api` (`90178ba`, `7a372e1`, `1b5f8e6`, `7072398`): photo upload with multer (SEC-5), validation against each category's dynamic fields (REP-1 to REP-4), search with filters and paging, CRUDS endpoints with ownership rules.
- **Android reports data and local files** – `feature/reports-data` (`2fe784a`, `36a51c4`, `28a5085`, `65ecf07`): Coil for photos, report models and API endpoints, report repository, category create / edit / delete, photos, drafts and saved items stored as local files (FILE-1, SAV-1).
- **Report screens** – `feature/report-screens` (`d2b358d`, `a7df1ab`, `4d66a9c`, `1f46040`): home feed, search with filter chips, My Reports, report detail with bookmark and delete, report form with dynamic fields, photo and drafts.
- **Saved items (local CRUDS)** – `feature/saved-items` (`8d5400d`): saved items screen backed by a local JSON file, with personal notes (SRS 3.7).
- **Admin categories** – `feature/admin-categories` (`093175f`, `6f7fba2`): field count on category cards (CAT-2), category editor with dynamic fields (CAT-1, CAT-3, CAT-4).
- **Navigation and release** – `feature/week2-navigation` (`56e6630`, `c2c7a87`): new screens connected to the navigation graphs, README updated, `develop` merged into `main`.

### 📅 Minggu 3 / Week 3 (21 Dec 2026 – 27 Dec 2026)

- **Separate API repository** – `feature/move-backend-to-api-repo` (`6307403`, `3fbd2fd`, `0cd6710`): as the lecturer asked, the backend moved with its commit history to [0145_API_UMYFind](https://github.com/mansoor-techno/0145_API_UMYFind); this repository now holds the Android app. The claims, users, dashboard and status endpoints of this week are in that repository.
- **Claim requests (SRS 3.4)** – `feature/claims-screens` (`a495d34`, `2009fef`, `72cef5f`, `1fa37f5`, `c2eddc7`, `954c1d6`): API models and repositories, shared paged list, "This is mine" claim form with optional proof photo (CLM-1 to CLM-3, CLM-5), claim detail with cancel, pickup instructions and admin approve / reject with note (CLM-4, CLM-6, CLM-8, CLM-11), My Claims and admin Claims lists with search and status filter (CLM-7).
- **Users, profile and dashboard (SRS 3.6, 3.9)** – `feature/users-dashboard-screens` (`ba998a9`, `145df6a`, `91560c7`, `a2810e7`, `f53ad9a`, `73317a7`, `eda5fa0`, `4facaea`): edit profile and change password (USR-6), admin student list, add, edit, deactivate and delete (USR-1 to USR-5), admin dashboard with six counters, pending claims shortcut and newest reports (DSH-1, DSH-2), report status changes with allowed transitions and last-updated time (DSH-4, DSH-5), two fixes found while testing on the emulator.
- **Final check against the SRS** – `feature/srs-alignment` (`84bebc1`, `4b397bf`, `48ae044`, `fe67375`, `db376a5`): plain HTTP only in the debug build and portrait screens (SRS 4.4, 2.4), draft offered when another tab is opened (FILE-2), admins can add reports (REP-1), Closed filter only for admins (DSH-4), a false logout after a theme change fixed.
- **SRS v1.1**: database changed from MySQL to PostgreSQL on Neon, two repositories, issues list closed. The backend change is in the API repository.

## Project structure

The backend lives in its own repository: [0145_API_UMYFind](https://github.com/mansoor-techno/0145_API_UMYFind).

```
android/                 Android Studio project (Kotlin + Jetpack Compose)
  app/src/main/java/id/ac/umy/umyfind/
    data/                Models, Retrofit API, local files, repositories, app container
    navigation/          Routes and the NavHost
    ui/                  Screens and ViewModels, one package per feature, ViewModel factory
    util/                Form validators
docs/                    SRS document and screenshots
```

## How to run

### 1. Database (PostgreSQL on Neon)

Create a project on [Neon](https://neon.tech) and copy its connection string. The tables and data are created in step 2.

### 2. Backend

Clone and start the API from [0145_API_UMYFind](https://github.com/mansoor-techno/0145_API_UMYFind) (steps in its README):

```bash
git clone https://github.com/mansoor-techno/0145_API_UMYFind.git
cd 0145_API_UMYFind
npm install
cp .env.example .env      # on Windows: copy .env.example .env
# open .env and set DATABASE_URL (from Neon) and a long JWT_SECRET
npm run db:init           # tables
npm run db:seed           # admin account and categories
npm run db:demo           # optional: demo students, reports and claims
npm start                 # API on http://localhost:3000
```

Check it works: open http://localhost:3000/api/health in a browser.

### 3. Android app

1. Open the `android` folder in Android Studio and wait for Gradle sync.
2. Start an emulator and press Run.
3. The app calls the API at `http://10.0.2.2:3000/api/`, which is your computer as seen from the emulator.
   On a real phone, change `BASE_URL` in `android/app/build.gradle.kts` to your laptop's Wi-Fi IP and add that IP to `app/src/debug/res/xml/network_security_config.xml`.
   Plain HTTP is allowed only in the debug build (SRS 4.4).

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
| Student | aisyah@umyfind.test | Student12345 |
| Student | dewi@umyfind.test | Student12345 |

The students exist after `npm run db:demo`. You can also register a new account in the app.

## REST API used by the app

Served by the [API repository](https://github.com/mansoor-techno/0145_API_UMYFind). All responses use `{ "success": true, "message": "...", "data": ... }`. Errors use `success: false` and may include field `errors`.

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
| PATCH | `/api/reports/:id/status` (`status`) | Admin | Done |
| POST | `/api/reports/:id/claims` (multipart, optional `photo`) | Student | Done |
| GET | `/api/claims/mine?q=&status=&page=` | Student | Done |
| GET | `/api/claims?q=&status=&page=` | Admin | Done |
| GET | `/api/claims/:id` | Claimant, admin | Done |
| PUT / DELETE | `/api/claims/:id` | Claimant while PENDING | Done |
| PATCH | `/api/claims/:id/review` (`decision`, `note`) | Admin | Done |
| GET / POST | `/api/users?q=&active=&page=` | Admin | Done |
| GET / PUT / DELETE | `/api/users/:id` | Admin | Done |
| PUT | `/api/users/me`, `/api/users/me/password` | Logged in | Done |
| GET | `/api/admin/stats` | Admin | Done |
| GET | `/uploads/:filename` | Public | Done |

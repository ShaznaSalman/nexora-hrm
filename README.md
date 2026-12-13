# Nexora HRM: Human Resource Management

[![CI](https://github.com/ShaznaSalman/nexora-hrm/actions/workflows/ci.yml/badge.svg)](https://github.com/ShaznaSalman/nexora-hrm/actions/workflows/ci.yml)

A traditional three-tier HRM system.

![sign in](docs/screenshots/01-sign-in.png)
![dashboard](docs/screenshots/02-dashboard.png)
![leave requests](docs/screenshots/03-leave-requests.png)
![payroll](docs/screenshots/04-payroll.png)
![employees](docs/screenshots/05-employees.png)
![audit log](docs/screenshots/06-audit-log.png)

- **Backend:** Java 17, Spring Boot 3.2 (controller → service → repository → data store), Spring Security, Bean Validation, Spring Mail, Lombok, OpenPDF
- **Database:** Firebase Cloud Firestore via the Firebase Admin SDK (falls back to an in-memory store when no credentials are set)
- **Frontend:** React 18 + Vite, React Router, Axios; Vitest for tests
- **Deployment:** Docker images (Spring Boot jar, nginx for the web app) and docker-compose; Cloud Run guide in DEPLOY.md

## Modules

| Group | Module | REST endpoint |
|---|---|---|
| People | Departments | `/api/departments` |
| People | Employees | `/api/employees` |
| Time | Attendance | `/api/attendance` |
| Time | Leave Requests | `/api/leave-requests` |
| Compensation | Payroll | `/api/payroll` |
| Talent | Recruitment | `/api/job-postings` |
| Talent | Performance | `/api/performance-reviews` |
| Administration | Users (admin only) | `/api/users` |
| — | Dashboard | `/api/dashboard` |

Every module endpoint supports:

- `GET ?q=&page=&size=&sort=&dir=`: search, sort and page
- `GET /export.csv?q=`: CSV download
- `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}`

Records link to each other by id (for example a sales order's `customerId`). The service checks that the linked record exists and stores its display name next to the id (`customerName`) for fast tables and search.

## Business rules

- Managers **approve or reject** leave. Overlapping approved leave for the same person is refused, and the end date must not be before the start. Leave is counted in **working days** (Monday to Friday).
- **Annual leave balance:** approved annual leave in a calendar year can't exceed the employee's entitlement (default 14 days, editable per employee).
- While approved leave covers today the employee shows as **On leave**. They go back to Active afterwards (checked on approval, at start-up and nightly).
- **Run payroll** creates draft payroll lines for a month for everyone who isn't terminated: basic = salary, deductions = 8% EPF, net pay calculated. It is safe to run twice.
- **Payslips** download as PDF.

## Dashboard

Summary cards for every module, plus charts: headcount by department, payroll cost by month, leave by type, open positions by status. The numbers are calculated by the API (`GET /api/dashboard`).

## Public demo

Set `DEMO_LOGIN=true` on the API to add a **Try the demo** button to the sign-in page. It signs visitors in as a shared `demo` manager (can use every workflow, cannot delete records or manage users). Leave it off for anything private.

## Reliability, audit and alerts

- **Transactions:** a change, the business rules it triggers (for example stock movements) and its audit entry are saved together, or not at all. With Firestore this uses Firestore transactions, so Firestore retries if someone else changed the same records at the same moment. Workflow actions such as a payroll run are a single transaction too.
- **Audit log:** every create, update, delete, upload and workflow action records who did it, when, and which fields changed (old -> new). Managers and admins see it under Administration -> Audit log.
- **Email alerts:** leave approved or rejected (to the employee, copied to the team). Alerts are queued in the `notifications` collection together with the change, then emailed within 30 seconds. Configure SMTP with `SPRING_MAIL_HOST`, `SPRING_MAIL_PORT`, `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD` and set `ALERT_EMAILS` (comma-separated). Without SMTP, alerts are written to the log and shown under Administration -> Email alerts.
- **Attachments:** open any saved record to attach files (PDF, images, Office documents, CSV, text; 10 MB max). Files go to Firebase Storage when `FIREBASE_STORAGE_BUCKET` is set, otherwise to `FILES_DIR` on disk. Only admins can remove them.
- **Paging:** without a search term, list pages are read with a Firestore query (`orderBy` + `offset` + `limit`, plus a `count()`), so only one page is transferred. Searching still filters in the API, because Firestore has no substring search. Sorting by a new field may need a Firestore index; the error message links to the console page that creates it.

## Sign-in and roles

Every API call except `POST /api/auth/login` needs `Authorization: Bearer <token>`. Tokens are HMAC-signed and last 12 hours. Users are stored in the `users` collection with BCrypt-hashed passwords.

| Role | Can |
|---|---|
| STAFF | view, add and edit records; download CSV/PDF |
| MANAGER | everything staff can, plus workflow actions (approvals, conversions, invoicing, payroll runs) and the audit log |
| ADMIN | everything, plus deleting records and attachments, managing users, and viewing email alerts |

- **Development** (`mvnw spring-boot:run`, which uses the `dev` profile) creates demo accounts **admin / admin123**, **manager / manager123** and **staff / staff123**, plus demo data.
- **Production** (the jar or Docker image without the dev profile) refuses to start without `AUTH_SECRET` (32+ characters). It creates no demo data and only one `admin` account. That account's password comes from `ADMIN_INITIAL_PASSWORD`, or is generated and printed once in the log, and it must be changed at first sign-in.
- New users, and users whose password an admin resets, must choose their own password at next sign-in. Passwords need 8+ characters. Five wrong passwords in a row lock the username for 5 minutes. Everyone can change their password from the sidebar.

## Run it

**Backend** (needs JDK 17+; the Maven wrapper downloads Maven for you):

```bash
cd backend
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

The API starts on http://localhost:8083 and seeds demo data.

**Frontend** (Node 18+):

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5175 and sign in.

**Tests**

- Backend: `./mvnw test`. Covers sign-in, roles, password rules and lockout, transactions, the audit log, attachments, paging/sorting, link validation, CSV export, and this app's business rules, alerts and PDFs.
- Frontend: `npm test` (Vitest + React Testing Library). Covers formatting, error messages, sign-in and password screens, the table (rows, role-based buttons, sorting, search) and the form (link dropdowns, attachments).

**Docker:** `docker compose up --build` runs the production build. See [DEPLOY.md](DEPLOY.md) for Docker and Google Cloud Run.

## Connect Firebase

1. Create a project at https://console.firebase.google.com and enable **Cloud Firestore**.
2. Project settings → Service accounts → **Generate new private key**. Save the JSON outside the repo.
3. Start the backend with the path to it:

```powershell
$env:FIREBASE_CREDENTIALS = "C:\keys\hrm-service-account.json"
./mvnw spring-boot:run
```

Each module is its own Firestore collection (`departments`, `employees`, `attendance`, `leaveRequests`, `payroll`, `jobPostings`, `performanceReviews`, plus `users`).

**Limits to know about:**
- Searching reads the whole collection, because Firestore has no substring search. For very large collections, add a search service such as Algolia or Typesense.
- Firestore `offset` paging still counts skipped documents as reads, so very deep pages cost more.
- Rules that read a whole collection inside a transaction (for example the leave-overlap check) suit departmental data sizes.
- Uploaded files are stored before their database record. If saving the record fails, the file is left behind (harmless, but not cleaned up).

## Project layout

```
backend/src/main/java/com/nexora/hrm/
  config/       Firebase, CORS, demo-data seeder
  security/     token sign-in, roles, users, password rules
  audit/        audit log
  notify/       email alert outbox
  files/        attachments (Firebase Storage or local disk)
  controller/   REST controllers, workflow actions, PDFs, dashboard
  service/      CRUD services, link checks, computed fields, BeforeSaveEvent
  rules/        cross-module business rules (event listeners)
  repository/   one repository per Firestore collection
  model/        entities with validation
  report/       PDF builder
  data/         DataStore port: Firestore and in-memory adapters
  exception/    error handling
backend/src/test/java/...   integration tests
frontend/src/
  config.js     module and field definitions
  auth.jsx      sign-in state
  components/   Login, ChangePassword, Dashboard, EntityPage (table), EntityForm (modal), Attachments
  __tests__/    Vitest tests
```

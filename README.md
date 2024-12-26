# Nexora HRM: Human Resource Management

A traditional three-tier HRM system.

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

- Managers **approve or reject** leave. Overlapping approved leave for the same person is refused, and the end date must not be before the start.
- While approved leave covers today the employee shows as **On leave**. They go back to Active afterwards (checked on approval, at start-up and nightly).
- **Run payroll** creates draft payroll lines for a month for everyone who isn't terminated: basic = salary, deductions = 8% EPF, net pay calculated. It is safe to run twice.
- **Payslips** download as PDF.

## Reliability, audit and alerts


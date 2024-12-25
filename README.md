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


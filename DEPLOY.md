# Deploying Nexora HRM

## Option A: any server with Docker

```bash
cp .env.example .env          # then fill in AUTH_SECRET and the rest
mkdir secrets                 # put the Firebase service-account key here as firebase.json
docker compose up --build -d
```

Open http://your-server:5175. Put it behind HTTPS (for example Caddy or an nginx reverse proxy with Let's Encrypt) before real use.

## Option B: Google Cloud Run (fits Firebase, has a free tier)

Firestore and Firebase Storage live in Google Cloud, so Cloud Run can use the project's service account directly. You don't need a key file.

1. Install the gcloud CLI, then `gcloud auth login` and `gcloud config set project YOUR_FIREBASE_PROJECT_ID`.
2. Store the signing secret:
   ```bash
   printf '%s' "$(openssl rand -base64 48)" | gcloud secrets create hrm-auth-secret --data-file=-
   ```
3. Deploy the API (from `backend/`):
   ```bash
   gcloud run deploy hrm-api --source . --region asia-south1 --allow-unauthenticated \\
     --set-env-vars FIREBASE_USE_DEFAULT_CREDENTIALS=true,FIREBASE_PROJECT_ID=YOUR_FIREBASE_PROJECT_ID,FIREBASE_STORAGE_BUCKET=YOUR_BUCKET,ALERT_EMAILS=you@example.com \\
     --set-secrets AUTH_SECRET=hrm-auth-secret:latest
   ```
   Give the Cloud Run service account the **Cloud Datastore User** and **Storage Object Admin** roles.
   Read the one-time admin password from the logs: `gcloud run services logs read hrm-api`.
4. Deploy the web app (from `frontend/`), pointing it at the API URL from step 3:
   ```bash
   gcloud run deploy hrm-web --source . --region asia-south1 --allow-unauthenticated \\
     --set-env-vars API_UPSTREAM=https://hrm-api-xxxxx.a.run.app,PORT=8080
   ```
5. Open the hrm-web URL and sign in as `admin`.

Email: add SPRING_MAIL_HOST/PORT/USERNAME/PASSWORD (for example a Gmail app password or a SendGrid SMTP key) as env vars or secrets.

**Notes**
- Cloud Run scales to zero, so the first request after a quiet spell takes a few seconds. The nightly jobs (overdue invoices, leave status) also run at start-up, so nothing is missed.
- The scheduled jobs and the email outbox run inside the API. Keep the API at one instance (`--max-instances 1`) unless you move them to Cloud Scheduler.

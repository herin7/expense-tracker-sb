# Expense Tracker — setup guide

For a **single end-to-end run guide** (local + cloud DB + all API keys + LLM system prompt), see **[run.md](run.md)**. For **local MySQL** with ready-to-paste commands, see **[local-mysql-setup.md](local-mysql-setup.md)**. For **Neon / PostgreSQL**, see **[neon-postgres-setup.md](neon-postgres-setup.md)**.

This project is a **Spring MVC + JSP** web app with **JDBC** persistence (H2 in-memory by default, MySQL optional). It demonstrates **MVC separation** (controllers → services → repositories), **report generation**, **insight APIs**, **budget rules**, **stored alerts**, and **Brevo** email with **trigger-based** sending.

## Prerequisites

- **JDK 17** (Temurin/Corretto/Oracle)
- **Maven 3.9+** (or use the included Maven Wrapper: `mvnw` / `mvnw.cmd`)
- A modern browser

Optional (email):

- A **Brevo** account + **API key**
- Verified sender + recipient addresses in Brevo

## Quick start (H2 — default)

From the project root:

```bash
./mvnw clean test
./mvnw spring-boot:run
```

Windows PowerShell:

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

Open (single Java web UI — Jira-style JSP shell):

- Dashboard: `http://localhost:8080/dashboard`
- Expenses: `http://localhost:8080/expenses`
- Add expense: `http://localhost:8080/expenses/new`
- Purchase advisor: `http://localhost:8080/advisor`
- Alerts: `http://localhost:8080/alerts`
- Monthly report: `http://localhost:8080/reports/monthly`
- Settings (API keys + email toggle): `http://localhost:8080/settings`

Under **Settings → API keys**, you can save **Brevo**, **Firecrawl**, and **OpenAI** keys into the database (they override environment variables when non-empty). Email delivery still needs sender/recipient from environment variables below unless you add those later.

### Useful JSON endpoints (same server; optional integrations)

- `GET /api/v1/dashboard?userId=1`
- `GET /api/v1/expenses?userId=1`
- `POST /api/v1/expenses` (JSON body)
- `DELETE /api/v1/expenses/{id}`
- `GET /api/v1/reports/monthly?year=2026&month=4&userId=1`
- `GET /agent/summary?userId=1`
- `GET /agent/insights`
- `GET /agent/advice`
- `POST /agent/evaluate-purchase`
- `POST /agent/chat`
- `POST /agent/run-daily-analysis`
- `GET /api/alerts?limit=50`
- `POST /api/alerts/{id}/ack`

## Environment variables (email + fallbacks)

Email notifications are **off by default** in `data.sql`. Enable them in **Settings** after keys and addresses are available.

| Variable | Purpose |
|---|---|
| `BREVO_API_KEY` | Brevo REST API key (optional if saved in **Settings**) |
| `FIRECRAWL_API_KEY` | Firecrawl search (optional if saved in **Settings**) |
| `OPENAI_API_KEY` | Optional chat elaboration (optional if saved in **Settings**) |
| `NOTIFICATION_SENDER_EMAIL` | From address (must be allowed in Brevo) |
| `NOTIFICATION_RECIPIENT_EMAIL` | To address |
| `NOTIFICATION_SENDER_NAME` | Optional display name |

Example (PowerShell):

```powershell
$env:BREVO_API_KEY="xkeysib-..."
$env:NOTIFICATION_SENDER_EMAIL="you@yourdomain.com"
$env:NOTIFICATION_RECIPIENT_EMAIL="you@yourdomain.com"
$env:FIRECRAWL_API_KEY="fc-..."
$env:OPENAI_API_KEY="sk-or-v1-..."
.\mvnw.cmd spring-boot:run
```

Notes:

- Sending is **rate-limited client-side** (minimum spacing between API calls) and retries once on HTTP **429**.
- Critical alerts trigger email **after expense changes**, not from a frequent scheduler.

## MySQL (optional JDBC profile)

The repo includes the MySQL driver. To use MySQL instead of H2:

1. Create a database, for example `expense_tracker`.
2. Run the SQL in `src/main/resources/schema.sql` (and seed `data.sql` if you want default budget rules).
3. Start the app with a MySQL datasource URL + credentials (IDE run configuration or env vars), for example:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/expense_tracker?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=secret
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.sql.init.mode=never
```

(When `spring.sql.init.mode=never`, manage schema with your own migration tool or manual SQL.)

## Docker

If you use the provided `Dockerfile`, pass the same environment variables at runtime (Render/Heroku-style).

## Assignment mapping (CO5 / MVC)

- **View**: JSP pages under `src/main/webapp/WEB-INF/jsp/`
- **Controller**: `com.finance.expense_tracker.controller` (MVC) + REST controllers for `/agent/*` and `/api/*`
- **Model / processing**: `com.finance.expense_tracker.service`
- **Persistence**: `com.finance.expense_tracker.repository` using **Spring JDBC** (`JdbcTemplate`)
- **Reports**: `GET /reports/monthly` (JSP report view backed by aggregated JDBC reads)

## Live demo

Deploy to any Java-capable host (for example **Render**) by running the Spring Boot jar and setting `PORT` plus the email variables above. The repository README may contain an existing demo link maintained by the author.

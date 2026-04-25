# Project Context — Expense Tracker (Spring Boot)

> **Purpose:** One-stop orientation for teammates joining this project.  
> **Important:** Some older docs (`run.md`, `feature.md`, `neon-postgres-setup.md`) reference features (Brevo email, Firecrawl, LLM chat, REST `/advisor` / `/agent/*` endpoints) that **no longer exist in this source tree**. They were removed for a slimmer, teaching-oriented build. Trust this file and the actual `src/` over those docs.

---

## What the App Does

A personal **expense tracker** web application called **FlowSpend**. Users can:

- Log, view, and delete expenses by category
- See a **dashboard** with monthly totals, per-category summaries, and dynamic KPI banners
- View **monthly reports** (filterable by year/month)
- Manage **budget rules** that automatically generate **alerts** (e.g. category overspend, month-over-month spike)
- Acknowledge alerts from an alerts page
- View a static settings/about page

The app runs as a traditional **server-side rendered MVC** app (no React/Vue frontend — it uses **JSP** templates with a Jira-inspired sidebar shell).

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 17 |
| Framework | Spring Boot 3.2.5 |
| Web | Spring MVC (`spring-boot-starter-web`) |
| Security | Spring Security (`spring-boot-starter-security`) |
| Persistence | Spring JDBC — `JdbcTemplate` (no JPA/Hibernate) |
| Templating | JSP + JSTL (Tomcat Embed Jasper) |
| Default DB | H2 in-memory (MySQL-compat mode) |
| Alt DBs | MySQL, PostgreSQL (drivers bundled) |
| Build | Maven (`mvnw` wrapper included) |
| Container | Docker (Temurin 17 base, fat-JAR) |
| Scheduling | Spring `@EnableScheduling` (nightly alert cron) |

> There is **no JPA**. All DB access goes through `JdbcTemplate` in the `repository/` layer.

---

## Project Structure

```
src/main/java/com/finance/expense_tracker/
├── ExpenseTrackerSbApplication.java        ← Entry point (@EnableScheduling)
├── bootstrap/
│   └── DemoAccountsBootstrap.java          ← Seeds demo account if DB is empty
├── config/
│   ├── ApplicationBeansConfig.java
│   ├── CryptoConfig.java                   ← BCryptPasswordEncoder bean
│   ├── GlobalModelAdvice.java              ← Injects signedIn/username into every view
│   └── WebMvcConfig.java                   ← JSP view resolver
├── controller/
│   ├── LandingController.java              ← GET / → redirect /dashboard
│   ├── AuthMvcController.java              ← GET/POST /login, /register
│   ├── DashboardController.java            ← GET /dashboard
│   ├── ExpenseMvcController.java           ← CRUD /expenses
│   ├── OnboardingController.java           ← GET/POST /onboarding
│   ├── ReportsController.java              ← GET /reports/monthly
│   ├── AlertsPageController.java           ← GET /alerts, POST /alerts/ack
│   └── SettingsController.java             ← GET /settings
├── model/
│   ├── AppUser.java
│   ├── UserProfile.java
│   ├── Expense.java
│   ├── CategoryBudget.java
│   ├── BudgetRule.java
│   └── AlertRecord.java
├── repository/                             ← JdbcTemplate-based DAOs
│   ├── AppUserRepository.java
│   ├── UserProfileRepository.java
│   ├── ExpenseRepository.java
│   ├── CategoryBudgetRepository.java
│   ├── BudgetRuleRepository.java
│   └── AlertRepository.java
├── scheduling/
│   └── AlertMaintenanceScheduler.java      ← Cron: 03:15 daily reconcile
├── security/
│   ├── SecurityConfig.java                 ← All routes open, CSRF off
│   ├── TestSecurityConfig.java             ← Same for @ActiveProfiles("test")
│   ├── AppUserDetailsService.java
│   ├── AppUserPrincipal.java
│   ├── AuthSuccessHandler.java
│   └── CurrentUserService.java             ← Always returns user id=1 (admin@local)
├── service/
│   ├── ExpenseService.java
│   ├── UserRegistrationService.java
│   ├── AlertOrchestrationService.java
│   └── DashboardKpiService.java
└── web/
    └── OnboardingInterceptor.java

src/main/resources/
├── application.properties                  ← Default (H2, port 9090)
├── application-postgres.properties         ← Postgres profile (port 8080)
├── schema.sql                              ← H2/MySQL DDL
├── schema-postgresql.sql                   ← PostgreSQL DDL
├── data.sql                                ← Seed data for H2 default run
└── static/css/gen-z.css                    ← App stylesheet

src/main/webapp/WEB-INF/jsp/
├── landing.jsp, login.jsp, register.jsp, onboarding.jsp
├── dashboard.jsp, expenses-list.jsp, add-expense.jsp
├── alerts.jsp, report-monthly.jsp, settings.jsp
└── fragments/
    ├── auth-base.jspf                      ← Base layout for auth pages
    ├── jira-sidebar.jspf, jira-topbar.jspf ← App shell (Jira-style)
    ├── jira-head.jspf, jira-chat.jspf      ← Head includes, chat stub (placeholder only)
    └── csrf-hidden.jspf                    ← CSRF token field (unused; CSRF disabled)
```

---

## Data Model

All persistence is relational via JDBC. Key tables:

| Table | Description |
|-------|-------------|
| `app_user` | User accounts: `email` (unique), `password_hash`, `display_name`, `onboarding_completed` |
| `user_profile` | PK mirrors `app_user.id`: `salary`, `city`, `family_size` |
| `expense` | `user_id`, `title`, `amount`, `category`, `date` |
| `category_budget` | Per-user per-category `monthly_limit` |
| `budget_rule` | Named rules: `rule_type` (`MONTHLY_TOTAL`, `CATEGORY_MONTHLY`, etc.), optional `category`, `limit_amount`, `active` |
| `alert_record` | Generated alerts: `alert_type`, `severity`, `message`, `payload`, `acknowledged`, `email_sent` |
| `financial_goal` | `name`, `target_amount`, `monthly_contribution`, `active` |
| `agent_memory` | Reserved for future AI agent memory (not used in current code) |
| `firecrawl_cache` | Reserved for future web-scrape cache (not used in current code) |
| `app_settings` | Key/value table (e.g. `email_notifications_enabled`) |
| `chat_message` | Reserved for persistent chat transcript (no live endpoint in current code) |

### Model POJOs (Java)

| Class | Key Fields |
|-------|-----------|
| `AppUser` | `id`, `email`, `passwordHash`, `displayName`, `onboardingCompleted`, `createdAt` |
| `UserProfile` | `id`, `salary`, `city`, `familySize` |
| `Expense` | `id`, `userId`, `title`, `amount`, `category`, `date` (`LocalDate`) |
| `CategoryBudget` | `id`, `userId`, `category`, `monthlyLimit` |
| `BudgetRule` | `id`, `name`, `ruleType`, `category`, `limitAmount`, `active` |
| `AlertRecord` | `id`, `userId`, `alertType`, `severity`, `message`, `payload`, `createdAt`, `emailSent`, `acknowledged` |

---

## Routes / Pages

| Method | URL | What it does |
|--------|-----|-------------|
| GET | `/` | Redirect → `/dashboard` |
| GET | `/dashboard` | Main page: expense summary, KPIs, alert banner |
| GET | `/expenses` | Paginated expense list |
| GET | `/expenses/new` | Add expense form |
| POST | `/expenses` | Save new expense |
| POST | `/expenses/delete/{id}` | Delete expense |
| GET | `/reports/monthly` | Monthly report (`?year=&month=` optional) |
| GET | `/alerts` | Alert list |
| POST | `/alerts/ack` | Acknowledge an alert |
| GET | `/settings` | Static about/build info page |
| GET | `/onboarding` | Onboarding form (profile setup) |
| POST | `/onboarding/complete` | Save onboarding data |
| GET | `/login` | Login page |
| GET | `/register` | Register form |
| POST | `/perform-register` | Create new user account |

---

## Security & Auth

**Current state: all routes are open. No login is required to use the app.**

- `SecurityConfig` sets all requests to `permitAll()` and disables CSRF.
- `CurrentUserService` hard-codes the effective user as **id=1 / `admin@local`** for all business logic.
- `GlobalModelAdvice` injects `signedIn=true`, `currentUserName=Me`, `currentUserEmail=admin@local` into every JSP model.

There **is** registration code (`/register`, `UserRegistrationService`, BCrypt) and `AppUserDetailsService` for a full auth flow, but **form login is not wired** in `SecurityConfig` — so they exist as scaffolding for future enablement.

**Bottom line for local dev:** Just run the app and go to `/dashboard`. No credentials needed.

---

## Services

### `ExpenseService`
CRUD operations scoped to the current user. After any write or delete, it triggers alert re-evaluation via `AlertOrchestrationService`.

### `AlertOrchestrationService`
Evaluates `budget_rule` rows against current user's expenses:
- `MONTHLY_TOTAL` — total monthly spend vs limit
- `CATEGORY_MONTHLY` — per-category monthly spend vs limit
- Pattern rules: month-over-month spending spike, weekend vs weekday ratio, category concentration spike

De-duplicates similar recent alerts before inserting new ones. Also builds the dashboard banner message.

### `DashboardKpiService`
Computes the KPI card values shown on the dashboard:
- Current month spend
- Budget cap (derived from category budgets or 50% of salary, floor 10 000)
- Projected end-of-month spend
- Risk level string
- "Copilot" commentary strings (no external LLM — all local logic)

### `UserRegistrationService`
Inserts a new `app_user` row (BCrypt-hashed password) and a default `user_profile` row.

### `AlertMaintenanceScheduler`
Cron expression `0 15 3 * * *` — runs at **03:15 every day**. Calls `reconcileWithoutEmail()` for each user who has expenses.

---

## How to Run

### Prerequisites
- **JDK 17** (must be on `PATH` or `JAVA_HOME` set)
- No separate DB install needed for default H2 mode

### Default (H2 in-memory, Windows)

```powershell
.\mvnw.cmd clean spring-boot:run
```

App starts at **`http://localhost:9090`**. Schema and seed data are auto-applied from `schema.sql` + `data.sql`.

> H2 is in-memory — data resets on every restart.

### Postgres Profile (Neon / local Postgres)

```powershell
$env:SPRING_DATASOURCE_URL      = "jdbc:postgresql://<host>/<db>"
$env:SPRING_DATASOURCE_USERNAME = "<user>"
$env:SPRING_DATASOURCE_PASSWORD = "<password>"
$env:SQL_INIT_MODE              = "always"   # first boot only; set to "never" after
.\mvnw.cmd spring-boot:run --spring.profiles.active=postgres
```

App starts at **`http://localhost:8080`** (default for postgres profile).

### Docker

```bash
docker build -t expense-tracker .
docker run -p 9090:9090 expense-tracker
```

### Package as JAR

```powershell
.\mvnw.cmd clean package -DskipTests
java -jar target\expense-tracker-sb-0.0.1-SNAPSHOT.jar
```

---

## Database Options Summary

| Mode | Driver | Profile flag | Schema file | Seed data |
|------|--------|-------------|------------|-----------|
| H2 (default) | H2 (bundled) | none | `schema.sql` | `data.sql` auto-applied |
| MySQL | `mysql-connector-j` | none (change URL) | `schema.sql` (replace `CLOB` → `LONGTEXT`) | Load manually |
| PostgreSQL | `postgresql` (bundled) | `postgres` | `schema-postgresql.sql` | Optional `data.sql` in Neon |

For MySQL: set `spring.sql.init.mode=never` after loading schema manually to avoid re-applying DDL on each boot.

---

## Seed / Bootstrap Data

**`data.sql`** (runs automatically in H2 mode) seeds:
- User id=1: `admin@local` with profile (salary, city, family_size)
- Sample `category_budget` rows (Food, Transport, etc.)
- Sample `budget_rule` rows
- `financial_goal` example
- `app_settings` keys (`email_notifications_enabled`, `last_brevo_request_at`)

**`DemoAccountsBootstrap`**: If DB has zero users at startup, seeds `demo@local.dev` / `demo123`. With `data.sql` present, user 1 already exists so this bootstrap usually skips.

---

## What is NOT in this Build (Documentation Drift)

The following appear in older docs but **do not exist** in the current `src/main/java` tree:

| Feature | Referenced in | Status |
|---------|--------------|--------|
| Brevo email sending | `run.md`, `feature.md` | Removed |
| Firecrawl web scraping | `run.md`, `feature.md` | Removed |
| LLM / AI chat (`/advisor`, `/agent/*`) | `run.md`, `feature.md` | Removed |
| REST API endpoints | `run.md` | Removed |
| Floating chat widget | `jira-chat.jspf` | Placeholder comment only |

These were removed for a slimmer, classroom-friendly build. The `agent_memory`, `firecrawl_cache`, and `chat_message` tables still exist in the schema for a possible future re-integration.

---

## Tests

```
src/test/java/.../ExpenseTrackerSbApplicationTests.java
```

Uses `@ActiveProfiles("test")` which loads `TestSecurityConfig` (same open-security config). Run with:

```powershell
.\mvnw.cmd test
```

---

## Key Decisions / Gotchas for New Teammates

1. **JDBC not JPA** — No `@Entity`, no repositories extending `JpaRepository`. Everything is hand-mapped `JdbcTemplate` queries.
2. **User is always id=1** — `CurrentUserService` is hard-coded. Multi-user support would require wiring Spring Security's `Authentication` context properly.
3. **CSRF is disabled** — Safe for a local/single-user app; must be re-enabled before any production deployment.
4. **JSP on Tomcat Embed** — Tomcat must be the embedded server (Jetty/Undertow don't support JSPs). Do not change the server starter.
5. **H2 resets on restart** — All data is lost when you stop the app in default mode. Use Postgres/MySQL for persistent dev.
6. **`SQL_INIT_MODE` flip for Postgres** — Must change from `always` → `never` after the first boot, or the DDL re-runs and may error on existing tables.
7. **Port differs by profile** — H2 default = **9090**, Postgres profile default = **8080** (both overridable via `PORT` env var).

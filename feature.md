# Feature list

This document describes what the **Expense Tracker** application already supports today.

## Agentic personal finance engine (JDBC, rule-first)

- **Schema** — `user_profile`, `expense` (with `user_id`), `category_budget`, `financial_goal`, `agent_memory`, `firecrawl_cache` (see `schema.sql` / `data.sql`).
- **`AgentService`** — `runDailyAnalysis(userId)` returns metrics (daily average, category totals, projected month-end spend, risk) plus **decisions** (`REDUCE_SPENDING` | `ALLOW_PURCHASE` | `DENY_PURCHASE`) with `reason`, `impact`, `confidence`. Persists to `agent_memory`.
- **Purchase advisor** — `POST /agent/evaluate-purchase` returns `ALLOW` | `DENY` | `DELAY`, `reason`, `savingsImpact`, optional `betterOptions` from **one** Firecrawl `/search` call (cached in DB, never in a loop).
- **Firecrawl** — API key from **Settings** (`app_settings`) or `FIRECRAWL_API_KEY` / `firecrawl.api.key`; optional `FIRECRAWL_BASE_URL` (default `https://api.firecrawl.dev/v1`).
- **Chat** — `POST /agent/chat` calls **OpenAI or Anthropic only** (full `chatSnapshot` + DB transcript); returns **503/502/400** if no key or the provider fails (no local FAQ fallback).
- **Dashboard API** — `GET /api/v1/dashboard?userId=…` — spend, cap, forecast, risk, copilot strings.
- **REST expenses** — `GET/POST /api/v1/expenses`, `DELETE /api/v1/expenses/{id}` (optional tools; primary UI is JSP).

## Jira-style web UI (JSP, single app)

- **Layout** — Fixed blue sidebar, sticky top bar, flat panels (no separate Node frontend).
- **Pages** — Dashboard (KPIs from `AgentService`, copilot, Apply fix → daily analysis, See why → `/agent/summary`), **Expenses** table (`/expenses`), **Purchase advisor** (`/advisor` server form), **Alerts**, **Reports**, **Settings** (save **Brevo / Firecrawl / OpenAI / Anthropic** API keys into `app_settings` + email toggle).
- **Chat** — Floating panel on every page calls `POST /agent/chat` (same origin).

## Expense management

- **Add expense** — Form at `/expenses/new`; persisted via JDBC (`user_id` defaults to `1` for the seeded demo user).
- **List expenses** — `/expenses` and summary on `/dashboard` (scoped by `user_id`).
- **Delete expense** — POST from expense rows.

## Dashboard and navigation

- **Home redirect** — `/` redirects to `/dashboard`.
- **Dashboard** — Agent KPIs (spend, cap, forecast, risk), copilot text, banner from alerts, recent expenses, category mix, live JSON from `GET /agent/summary`.
- **Navigation** — Shared sidebar links all main modules.

## Insights, patterns, and recommendations

- **Expense pattern detection** (server-side) — Examples: month-over-month uplift, weekend vs weekday skew, category acceleration vs prior month, category spike vs last month (within budget evaluation).
- **Agent summary API** — `GET /agent/summary` — Month totals, previous month, MoM %, category totals, top category, active rule count.
- **Agent insights API** — `GET /agent/insights` — Structured insight items (overspending trend, category acceleration, weekend pattern, budget breach signals).
- **Agent advice API** — `GET /agent/advice` — Actionable recommendations (e.g. how much to trim to get under caps, rebalance when one category dominates).

## Budget rules

- **Configurable rules in the database** — Types include **monthly total** cap and **per-category monthly** cap (`budget_rule` table, seeded in `data.sql`).
- **Limit warnings** — Approaching monthly cap (e.g. 85%+) generates advisory-class handling in the alert pipeline.
- **Limit exceeded** — Monthly or category spend over configured limits generates stored alerts.

## Alerts

- **Alert generation and storage** — Alerts persisted in `alert_record` with type, severity, message, optional payload, timestamps, email-sent and acknowledged flags.
- **De-duplication** — Similar alerts suppressed within a short window to reduce noise.
- **Alerts page (UI)** — Browse recent alerts; acknowledge via form post.
- **Alerts REST API** — `GET /api/alerts?limit=…` (capped), `POST /api/alerts/{id}/ack`.
- **Banner messaging** — Dashboard banner reflects unacknowledged critical/warn/info style messaging from stored alerts.

## Email (Brevo) and settings

- **Brevo transactional email** — Sends HTML email via Brevo REST API when configured.
- **Trigger-based sending** — Email is sent after expense **save/delete** flows when notifications are enabled and a **CRITICAL** unacknowledged alert exists (not driven by a frequent scheduler).
- **Rate limiting** — Minimum spacing between Brevo calls; **429** handling with a single retry after backoff.
- **Email toggle** — Settings page persists `email_notifications_enabled` in `app_settings`.
- **Configurable addresses** — Sender name/email and recipient from environment / properties (see `setup.md`).

## Scheduling

- **Low-frequency maintenance job** — Scheduled daily reconcile of alert evaluation **without** sending email (`AlertMaintenanceScheduler`), replacing a high-frequency polling approach.

## Reporting

- **Monthly report (MVC)** — `GET /reports/monthly` with optional `year` and `month` query parameters; JSP renders totals, category aggregation, and line items for the selected calendar month.

## Architecture and persistence

- **MVC with JSP views** — Spring `@Controller` views under `/WEB-INF/jsp/`.
- **REST-style JSON endpoints** — `/agent/*` and `/api/alerts` for integrations and UI `fetch` demos.
- **JDBC via Spring** — `JdbcTemplate` repositories; schema in `schema.sql`, optional seed in `data.sql`.
- **Default database** — H2 in-memory (MySQL optional; see `setup.md`).
- **Docker** — Dockerfile present for containerized runs.

## Testing

- **Spring Boot test** — Context load test to verify the application wiring starts successfully.

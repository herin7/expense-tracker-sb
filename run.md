# Run guide (end to end)

This document is the **single source of truth** for running **Expense Tracker / Finance Agent** from zero to production, including **cloud databases**, **API keys**, and the **LLM system prompt** contract.

---

## 1. What you need installed

| Requirement | Notes |
|-------------|--------|
| **JDK 17+** | LTS recommended (Temurin, Oracle, etc.). |
| **Git** | To clone the repository. |
| **Maven** (optional) | Or use the included **`mvnw`** / **`mvnw.cmd`** wrapper (no global Maven required). |

No Node.js is required. The UI is **JSP** on the same Spring Boot server.

---

## 2. Clone and run locally (default: in-memory H2)

From the repository root:

**Windows (PowerShell)**

```powershell
cd expense-tracker-sb
.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run
```

**macOS / Linux**

```bash
cd expense-tracker-sb
./mvnw clean package
./mvnw spring-boot:run
```

Open a browser:

| URL | Purpose |
|-----|---------|
| `http://localhost:8080/` | Redirects to dashboard |
| `http://localhost:8080/dashboard` | Main dashboard |
| `http://localhost:8080/expenses` | Expense table |
| `http://localhost:8080/expenses/new` | Add expense |
| `http://localhost:8080/advisor` | Purchase advisor (form) |
| `http://localhost:8080/alerts` | Alerts |
| `http://localhost:8080/reports/monthly` | Monthly report |
| `http://localhost:8080/settings` | **API keys** (stored in DB) + email toggle |

Default local DB is **H2 in-memory** (`jdbc:h2:mem:testdb`). Data is **lost when the process stops** unless you switch to a persistent or cloud database (section 4).

---

## 3. API keys and configuration (complete list)

Keys can be set in **two ways** (this order applies in code):

1. **Settings UI** (`/settings` → saved in table `app_settings`) — non-empty values **override** environment.
2. **Environment variables** / `application.properties` — used when nothing is stored in `app_settings`.

### 3.1 Keys and variables (reference)

| Name | Env variable (example) | Property (in `application.properties`) | Used for |
|------|-------------------------|----------------------------------------|----------|
| **Brevo API key** | `BREVO_API_KEY` | `brevo.api.key` | Transactional email (REST). Also storable as `brevo_api_key` in Settings. |
| **Firecrawl API key** | `FIRECRAWL_API_KEY` | `firecrawl.api.key` | Web search for purchase alternatives. Also `firecrawl_api_key` in Settings. |
| **Firecrawl base URL** (optional) | `FIRECRAWL_BASE_URL` | `firecrawl.api.base-url` | Default `https://api.firecrawl.dev/v1` |
| **OpenAI API key** | `OPENAI_API_KEY` | `openai.api.key` | **Floating chat** (`/agent/chat`) when `llm.chat.provider` is `auto` or `openai`; optional `llmNote` elsewhere. Also `openai_api_key` in Settings. |
| **OpenAI model** (optional) | `OPENAI_MODEL` | `openai.model` | Default `gpt-4o-mini` |
| **Anthropic API key** | `ANTHROPIC_API_KEY` | `anthropic.api.key` | **Chat** when `llm.chat.provider=anthropic`, or `auto` if OpenAI key is unset. Also `anthropic_api_key` in Settings. |
| **Anthropic model** (optional) | `ANTHROPIC_MODEL` | `anthropic.model` | Default **Claude Haiku 4.5** `claude-haiku-4-5-20251001` (alias `claude-haiku-4-5` also works on the Anthropic API). |
| **LLM chat provider** | `LLM_CHAT_PROVIDER` | `llm.chat.provider` | `auto` (OpenAI if key set, else Anthropic), `openai`, or `anthropic`. Chat **fails** (503/502) if the chosen provider is unavailable. |
| **Brevo sender email** | `NOTIFICATION_SENDER_EMAIL` | `notification.sender.email` | Must be allowed/verified in Brevo. **Not** the Settings password fields. |
| **Brevo recipient email** | `NOTIFICATION_RECIPIENT_EMAIL` | `notification.recipient.email` | Where critical alerts are sent. |
| **Sender display name** (optional) | `NOTIFICATION_SENDER_NAME` | `notification.sender.name` | Default `Expense Tracker` |
| **HTTP port** | `PORT` | `server.port` | Default `8080`; platforms like Render set `PORT`. |
| **Spring Mail** (optional / legacy) | `EMAIL_USERNAME`, `EMAIL_PASSWORD` | `spring.mail.*` | Not used by the Brevo REST path; optional for experiments. |

### 3.2 What is required for each feature

| Feature | Brevo key | Sender + recipient emails | Firecrawl key | OpenAI / Anthropic |
|---------|-----------|----------------------------|---------------|------------|
| **Critical alert emails** | Yes | Yes | No | No |
| **Purchase advisor alternatives** | No | No | Yes (or alternatives stay empty) | No |
| **Floating chat** (`/agent/chat`) | No | No | No | **Yes** — at least one key; see `llm.chat.provider` |
| **Optional `llmNote` elsewhere** | No | No | No | OpenAI only (if wired) |
| **Core app (expenses, dashboard, rules, alerts in DB)** | No | No | No | No |

### 3.3 Minimal local `.env` style (PowerShell)

```powershell
$env:BREVO_API_KEY = "xkeysib-..."
$env:NOTIFICATION_SENDER_EMAIL = "verified-sender@yourdomain.com"
$env:NOTIFICATION_RECIPIENT_EMAIL = "you@yourdomain.com"
$env:FIRECRAWL_API_KEY = "fc-..."
$env:OPENAI_API_KEY = "sk-..."
$env:ANTHROPIC_API_KEY = "sk-ant-api03-..."
$env:LLM_CHAT_PROVIDER = "auto"
.\mvnw.cmd spring-boot:run
```

Alternatively, paste keys only in **Settings** (Brevo / Firecrawl / OpenAI / Anthropic) and keep sender/recipient as **environment variables** on the server (recommended for email addresses).

---

## 4. Database in the cloud (recommended for real use)

The default profile uses **H2 in memory** — fine for demos, **not** for production.

For production or shared data, use a **managed MySQL** (or compatible) instance in the cloud, for example:

- **PlanetScale** (MySQL-compatible)
- **Amazon RDS** (MySQL)
- **Azure Database for MySQL**
- **Google Cloud SQL** (MySQL)
- **Aiven**, **Railway**, **Render** MySQL add-on, etc.

### 4.1 Steps (MySQL in the cloud)

1. **Create** a MySQL database and a user with a strong password.
2. **Allow** inbound connections from your app host (IP allowlist or VPC / private link, depending on provider).
3. **Apply schema** — run the SQL in `src/main/resources/schema.sql` against that database (GUI or CLI). Optionally run `data.sql` for seed rows (demo user, budgets, etc.).
4. **Disable** Spring’s automatic re-init of schema against cloud DB if you manage DDL yourself:

   ```properties
   spring.sql.init.mode=never
   ```

5. **Point** the app at the cloud JDBC URL, for example:

   ```properties
   spring.datasource.url=jdbc:mysql://YOUR_HOST:3306/YOUR_DB?useSSL=true&allowPublicKeyRetrieval=true&serverTimezone=UTC
   spring.datasource.username=YOUR_USER
   spring.datasource.password=YOUR_PASSWORD
   spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
   ```

6. **Start** the app with these properties (environment variables on Render/Heroku/Kubernetes, or `SPRING_DATASOURCE_*` overrides).

The project already includes the **MySQL JDBC driver** in `pom.xml`. H2 remains available for local development if you keep a separate profile or local `application.properties`.

### 4.2 Optional: file-based H2 (single server, not “cloud”)

For a **persistent** single-node deployment without MySQL, you could switch to file-based H2 (not covered in code by default). For multi-instance or durability, **use MySQL (or PostgreSQL)** instead.

For **Neon / Postgres** (including JDBC env vars and `schema-postgresql.sql`), see **[neon-postgres-setup.md](neon-postgres-setup.md)** (`--spring.profiles.active=postgres`).

---

## 5. Deploying the app (e.g. cloud PaaS)

1. Build a runnable JAR:

   ```bash
   ./mvnw clean package -DskipTests
   ```

2. Run:

   ```bash
   java -jar target/expense-tracker-sb-0.0.1-SNAPSHOT.jar
   ```

3. Set **environment variables** on the platform for at least:

   - `PORT` (if the host injects it)
   - Cloud **JDBC** URL / user / password (section 4)
   - Any **API keys** and **notification emails** you do not store via Settings

4. Ensure the platform allows **outbound HTTPS** to:

   - `api.brevo.com` (email)
   - `api.firecrawl.dev` (alternatives)
   - `api.openai.com` and/or `api.anthropic.com` (floating chat; required for `/agent/chat` to succeed)

---

## 6. Verify the install

1. Open `http://localhost:8080/dashboard` — page loads, KPIs show numbers (may be zeros).
2. Add an expense at `/expenses/new`, confirm it appears under `/expenses` and on the dashboard.
3. Open `/settings` — save a test key (optional); reload and confirm “saved in DB” hints if applicable.
4. Open **Purchase advisor**, submit a test item — you should get **ALLOW / DENY / DELAY** even without Firecrawl; alternatives appear only if Firecrawl is configured.
5. Use the **floating chat** — with an OpenAI or Anthropic key you should get a plain-text reply; without keys or if the provider errors, the UI shows an HTTP error body (503/502/400).

---

## 7. System prompt (LLM contract)

**Important:** All **purchase and budget decisions** are made by **Java rules**, not by the LLM. The model is only asked for **short natural-language elaboration** on a **small JSON blob** (`compressedContext`: monthly total, budget cap, top category, risk level). It must **not** receive raw transaction rows.

### 7.1 Canonical system prompt (use as the `system` role)

Copy and adapt this if you centralize prompts in configuration later:

```text
You are the "Finance Agent" language helper for a personal finance web application.

Scope:
- You ONLY elaborate on the structured JSON the user message contains (compressed metrics: monthlyTotal, budget, topCategory, risk, etc.).
- You NEVER invent transactions, merchants, amounts, or account details.
- You NEVER override or contradict numeric conclusions from the application; treat the JSON as ground truth.
- You answer in at most 2 short sentences, plain English, optionally mentioning INR when relevant.
- You do not give legal, tax, or investment advice; stay practical and neutral.
- If the JSON is missing or empty, say you need more context from the app and do not guess.

Style:
- Direct, calm, suitable for an internal "Jira-like" control panel.
- No markdown headings unless the product UI explicitly asks for them.
```

### 7.2 What the application sends today (per intent)

The Java code passes a **short instruction string** as the OpenAI `system` message and the **compressed JSON string** as the `user` message:

| Chat intent (detected in Java) | System instruction currently passed |
|--------------------------------|----------------------------------------|
| `evaluate_purchase` | One sentence: tell user to use Purchase Advisor with item and price. No numbers from unknown purchases. |
| `savings_advice` | Max 2 short sentences on savings priority using only the JSON facts. |
| `explain_spending` | Max 2 sentences explain spending risk using only JSON keys provided. |

The **canonical system prompt** (section 7.1) is the **recommended** long-term baseline; the three rows above are **task-specific addenda** you can merge, for example:

`[Canonical prompt]\n\nTask: [row from table].`

### 7.3 User message content sent to the model

Always a **single JSON object**, e.g.:

```json
{"monthlyTotal":12000,"budget":10000,"topCategory":"food","risk":"HIGH"}
```

No line-item expenses, no PII beyond what this object already encodes.

---

## 8. Troubleshooting

| Symptom | Check |
|---------|--------|
| **503 / connection refused on DB** | JDBC URL, firewall, SSL params, user/password. |
| **Email never sends** | Brevo key; sender verified in Brevo; recipient set; **Settings → email** enabled; critical alert present. |
| **No Firecrawl alternatives** | Key in Settings or `FIRECRAWL_API_KEY`; outbound network; API quota / 429. |
| **Chat returns 503/502** | At least one of `OPENAI_API_KEY` / `ANTHROPIC_API_KEY` (or Settings); `LLM_CHAT_PROVIDER` matches a configured key; outbound HTTPS; provider billing / quota; read error text in response. |
| **JSP 500 on first request** | JDK version; full stack trace in console; ensure `schema.sql` ran (cloud: run DDL manually if `spring.sql.init.mode=never`). |

---

## 9. One-page checklist

- [ ] JDK 17+ installed  
- [ ] `./mvnw spring-boot:run` (or packaged JAR) starts without errors  
- [ ] **Cloud MySQL** (or other persistent DB) configured for anything beyond a demo  
- [ ] `schema.sql` applied on cloud DB  
- [ ] **Brevo** + **notification emails** if you want alert email  
- [ ] **Firecrawl** if you want advisor alternatives  
- [ ] **OpenAI and/or Anthropic** if you want floating chat to work  
- [ ] `/dashboard` and `/settings` verified in browser  

You are done when the checklist is green for your environment.

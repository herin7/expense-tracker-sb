# Neon / PostgreSQL setup

Use this if you want **Neon** (or any Postgres) instead of the default in-memory **H2**.

## Security first

If you ever pasted a database URL that included a **username and password** in a chat, ticket, or screenshot, **rotate that password** in the Neon console and treat the old secret as compromised. **Do not commit** connection strings with passwords to git.

## 1) Dependency

The project already includes the **PostgreSQL JDBC driver** (`postgresql` in `pom.xml`).

## 2) JDBC URL for Spring

Neon gives a URL like `postgresql://USER:PASSWORD@HOST/neondb?sslmode=require`.

Spring Boot expects:

```text
jdbc:postgresql://HOST:5432/neondb?sslmode=require
```

- Use your Neon **host** (often ends in `neon.tech`).
- Put **username** and **password** in `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD` (not inside the URL), or use Neon’s split connection fields.

If Neon adds `channel_binding=require` and your client misbehaves, try the same host with only `sslmode=require` first.

## 3) Environment variables (PowerShell example)

Replace placeholders with your Neon values (no angle brackets in real use):

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://YOUR_HOST/neondb?sslmode=require"
$env:SPRING_DATASOURCE_USERNAME = "YOUR_USER"
$env:SPRING_DATASOURCE_PASSWORD = "YOUR_PASSWORD"
$env:SQL_INIT_MODE = "always"
cd path\to\expense-tracker-sb
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=postgres"
```

First successful start with `SQL_INIT_MODE=always` runs `src/main/resources/schema-postgresql.sql` (tables + **`chat_message`** for persistent copilot history).

Then switch off re-running DDL on every boot:

```powershell
$env:SQL_INIT_MODE = "never"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=postgres"
```

## 4) Seed data (optional)

After schema exists, you can run `src/main/resources/data.sql` from Neon’s SQL editor (or `psql`) if you want the same demo rows as local H2. Adjust if anything conflicts with your data.

## 5) Chat memory

With Postgres (or H2 + `schema.sql`), the **`chat_message`** table stores the last **48** lines per `conversation_key` (HTTP session id + user id). Survives app restarts when the DB is persistent (Neon).

Clear a thread (same as local):

```http
POST /agent/chat/reset
Content-Type: application/json

{"userId":1}
```

(same session cookie as the UI).

## 6) Default profile unchanged

Without `--spring.profiles.active=postgres`, the app still uses **H2** from `application.properties` for quick runs and tests.

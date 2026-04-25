# Local MySQL setup (copy-paste)

Use this when you want **persistent data** on your machine instead of the default **in-memory H2** (`application.properties`).

The app already ships the **MySQL JDBC driver** (`mysql-connector-j` in `pom.xml`). You only need a running MySQL server, a database, credentials, and JDBC overrides when you start Spring Boot.

**Important:** `src/main/resources/schema.sql` uses the type **`CLOB`** (valid for H2). MySQL does **not** accept `CLOB` in `CREATE TABLE`. The commands below load the schema after replacing `CLOB` → **`LONGTEXT`**. After you apply DDL yourself, set **`spring.sql.init.mode=never`** so Spring Boot does not re-run the bundled `schema.sql` against MySQL (it would fail on `CLOB`).

---

## 1) Install MySQL Server (pick one)

### Windows — winget (PowerShell, admin optional depending on policy)

```powershell
winget install Oracle.MySQL
```

After install, add MySQL’s `bin` folder to **PATH** if `mysql` is not found (typical path):

```text
C:\Program Files\MySQL\MySQL Server 8.0\bin
```

### Windows — Chocolatey

```powershell
choco install mysql -y
```

### macOS (Homebrew)

```bash
brew install mysql
brew services start mysql
```

### Linux (Debian/Ubuntu)

```bash
sudo apt update
sudo apt install -y mysql-server
sudo systemctl enable --now mysql
```

---

## 2) Start the MySQL service (Windows)

**PowerShell (often needs elevation):**

```powershell
Get-Service -Name "*mysql*"
Start-Service -Name "MySQL80"
```

If the service name differs, use the name shown by `Get-Service -Name "*mysql*"`.

---

## 3) Log in as root and create database + user

Replace `YourRootPassword` with your **root** password. Replace `LocalDev_ChangeMe!` with your own app password before pasting.

**Windows / macOS / Linux — Command Prompt or PowerShell** (paths use `\` on Windows; adjust if you use Git Bash):

```powershell
mysql -u root -pYourRootPassword
```

At the `mysql>` prompt, paste:

```sql
CREATE DATABASE IF NOT EXISTS expense_tracker
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'expense_user'@'localhost' IDENTIFIED BY 'LocalDev_ChangeMe!';
GRANT ALL PRIVILEGES ON expense_tracker.* TO 'expense_user'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

---

## 4) Apply `schema.sql` (MySQL-safe: replace `CLOB`)

From the **repository root** (`expense-tracker-sb`).

### Windows PowerShell (recommended)

Uses the app user and prompts for **that user’s** password (`expense_user` / `LocalDev_ChangeMe!` if you used the example above):

```powershell
cd path\to\expense-tracker-sb
(Get-Content .\src\main\resources\schema.sql) -replace 'CLOB','LONGTEXT' | mysql -u expense_user -p expense_tracker
```

When prompted: `Enter password:` → type the password for `expense_user` and press Enter.

### One-line with password inline (less secure; only for disposable local VMs)

```powershell
(Get-Content .\src\main\resources\schema.sql) -replace 'CLOB','LONGTEXT' | mysql -u expense_user -pLocalDev_ChangeMe! expense_tracker
```

### macOS / Linux (bash)

```bash
cd /path/to/expense-tracker-sb
sed 's/CLOB/LONGTEXT/g' src/main/resources/schema.sql | mysql -u expense_user -p expense_tracker
```

---

## 5) Optional: seed demo data (`data.sql`)

```powershell
mysql -u expense_user -p expense_tracker < .\src\main\resources\data.sql
```

---

## 6) Run the Spring Boot app against local MySQL

Do **not** commit real passwords. Prefer **environment variables** for one session.

### Windows PowerShell (from repo root)

```powershell
cd path\to\expense-tracker-sb
$env:SPRING_DATASOURCE_URL = "jdbc:mysql://localhost:3306/expense_tracker?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:SPRING_DATASOURCE_USERNAME = "expense_user"
$env:SPRING_DATASOURCE_PASSWORD = "LocalDev_ChangeMe!"
$env:SPRING_DATASOURCE_DRIVER_CLASS_NAME = "com.mysql.cj.jdbc.Driver"
$env:SPRING_SQL_INIT_MODE = "never"
.\mvnw.cmd spring-boot:run
```

### macOS / Linux (bash)

```bash
cd /path/to/expense-tracker-sb
export SPRING_DATASOURCE_URL='jdbc:mysql://localhost:3306/expense_tracker?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
export SPRING_DATASOURCE_USERNAME='expense_user'
export SPRING_DATASOURCE_PASSWORD='LocalDev_ChangeMe!'
export SPRING_DATASOURCE_DRIVER_CLASS_NAME='com.mysql.cj.jdbc.Driver'
export SPRING_SQL_INIT_MODE='never'
./mvnw spring-boot:run
```

Open `http://localhost:8080/dashboard`.

---

## 7) Optional: same settings as a properties snippet (not committed)

If you prefer a file instead of env vars, create **`application-local-mysql.properties`** in the project root (Spring Boot picks up `application.properties` from the classpath plus optional external config). Example **root** file content:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/expense_tracker?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=expense_user
spring.datasource.password=LocalDev_ChangeMe!
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.sql.init.mode=never
```

Run with:

```powershell
.\mvnw.cmd spring-boot:run --spring.config.additional-location=file:./application-local-mysql.properties
```

Add `application-local-mysql.properties` to **`.gitignore`** if you put secrets there.

---

## 8) Quick verification (SQL)

```powershell
mysql -u expense_user -p expense_tracker -e "SHOW TABLES;"
```

You should see tables such as `expense`, `user_profile`, `app_settings`, etc.

---

## Troubleshooting

| Symptom | What to try |
|--------|--------------|
| `mysql` not recognized | Add MySQL `bin` to PATH or use full path to `mysql.exe`. |
| Access denied for `expense_user` | Re-run the `GRANT` block as `root`; confirm host is `'expense_user'@'localhost'`. |
| Unknown column / syntax error on startup | Ensure you used **`LONGTEXT`** schema (step 4) and **`SPRING_SQL_INIT_MODE=never`** (or `spring.sql.init.mode=never`) so Boot does not execute the H2-oriented `schema.sql` on MySQL. |
| Public key retrieval / SSL errors | Keep `allowPublicKeyRetrieval=true` for typical local installs; use provider-recommended SSL settings for production. |

For cloud MySQL and production-style URLs, see **[run.md](run.md)** section 4.

# Mini Project Report / PPT Content (Updated)

## 3) Database Design Details

### 3.1 Database Design Approach
The application follows a relational database design using SQL tables and repository-based access through Spring JDBC (`JdbcTemplate`).  
This design ensures structured storage, consistency, and easy report generation for the mini project use cases.

### 3.2 Core Tables and Their Purpose

1. **`app_user`**  
   Stores user-level identity data such as email, password hash, display name, and onboarding status.

2. **`user_profile`**  
   Stores profile attributes (salary, city, family size), used for dashboard and advisory context.

3. **`expense`**  
   Main transaction table for personal expenses with title, amount, category, and date.

4. **`category_budget`**  
   Stores per-category monthly budget limits for budget planning.

5. **`budget_rule`**  
   Stores active rule configurations used by alert logic (monthly total cap/category cap).

6. **`alert_record`**  
   Stores generated alerts with severity, message, timestamps, and acknowledgement status.

7. **`feedback_submission`**  
   Stores citizen/admin data collection form entries (name, email, role, priority, message).

8. **`split_expense`**  
   Stores shared/group expenses (title, total amount, payer, participants list) for friend-wise splitting and settlement.

9. **`app_settings`**  
   Stores configurable keys and flags (email settings, OpenAI/Anthropic keys, toggles).

10. **`chat_message`**  
    Stores persisted bot conversation messages used by chat endpoints.

### 3.3 Data Integrity and Validation Mechanisms

- **Unique constraint** on `app_user.email`.
- **Consistent user scoping** using `user_id` across transaction and analytics tables.
- **Server-side validation** in service layer before inserts/updates.
- **Indexed report tables** (`feedback_submission`, `split_expense`, `chat_message`) for better retrieval performance.
- **Central schema management** through `schema.sql` to keep database setup repeatable.

### 3.4 Database Support for Report Generation
The schema directly supports automatic report pages:

- Monthly expense report (`/reports/monthly`) with total + category breakdown.
- Feedback analytics report (`/reports/feedback`) with priority distribution.
- Split settlement summary (`/split-expenses`) showing receivable/payable balances.
- Alert history and acknowledgement tracking (`/alerts`).

---

## 4) Description of Selected Technology / API / Framework

### 4.1 MVC Framework and Backend
The project is implemented using **Spring Boot + Spring MVC** to satisfy the required MVC architecture.

- **Model:** Java POJO/domain classes (`Expense`, `AlertRecord`, `FeedbackSubmission`, `SplitExpense`).
- **View:** JSP pages under `WEB-INF/jsp`.
- **Controller:** Spring MVC controllers for routing, request handling, and report generation.

Business logic is implemented in service classes, while SQL operations are handled in repository classes.

### 4.2 UI and Presentation Layer

- **JSP (Java Server Pages)** for server-side rendering.
- **JSTL** for conditional rendering, loops, and safe output.
- **CSS-based responsive UI** with dashboard cards, forms, and report tables.

### 4.3 Persistence and Connectivity

- **Spring JDBC (`JdbcTemplate`)** for query execution and row mapping.
- Explicit SQL queries for create/read/update/delete and analytics.
- Lightweight architecture aligned with Advance Java Programming syllabus.

### 4.4 AI and External API Integration

The project includes practical AI features:

1. **AI Purchase Advisor**  
   Combines rule-based recommendation with optional LLM commentary.

2. **AI Tax Consultant (Claude API)**  
   Uses Anthropic Claude integration via API key stored in settings and provides tax-oriented responses based on user question and spending context.

3. **FlowSpend Chat Assistant**  
   Supports conversational financial guidance using stored context and recent chat memory.

### 4.5 Build, Runtime, and Deployment

- **Java 17**
- **Maven** build lifecycle
- **Embedded Tomcat** server for JSP support
- Default **H2** mode for classroom/demo use
- Optional switch to MySQL/PostgreSQL with profile/config updates

### 4.6 Key Framework APIs Used

- Spring MVC: `@Controller`, `@GetMapping`, `@PostMapping`, `@RequestParam`
- Spring DI: constructor injection
- Spring JDBC: `JdbcTemplate`
- Java Time API: `LocalDate`, `LocalDateTime`, `YearMonth`
- HTTP client usage for LLM API calls (OpenAI/Anthropic provider abstraction)

---

## 5) Screens of Developed Web Application (for PPT/Report)

> Keep screenshots in this order for clean presentation flow.

1. **Landing Page (`/`)**  
   Project intro, architecture alignment, and module links.

2. **Dashboard (`/dashboard`)**  
   Monthly KPIs, category trends, and risk/insight banners.

3. **Add Expense (`/expenses/new`)**  
   Expense data collection form.

4. **Expense List (`/expenses`)**  
   Expense records with management actions.

5. **Split With Friends (`/split-expenses`)**  
   Shared expense entry form + settlement balances.

6. **Feedback Data Collection (`/feedback`)**  
   Citizen/Admin form with role and priority.

7. **Monthly Expense Report (`/reports/monthly`)**  
   Category-wise and line-item monthly report.

8. **Feedback Report (`/reports/feedback`)**  
   Priority distribution and submissions list.

9. **Alerts Page (`/alerts`)**  
   Alert generation output and acknowledgement flow.

10. **AI Purchase Advisor (`/advisor`)**  
    Rule-based decision + LLM commentary.

11. **AI Tax Consultant (`/tax-consultant`)**  
    Claude-powered query-answer screen for tax guidance.

12. **Settings Page (`/settings`)**  
    API key configuration for AI and notification modules.

---

## 6) Conclusion & Future Enhancement

### 6.1 Conclusion
This mini project demonstrates end-to-end implementation of the MVC pattern in a client-server web application using Spring MVC and JSP.  
It fulfills Course Outcome CO5 through:

- interactive user data collection forms,
- robust server-side processing and validation,
- JDBC-based persistent data management,
- auto-generated analytical reports,
- and advanced features such as split-expense settlement and Claude-powered tax assistance.

Overall, the solution is practical, extensible, and suitable for academic as well as prototype-level real-world use.

### 6.2 Future Enhancements

1. **Multi-user authentication and role management**  
   Enable real login sessions with separate Admin/Citizen permissions.

2. **Receipt upload + OCR extraction**  
   Auto-read bill details from images/PDF and create expense entries.

3. **Exportable reports**  
   Add PDF/Excel/CSV export for monthly, feedback, and settlement reports.

4. **Advanced split settlement engine**  
   Add person-to-person minimal transaction suggestion (who pays whom).

5. **Tax regime comparison module**  
   Add old-vs-new regime calculator with deduction simulation.

6. **AI conversation history by module**  
   Keep dedicated memory threads for advisor and tax consultant sessions.

7. **Notification channels**  
   Add WhatsApp/SMS/email reminders for budget breaches and pending settlements.

8. **Cloud-native deployment**  
   Deploy using managed DB, monitoring dashboards, and environment-based secrets.

9. **REST API + mobile integration**  
   Expose major modules as secure APIs for Android/iOS frontends.

10. **Test coverage expansion**  
    Add unit/integration tests for services, controllers, and SQL repositories.

---

## References

1. Spring Boot Reference Documentation: [https://docs.spring.io/spring-boot/docs/current/reference/html/](https://docs.spring.io/spring-boot/docs/current/reference/html/)
2. Spring Framework MVC Reference: [https://docs.spring.io/spring-framework/reference/web/webmvc.html](https://docs.spring.io/spring-framework/reference/web/webmvc.html)
3. Spring JDBC Reference: [https://docs.spring.io/spring-framework/reference/data-access/jdbc.html](https://docs.spring.io/spring-framework/reference/data-access/jdbc.html)
4. Oracle Java SE 17 Documentation: [https://docs.oracle.com/en/java/javase/17/](https://docs.oracle.com/en/java/javase/17/)
5. Apache Maven Guides: [https://maven.apache.org/guides/](https://maven.apache.org/guides/)
6. H2 Database Engine Documentation: [https://www.h2database.com/html/main.html](https://www.h2database.com/html/main.html)
7. JSTL / Jakarta Tags Documentation: [https://jakarta.ee/specifications/tags/](https://jakarta.ee/specifications/tags/)
8. Anthropic API Documentation: [https://docs.anthropic.com/](https://docs.anthropic.com/)


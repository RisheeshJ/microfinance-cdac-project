# Microfinance Manager: Project Guide
A Web-Based Customer, Loan and Repayment Management System.
Read this once from top to bottom and you will be able to explain the whole project.

---------------------------------------------------------------------

## 1. What the system does
| Module | What you can do |
|---|---|
| Customers | Add, edit, delete, search (with name suggestions), view details |
| Loans | Create a loan (flat or reducing balance), see EMI, total interest, repayment schedule |
| Payments | Record full or partial payments; money goes to the oldest unpaid instalment first |
| Penalties | Late instalments get an automatic late-payment penalty |
| Dashboard | Totals, overdue summary, top overdue loans, collections per month |
| Reports | Overdue report; collections report between two dates |
| Demo data | One button loads 5 sample customers with loans and payments |

---------------------------------------------------------------------

## 2. Technology stack (exactly as in the project document)
| Component | Technology | Where you see it in this project |
|---|---|---|
| Language | Java 21 | every `.java` file |
| Backend | Spring Boot | `MicrofinanceManagerApplication.java`, `application.properties` |
| Web layer | Spring MVC | `controller/` package |
| View | Thymeleaf, HTML, CSS | `resources/templates/`, `resources/static/css/` |
| Persistence | Spring Data JPA / Hibernate | `model/` (entities), `repository/` |
| Database | MySQL 8.x | database `microfinance_db`, tables created automatically |
| Build tool | Maven | `pom.xml` |
| IDE | IntelliJ IDEA | where you open and run it |
| Testing | JUnit | `src/test/java/...` (18 tests) |
| Version control | Git / GitHub (optional) | `.gitignore` is ready |

(There is also ~20 lines of plain JavaScript, `static/js/customer-search.js`, for the name drop-down.)

---------------------------------------------------------------------

## 3. How one request travels (the most important diagram)

```
 Browser  --1-->  Controller  --2-->  Service  --3-->  Repository  --4-->  MySQL
 (HTML)           (receives)          (rules)          (SQL for us)        (tables)
    ^                 |
    +------6----------+  <--5-- Thymeleaf template fills in the HTML page
```
Example: you click "Create Loan".
1. The browser sends the form to `POST /loans`.
2. `LoanController` receives it and calls `LoanService.createLoan(...)`.
3. `LoanService` checks the rules, asks `ScheduleCalculator` for the schedule, and saves it.
4. `LoanRepository` writes the rows to MySQL (Hibernate writes the SQL).
5. The controller redirects to `/loans/7`, and `loans/view.html` is filled with data.
6. The browser shows the page.

**Why layers?** Each file has one job, so a change in one place does not break the others.

---------------------------------------------------------------------

## 4. File-by-file guide (`src/main/java/com/microfinance/`)

### model/ : the database tables (Hibernate turns each class into a table)
| File | Table | Purpose |
|---|---|---|
| `Customer.java` | customers | name, phone, email, address, ID number, date of birth |
| `Loan.java` | loans | amount, rate, term, interest type, date, status |
| `Installment.java` | installments | one row of the repayment schedule (due date, principal, interest, penalty, paid, status) |
| `Payment.java` | payments | one payment made by the customer |
| `InterestType`, `LoanStatus`, `InstallmentStatus`, `PaymentMode` | (none) | fixed lists of allowed values (enums) |

Relationships: **Customer 1 --- many Loan**, **Loan 1 --- many Installment**, **Loan 1 --- many Payment**.

### repository/ : talks to the database
`CustomerRepository`, `LoanRepository`, `InstallmentRepository`, `PaymentRepository`.
They are only *interfaces*. Spring writes the SQL from the method names,
e.g. `findByPhone(String phone)` becomes `SELECT ... WHERE phone = ?`.

### service/ : the business rules
| File | Job |
|---|---|
| `CustomerService` | validates customers (10-digit phone, no duplicates, age 18+), search, name suggestions |
| `LoanService` | validates a loan, builds its schedule, saves both together |
| `PaymentService` | validates a payment, spreads it over instalments, closes the loan when fully paid |
| `OverdueService` | marks late instalments OVERDUE and updates penalties (runs before pages are shown) |
| `DashboardService` | calculates every dashboard number |
| `ReportService` | overdue report and collections report |
| `DemoDataService` | loads the sample data |

### controller/ : receives browser requests, picks the page
`HomeController` (dashboard), `CustomerController`, `LoanController`, `PaymentController`,
`ReportController`, `DemoDataController`.

### dto/ : small "carrier" classes
`LoanForm` and `PaymentForm` carry what the user typed in a form.
`DashboardStats`, `OverdueRow`, `BarRow`, `CollectionReport` carry results to the pages.

### util/ : pure Java logic (no database, so it is easy to test)
| File | Job |
|---|---|
| `ScheduleCalculator` | **the EMI engine** (flat and reducing balance) |
| `RepaymentRules` | **penalty calculation** and **payment allocation** |
| `PaymentLedger` | **binary search** over payments sorted by date |
| `Trie` | **prefix tree** for name autocomplete |

### resources/
- `templates/` : HTML pages. `fragments/head.html` and `fragments/nav.html` are shared by all pages.
- `static/css/style.css` : all the styling. `static/js/customer-search.js` : the name drop-down.
- `application.properties` : database address, user and password.

---------------------------------------------------------------------

## 5. The formulas

**Flat rate**
```
total interest = principal x rate/100 x (months/12)
EMI            = (principal + total interest) / months
```
Example: 12,000 at 10% for 12 months: interest = 1,200; EMI = 13,200 / 12 = **1,100.00**.

**Reducing balance** (interest only on what is still unpaid)
```
r   = annual rate / 12 / 100
EMI = P x r x (1+r)^n / ((1+r)^n - 1)
each month:  interest = balance x r ;  principal = EMI - interest ;  balance = balance - principal
```
Example: 100,000 at 12% for 12 months: EMI = **8,884.88**; month-1 interest = 1,000.00.

**Why BigDecimal and not double?** `double` cannot store money exactly (0.1 + 0.2 = 0.30000000000000004).
Every amount is rounded to 2 decimals; the last instalment absorbs the rounding difference so totals match exactly.

**Late penalty** (constants at the top of `RepaymentRules.java`)
```
penalty = instalment amount x 0.1% x days late      (never more than 25% of the instalment)
```
Example: a 4,100 instalment that is 10 days late has penalty 41.00.

**Payment allocation:** a payment fills instalment 1, then 2, then 3 ... until the money runs out.
A payment larger than the outstanding balance is rejected. When every instalment is PAID the loan becomes CLOSED.

**Instalment status:** PENDING (not due yet), PARTIAL (part paid, not late), OVERDUE (past due date, not fully paid), PAID.

---------------------------------------------------------------------

## 6. Data structures and algorithms used (DSA)
| Data structure / algorithm | Where | Why it fits |
|---|---|---|
| **PriorityQueue (heap)** | `DashboardService` | always gives the loan with the largest overdue amount first (Top 5) |
| **HashMap** | `DashboardService` | groups overdue instalments by loan id in one pass |
| **TreeMap** | `DashboardService` | keeps months in order so the oldest can be dropped |
| **Trie** | `util/Trie`, `CustomerService` | name autocomplete; cost depends on letters typed, not on number of customers |
| **Binary search** | `util/PaymentLedger` | finds payments between two dates in about log2(n) steps |
| **Sorting (Comparator)** | `ReportService` | overdue report, oldest first |
| **EnumMap** | `ReportService` | totals per payment mode |
| **Lists (ArrayList)** | everywhere | schedules, payments |

---------------------------------------------------------------------

## 7. How to run
1. MySQL 8 must be running (password must match `spring.datasource.password` in `application.properties`).
2. Open the folder in IntelliJ IDEA, wait for Maven to finish, set the SDK to Java 21.
3. Run `MicrofinanceManagerApplication` (green play button).
4. Open **http://localhost:8080**

**Run the tests:** open `src/test/java/com/microfinance/util`, right-click the folder, **Run Tests**.

---------------------------------------------------------------------

## 8. Suggested demo for your presentation
1. Dashboard: click **Load demo data** (shows totals, overdue loans, monthly collections).
2. **Customers**: type "ra" in the search box and show the suggestions (Trie).
3. Open a customer, **+ New Loan**: 100,000 at 12% for 12 months, reducing balance, and show the schedule.
   Create the same with **Flat** and compare.
4. Open an overdue demo loan (Rahul Sharma): show the penalty column and OVERDUE status.
5. **Record Payment**: pay part of the outstanding and show how the oldest instalment is filled first.
6. **Overdue Report** and **Collections Report** (try a date range).
7. Show the IntelliJ console: Hibernate prints the SQL for each action.
8. Run the JUnit tests (18 green ticks).

---------------------------------------------------------------------

## 9. Likely viva questions
- **Why Spring Boot?** It removes manual setup: embedded Tomcat server, automatic database connection, ready-made MVC and JPA.
- **What is MVC?** Model (data classes), View (Thymeleaf pages), Controller (receives requests). Here a Service layer sits between Controller and Repository for business rules.
- **What is JPA / Hibernate?** JPA is the standard for mapping Java classes to tables; Hibernate is the implementation that writes the SQL.
- **What does `ddl-auto=update` do?** Creates or updates tables from the entity classes automatically.
- **What is `@Transactional`?** Everything inside succeeds together or is rolled back together (e.g. loan and its schedule).
- **Why DTO classes like `LoanForm`?** To keep what the user types separate from the database entity.
- **How do you stop duplicate customers?** Unique columns in the table plus a check in `CustomerService`.
- **Why `BigDecimal`?** Exact decimal arithmetic for money.
- **Flat vs reducing balance?** Flat charges interest on the full amount for the whole term; reducing balance only on the unpaid balance, so it costs less for the same quoted rate.
- **How are late payments handled?** `OverdueService` + `RepaymentRules`: 0.1% per day, capped at 25%.
- **How is a partial payment applied?** Oldest unpaid instalment first (`RepaymentRules.allocate`).
- **Where did you use DSA?** See section 6.

---------------------------------------------------------------------

## 10. Ideas if you want to extend it later
Login with roles (Spring Security), export reports to PDF/Excel, SMS reminders, a daily scheduled overdue check,
group loans, loan top-up and foreclosure.

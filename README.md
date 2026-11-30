# Microfinance Manager
A Web-Based Customer, Loan and Repayment Management System (college project).

**Tech:** Java 21, Spring Boot, Spring MVC, Thymeleaf/HTML/CSS, Spring Data JPA/Hibernate, MySQL 8.x, Maven, IntelliJ IDEA, JUnit. Packaged with Docker.

To understand the project, read **PROJECT_GUIDE.md**.

---

## Option A (easiest): run with Docker
You only need **Docker Desktop**. No Java, no MySQL, no IntelliJ.

1. Install Docker Desktop from https://www.docker.com/products/docker-desktop and start it
   (wait until it says "Engine running"; choose "Continue without signing in" if asked).
2. Open this project folder in File Explorer, click the address bar, type `cmd`, press Enter.
3. Type:
   ```
   docker compose up --build
   ```
   The first time takes several minutes (it downloads MySQL and Java and builds the project).
4. When you see `Started MicrofinanceManagerApplication`, open **http://localhost:8080**
5. Click **Load demo data** on the dashboard.

| What you want | Command |
|---|---|
| Stop (data is kept) | press `Ctrl + C`, then `docker compose down` |
| Start again | `docker compose up` |
| Run in the background | `docker compose up -d --build` |
| See the logs | `docker compose logs -f app` |
| Delete everything including the database | `docker compose down -v` |
| After pulling new code | `docker compose up --build` |

If port 8080 is busy, close the other program (for example the app running in IntelliJ).

---

## Option B: run with IntelliJ IDEA (for development)
1. Install **MySQL 8.x** (root password `1234`, port 3306) and **IntelliJ IDEA** (free edition).
2. Open the project folder in IntelliJ, wait for Maven to finish, set **File > Project Structure > SDK** to Java 21.
3. Run `src/main/java/com/microfinance/MicrofinanceManagerApplication.java` (green play button).
4. Open **http://localhost:8080**

If your MySQL password is not `1234`, change `spring.datasource.password` in `src/main/resources/application.properties`.

Run the tests: in IntelliJ right-click `src/test/java` and choose **Run Tests**.

---

## If something goes wrong
| Message | Fix |
|---|---|
| `docker` is not recognized | Docker Desktop is not installed, or you need to restart the computer / reopen the terminal. |
| "Docker daemon is not running" | Open Docker Desktop and wait for "Engine running". |
| `port is already allocated` (8080) | Stop the app in IntelliJ or whatever else uses 8080. |
| Page looks unstyled | Press Ctrl+F5 in the browser. |
| (IntelliJ) `Access denied for user 'root'` | MySQL password differs from `application.properties`. |
| (IntelliJ) `Communications link failure` | MySQL is not running. Windows key, type "Services", start **MySQL80**. |

## Working together on GitHub
- Get the latest work: **GitHub Desktop > Fetch origin > Pull origin**.
- Share your work: **Commit** your changes, then **Push origin**.
- Tell the group which files you are editing, so two people do not change the same file at once.

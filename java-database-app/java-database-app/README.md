# StaffBase – Connecting Java with a Database (JDBC)

A responsive Employee Directory that shows how a Java application connects to a relational database using **plain JDBC** (no ORM). All SQL is written by hand with `PreparedStatement`.

## How Java connects to the database
1. `application.properties` holds the JDBC URL, username and password.
2. Spring Boot creates a pooled `DataSource` (HikariCP).
3. `EmployeeDao` borrows a `Connection`, runs a `PreparedStatement`, maps the `ResultSet` to `Employee` objects, and closes everything with try-with-resources.
4. `DatabaseStatusService` reads `DatabaseMetaData` so the dashboard shows the live connection (product, version, driver, URL, connect time).

`ConsoleJdbcDemo.java` is a stand-alone Java `main` with the bare JDBC steps (DriverManager → PreparedStatement → ResultSet) for learning/viva.

## Features
- CRUD: add, edit, delete employees (INSERT / SELECT / UPDATE / DELETE)
- Search by name/email/title and filter by department (dynamic SQL with bound parameters)
- Aggregates: COUNT, AVG, GROUP BY department (dashboard stats and bar chart)
- Generated keys, unique email check, server-side validation
- Responsive layout (CSS Grid, table becomes cards on phones), dark/light theme, modal forms, animated bars

## Run
```bash
mvn spring-boot:run
```
Open http://localhost:8080 — demo data is inserted on first run. H2 console: `/h2-console` (JDBC URL `jdbc:h2:file:./data/employeedb`, user `sa`).

### Use MySQL instead
1. Uncomment the `mysql-connector-j` dependency in `pom.xml`.
2. In `application.properties` comment out the H2 URL and uncomment the MySQL lines (set your password).
3. Start MySQL and run the app — `schema.sql` creates the table and the database is auto-created.

## Structure
```
dao/         EmployeeDao (JDBC), DataException
model/       Employee
service/     EmployeeService (rules), DatabaseStatusService, DbInfo
controller/  EmployeeController, GlobalExceptionHandler
config/      DataSeeder
resources/   schema.sql, application.properties, templates/, static/css, static/js
ConsoleJdbcDemo.java   plain JDBC example
```

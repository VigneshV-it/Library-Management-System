# Library Management System

A console-based Library Management System built with **core Java** and **JDBC**, backed by a **MySQL** database. It supports book and member management, issuing/returning books, and automatic overdue fine calculation.

## Features

- Add, view, and search books
- Register and view members
- Issue a book to a member (checks copy availability, sets a 14-day due date)
- Return a book (auto-calculates a ₹5/day fine for late returns)
- View all currently overdue books

## Tech Stack

- Java (core, no frameworks)
- JDBC for database connectivity
- MySQL for storage
- Maven for dependency management

## Project Structure

```
LibraryManagementSystem/
├── pom.xml
├── sql/
│   └── schema.sql          # database schema + sample data
└── src/main/java/
    ├── Main.java            # console menu / entry point
    ├── DBConnection.java    # JDBC connection utility
    ├── Book.java            # Book model
    ├── Member.java           # Member model
    ├── BookDAO.java          # Book CRUD operations
    ├── MemberDAO.java        # Member CRUD operations
    └── TransactionService.java # issue/return logic + fine calculation
```

## Database Design

| Table | Purpose |
|---|---|
| `books` | book details + total/available copy counts |
| `members` | registered library members |
| `transactions` | issue/return records, linked via foreign keys to `books` and `members` |

## Setup

1. **Create the database:**
   ```bash
   mysql -u root -p < sql/schema.sql
   ```

2. **Update DB credentials** in `src/main/java/DBConnection.java`:
   ```java
   private static final String PASSWORD = "your_mysql_password";
   ```

3. **Build and run with Maven:**
   ```bash
   mvn clean package
   java -cp target/library-management-system.jar:$(mvn dependency:build-classpath -Dmdep.outputFile=/dev/stdout -q) Main
   ```

   Or simpler, run directly from an IDE (IntelliJ / Eclipse) after adding the
   `mysql-connector-j` jar to the classpath.

## Notes

- All SQL queries use `PreparedStatement` to prevent SQL injection.
- Fine calculation: `days overdue × ₹5`, computed from the difference between
  `due_date` and `return_date` using `java.time.LocalDate`.
- Foreign keys enforce referential integrity between transactions, books, and members.

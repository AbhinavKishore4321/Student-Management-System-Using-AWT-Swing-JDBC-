# Student Management System
### Java Swing + JDBC (MySQL) — College Assignment Project

---

## Project Structure

```
StudentManagementSystem/
├── src/
│   ├── DBConnection.java   ← Database connection (edit credentials here)
│   ├── Student.java        ← Model / data class
│   ├── StudentDAO.java     ← All SQL operations (CRUD)
│   └── StudentGUI.java     ← Main GUI + entry point (run this)
├── lib/
│   └── mysql-connector-j-x.x.x.jar   ← Place the JDBC driver here
├── database_setup.sql      ← Run this in MySQL first
└── README.md
```

---

## Step-by-Step Setup Guide

### Step 1 — Install Prerequisites
- Java JDK 8 or higher (check: `java -version`)
- MySQL Server (check: `mysql --version`)
- An IDE: **IntelliJ IDEA** (recommended) or **Eclipse**

---

### Step 2 — Set Up the Database

Open MySQL Workbench / phpMyAdmin / the MySQL terminal and run:

```sql
-- Copy-paste the contents of database_setup.sql, OR just run:
source /path/to/database_setup.sql;
```

This creates:
- Database: `student_db`
- Table: `students` with columns `id`, `name`, `roll_no`, `course`

---

### Step 3 — Download the JDBC Driver

1. Go to: https://dev.mysql.com/downloads/connector/j/
2. Download **mysql-connector-j-x.x.x.jar** (Platform Independent)
3. Place it inside the `lib/` folder of this project.

---

### Step 4 — Edit Your Database Credentials

Open `src/DBConnection.java` and update these three lines:

```java
private static final String URL      = "jdbc:mysql://localhost:3306/student_db";
private static final String USER     = "root";    // ← your MySQL username
private static final String PASSWORD = "oracle";         // ← your MySQL password
```

---

### Step 5 — Run with IntelliJ IDEA

1. Open IntelliJ → **File → Open** → select the `StudentManagementSystem/` folder
2. Right-click `lib/mysql-connector-j-x.x.x.jar` → **Add as Library**
3. Open `src/StudentGUI.java`
4. Click the **▶ Run** button (or press Shift+F10)

---

### Step 5 (Alternative) — Run from Command Line

```bash
# Compile (from the project root)
javac -cp "lib/mysql-connector-j-9.6.0.jar" -d out src/*.java

# Run
java -cp "out;lib/mysql-connector-j-9.6.0.jar" StudentGUI

# On Windows use semicolons:
java -cp "out;lib/mysql-connector-j-9.6.0.jar" StudentGUI
```

---

## Features

| Feature | Details |
|---|---|
| Add Student | Inserts name, roll number, course into DB |
| Update Student | Updates name & course by roll number |
| Delete Student | Removes student by roll number (with confirmation dialog) |
| View All Students | Loads full list into the table |
| Search by Roll No | Finds and displays a single student |
| Click-to-edit | Click any table row to auto-fill the form |
| Input validation | Blocks submission if any field is empty |
| Error handling | All DB errors shown via JOptionPane |

---

## Common Errors & Fixes

| Error | Fix |
|---|---|
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | JDBC .jar is not on the classpath — add it as a library |
| `Access denied for user 'root'` | Wrong password in `DBConnection.java` |
| `Unknown database 'student_db'` | Run `database_setup.sql` first |
| `Communications link failure` | MySQL server is not running — start it |

---

## Technologies Used

- **Java Swing** — GUI framework
- **JDBC** — Java Database Connectivity
- **MySQL** — Relational database
- **PreparedStatement** — SQL injection-safe queries
- **MVC-like separation** — Model (`Student`), DAO (`StudentDAO`), View (`StudentGUI`)

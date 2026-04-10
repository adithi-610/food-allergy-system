# Project Status Documentation

Date: 9 April 2026
Project: Food Allergen Management System for College Mess

## 1. Current Implementation Status

### Completed

1. Database schema designed with exactly 5 required tables:
   - Student
   - Allergen
   - Food_Item
   - Student_Allergy
   - Food_Allergen
2. Primary and Foreign keys are implemented.
3. Sample data is inserted:
   - 5 students
   - 4 allergens
   - 5 food items
   - Mapping data for student-allergy and food-allergen relations
4. Java JDBC project scaffold created.
5. Database connection logic separated into a dedicated class.
6. CRUD operations implemented for Student table.
7. Advanced SQL JOIN queries implemented:
   - Allergens for a food item
   - Unsafe foods for a student
   - Safe food options for a student
8. Console-based menu interface implemented.
9. Beginner-friendly comments and output formatting included.

### In Progress

- End-to-end runtime validation on your local machine (depends on JDBC JAR availability and local MySQL service status).

### Not Yet Done

1. Optional enhancements (recommended for final submission):
   - Input validation (phone format, empty strings, non-numeric IDs)
   - Exception-specific handling (e.g., SQLIntegrityConstraintViolationException)
   - Prepared sample screenshots for report
   - Automated unit tests

## 2. What is Working Right Now

1. SQL script can be run in MySQL Workbench to fully create and populate the schema.
2. Java code compiles with JDK when correct classpath is used.
3. Program menu supports all required operations.
4. Queries are written using JOIN logic and produce clear output.

## 3. What You Need To Do Next (Execution Checklist)

1. Run `sql/schema.sql` in MySQL Workbench.
2. Ensure MySQL is running and credentials are:
   - username: root
   - password: root
3. Download MySQL Connector JAR and keep it in project root.
4. Compile and run with classpath including connector JAR.
5. Perform demo test flow:
   - View students
   - Insert a new student
   - Update that student
   - Delete that student
   - Run all three advanced query options

## 4. How To Do Pending Steps

### A) Add JDBC Driver

- Download MySQL Connector/J from official MySQL site.
- Place JAR inside project folder.

### B) Compile

```bash
javac -cp ".:mysql-connector-j-8.4.0.jar" src/*.java
```

### C) Run

```bash
java -cp ".:src:mysql-connector-j-8.4.0.jar" Main
```

### D) Validate Query Results in Workbench

Use SQL checks:

```sql
USE messdb;
SELECT * FROM Student;
SELECT * FROM Student_Allergy;
SELECT * FROM Food_Allergen;
```

## 5. Known Constraints

1. Credentials are hardcoded (`root`/`root`) for beginner simplicity.
2. No GUI layer; this is a console app suitable for DBMS practical/project demo.
3. No framework usage (Hibernate/Spring) by design to keep JDBC concepts clear.

## 6. Suggested Next Improvements (If You Have Time)

1. Add allergy CRUD and food CRUD menus.
2. Add transaction handling for multi-step operations.
3. Move DB credentials to a config file.
4. Add report-ready ER diagram image.
5. Add test cases and expected output table in final report.

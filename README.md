# Food Allergen Management System for College Mess

A beginner-friendly DBMS project using Java (JDBC) + MySQL.

## Project Structure

- `sql/schema.sql`: Complete schema + sample data
- `src/DatabaseConnection.java`: MySQL connection logic
- `src/Student.java`: Student model class
- `src/StudentDAO.java`: CRUD operations for Student table
- `src/AllergyQueryService.java`: Advanced JOIN-based query methods
- `src/Main.java`: Console menu and user interaction

## Technologies Used

- Java (JDK 17+ recommended)
- JDBC
- MySQL 8+
- MySQL Workbench
- VS Code

## Database Name and Credentials

- Database: `messdb`
- Username: `root`
- Password: `root`

## Step 1: Create Schema in MySQL Workbench

1. Open MySQL Workbench.
2. Open and run `sql/schema.sql`.
3. Confirm data insertion by running:

```sql
USE messdb;
SELECT * FROM Student;
SELECT * FROM Allergen;
SELECT * FROM Food_Item;
```

## Step 2: Add MySQL JDBC Driver

Download `mysql-connector-j` JAR and place it in this project folder (or any known path).

Example filename:

- `mysql-connector-j-8.4.0.jar`

## Step 3: Compile and Run (Terminal)

From the `food-allergen-dbms` folder:

```bash
javac -cp ".:mysql-connector-j-8.4.0.jar" src/*.java
java -cp ".:src:mysql-connector-j-8.4.0.jar" Main
```

On Windows, use `;` instead of `:` in classpath.

## Implemented Features

### CRUD Operations

1. Insert Student
2. View All Students
3. Update Student
4. Delete Student

### Advanced Queries (JOINs)

1. Find all allergens for a given food item
2. Find foods unsafe for a specific student
3. Find safe food options for a student

## Sample Console Output

```text
===== Food Allergen Management System =====
1. Insert Student
2. View All Students
3. Update Student
4. Delete Student
5. Find Allergens for a Food Item
6. Find Unsafe Foods for a Student
7. Find Safe Foods for a Student
8. Exit
Enter your choice: 2

--- Student List ---
ID         Name                 Hostel       Contact
---------------------------------------------------------------
1          Alice Smith          Hostel A     9876543210
2          Bob Johnson          Hostel B     8765432109
3          Charlie Brown        Hostel A     7654321098
4          Diana Prince         Hostel C     6543210987
5          Evan Wright          Hostel B     5432109876
```

## Normalization (UNF to 3NF)

### UNF
One big table with repeated/multi-valued data such as multiple allergens per student and multiple allergens per food item.

### 1NF
Make values atomic by removing repeating groups. This naturally leads to separate entries for students, foods, and allergens.

### 2NF
Remove partial dependencies by separating entity tables and mapping tables:

- `Student(student_id, name, hostel, contact)`
- `Allergen(allergen_id, allergen_name)`
- `Food_Item(food_id, food_name, category)`
- `Student_Allergy(student_id, allergen_id)`
- `Food_Allergen(food_id, allergen_id)`

### 3NF
Remove transitive dependencies. In each table, non-key attributes depend only on the key, and there are no hidden non-key to non-key dependencies.

## Why this Design Works

- Supports many allergies per student.
- Supports many allergens per food item.
- Avoids data duplication.
- Makes JOIN queries straightforward and efficient for project demonstrations.

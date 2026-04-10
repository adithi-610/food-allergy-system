# Database Schema Documentation

## Database Overview

**Database Name**: `messdb`  
**Purpose**: Manages allergen information for a college hostel mess (dining facility)  
**Type**: Relational (MySQL 8.0+)

## Schema Diagram

```
                    ┌─────────────────┐
                    │    Student      │
                    ├─────────────────┤
                    │ PK: student_id  │
                    │    name         │
                    │    hostel       │
                    │    contact      │
                    └────────┬────────┘
                             │
                    ┌────────▼────────┐
                    │ Student_Allergy │ (Junction)
                    ├─────────────────┤
                    │ PK+FK: student_id
                    │ PK+FK: allergen_id
                    └────────┬────────┘
                             │
                    ┌────────▼────────┐
                    │   Allergen      │
                    ├─────────────────┤
                    │ PK: allergen_id │
                    │ UNIQUE: allergen_name
                    └────────┬────────┘
                             │
                    ┌────────▼────────┐
                    │ Food_Allergen   │ (Junction)
                    ├─────────────────┤
                    │ PK+FK: food_id  │
                    │ PK+FK: allergen_id
                    └────────┬────────┘
                             │
                    ┌────────▼────────┐
                    │   Food_Item     │
                    ├─────────────────┤
                    │ PK: food_id     │
                    │    food_name    │
                    │    category     │
                    └─────────────────┘
```

## Table Definitions

### 1. **Student** (Core Entity)

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `student_id` | INT | PRIMARY KEY, AUTO_INCREMENT | Unique identifier |
| `name` | VARCHAR(100) | NOT NULL | Full name of student |
| `hostel` | VARCHAR(50) | NOT NULL | Hostel/wing assignment |
| `contact` | VARCHAR(15) | - | Phone number |

**Sample Data**:
```
| student_id | name           | hostel     | contact    |
|------------|----------------|------------|------------|
| 1          | Alice Smith    | Hostel A   | 9876543210 |
| 2          | Bob Johnson    | Hostel B   | 8765432109 |
| 3          | Charlie Brown  | Hostel A   | 7654321098 |
| 4          | Diana Prince   | Hostel C   | 6543210987 |
| 5          | Evan Wright    | Hostel B   | 5432109876 |
```

### 2. **Allergen** (Reference Entity)

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `allergen_id` | INT | PRIMARY KEY, AUTO_INCREMENT | Unique identifier |
| `allergen_name` | VARCHAR(50) | NOT NULL, UNIQUE | Name of allergen |

**Sample Data**:
```
| allergen_id | allergen_name |
|-------------|---------------|
| 1           | Peanuts       |
| 2           | Dairy         |
| 3           | Gluten        |
| 4           | Shellfish     |
```

### 3. **Food_Item** (Reference Entity)

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `food_id` | INT | PRIMARY KEY, AUTO_INCREMENT | Unique identifier |
| `food_name` | VARCHAR(100) | NOT NULL | Name of food item |
| `category` | VARCHAR(50) | NOT NULL | Meal type (Breakfast, Lunch, Dinner) |

**Sample Data**:
```
| food_id | food_name              | category   |
|---------|------------------------|------------|
| 1       | Peanut Butter Sandwich | Breakfast  |
| 2       | Mac and Cheese         | Lunch      |
| 3       | Grilled Chicken Salad  | Lunch      |
| 4       | Shrimp Fried Rice      | Dinner     |
| 5       | Vegan Scramble         | Breakfast  |
```

### 4. **Student_Allergy** (Junction Table)

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `student_id` | INT | PRIMARY KEY, FOREIGN KEY | References Student |
| `allergen_id` | INT | PRIMARY KEY, FOREIGN KEY | References Allergen |

**Purpose**: Maps students to their allergies (many-to-many)

**Sample Data**:
```
| student_id | allergen_id |
|------------|-------------|
| 1          | 1           | ← Alice is allergic to Peanuts
| 2          | 2           | ← Bob is allergic to Dairy
| 2          | 3           | ← Bob is allergic to Gluten
| 3          | 4           | ← Charlie is allergic to Shellfish
| 5          | 1           | ← Evan is allergic to Peanuts
| 5          | 2           | ← Evan is allergic to Dairy
```

### 5. **Food_Allergen** (Junction Table)

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `food_id` | INT | PRIMARY KEY, FOREIGN KEY | References Food_Item |
| `allergen_id` | INT | PRIMARY KEY, FOREIGN KEY | References Allergen |

**Purpose**: Maps foods to their allergen content (many-to-many)

**Sample Data**:
```
| food_id | allergen_id |
|---------|-------------|
| 1       | 1           | ← Peanut Butter Sandwich contains Peanuts
| 1       | 3           | ← Peanut Butter Sandwich contains Gluten
| 2       | 2           | ← Mac and Cheese contains Dairy
| 2       | 3           | ← Mac and Cheese contains Gluten
| 4       | 4           | ← Shrimp Fried Rice contains Shellfish
```

## Key Relationships

### Foreign Key Constraints

| Constraint | Relationship | Cascade Rules |
|-----------|--------------|---------------|
| `fk_sa_student` | Student ← Student_Allergy | ON DELETE CASCADE, ON UPDATE CASCADE |
| `fk_sa_allergen` | Allergen ← Student_Allergy | ON DELETE CASCADE, ON UPDATE CASCADE |
| `fk_fa_food` | Food_Item ← Food_Allergen | ON DELETE CASCADE, ON UPDATE CASCADE |
| `fk_fa_allergen` | Allergen ← Food_Allergen | ON DELETE CASCADE, ON UPDATE CASCADE |

**Example**: Deleting a student automatically removes their allergy mappings (Student_Allergy records).

## Important Queries

### 1. Find All Allergens in a Food Item
```sql
SELECT f.food_name, a.allergen_name
FROM Food_Item f
JOIN Food_Allergen fa ON f.food_id = fa.food_id
JOIN Allergen a ON fa.allergen_id = a.allergen_id
WHERE f.food_name = 'Mac and Cheese'
ORDER BY a.allergen_name;
```

**Sample Output**:
```
| food_name      | allergen_name |
|────────────────|───────────────|
| Mac and Cheese | Dairy         |
| Mac and Cheese | Gluten        |
```

### 2. Find Unsafe Foods for a Student
```sql
SELECT DISTINCT s.name AS student_name, f.food_name, a.allergen_name
FROM Student s
JOIN Student_Allergy sa ON s.student_id = sa.student_id
JOIN Allergen a ON sa.allergen_id = a.allergen_id
JOIN Food_Allergen fa ON a.allergen_id = fa.allergen_id
JOIN Food_Item f ON fa.food_id = f.food_id
WHERE s.student_id = 2
ORDER BY f.food_name, a.allergen_name;
```

**Sample Output** (for Bob, student_id = 2):
```
| student_name | food_name              | allergen_name |
|──────────────|────────────────────────|───────────────|
| Bob Johnson  | Mac and Cheese         | Dairy         |
| Bob Johnson  | Mac and Cheese         | Gluten        |
| Bob Johnson  | Peanut Butter Sandwich | Gluten        |
```

### 3. Find Safe Foods for a Student
```sql
SELECT f.food_name, f.category
FROM Food_Item f
WHERE f.food_id NOT IN (
    SELECT fa.food_id
    FROM Food_Allergen fa
    JOIN Student_Allergy sa ON fa.allergen_id = sa.allergen_id
    WHERE sa.student_id = 2
)
ORDER BY f.food_name;
```

**Sample Output** (for Bob, student_id = 2):
```
| food_name             | category   |
|─────────────────────────|───────────|
| Grilled Chicken Salad | Lunch      |
| Shrimp Fried Rice     | Dinner     |
| Vegan Scramble        | Breakfast  |
```

## Data Integrity & Constraints

| Constraint | Type | Details |
|-----------|------|---------|
| Primary Keys | All tables | Ensure uniqueness |
| Unique | Allergen.allergen_name | No duplicate allergen names |
| Foreign Keys | Junction tables | Maintain referential integrity |
| Cascading | All FKs | Delete/Update cascades to maintain consistency |
| NOT NULL | name, hostel, allergen_name, food_name, category | Prevent incomplete records |

## Normalization

**Normalization Level**: 3NF (Third Normal Form)

- **1NF**: All values are atomic; no repeating groups
- **2NF**: All non-key attributes depend on entire primary key
- **3NF**: No transitive dependencies; all non-key attributes depend only on primary key

## Performance Considerations

### Indexes to Add (Optional)
```sql
CREATE INDEX idx_student_name ON Student(name);
CREATE INDEX idx_allergen_name ON Allergen(allergen_name);
CREATE INDEX idx_food_name ON Food_Item(food_name);
CREATE INDEX idx_food_category ON Food_Item(category);
```

### Query Optimization
- Use `DISTINCT` in unsafe foods query to avoid duplicate rows
- Use `NOT IN` subquery for safe foods (efficient for moderate data)
- Consider `LEFT JOIN` with `WHERE IS NULL` alternative for safe foods on large datasets

## Schema Creation

Run the SQL script to create the entire schema with sample data:

```bash
# In MySQL Workbench or CLI
source sql/schema.sql;
```

Or execute the SQL file content directly in MySQL.

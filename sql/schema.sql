-- Food Allergen Management System
-- DBMS Project Schema + Sample Data
-- Database: messdb

CREATE DATABASE IF NOT EXISTS messdb;
USE messdb;

-- Drop tables in dependency order for clean re-runs
DROP TABLE IF EXISTS Food_Allergen;
DROP TABLE IF EXISTS Student_Allergy;
DROP TABLE IF EXISTS Food_Item;
DROP TABLE IF EXISTS Allergen;
DROP TABLE IF EXISTS Student;

-- 1) Student table
CREATE TABLE Student (
    student_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    hostel VARCHAR(50) NOT NULL,
    contact VARCHAR(15)
);

-- 2) Allergen table
CREATE TABLE Allergen (
    allergen_id INT PRIMARY KEY AUTO_INCREMENT,
    allergen_name VARCHAR(50) NOT NULL UNIQUE
);

-- 3) Food_Item table
CREATE TABLE Food_Item (
    food_id INT PRIMARY KEY AUTO_INCREMENT,
    food_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL
);

-- 4) Student_Allergy mapping table
CREATE TABLE Student_Allergy (
    student_id INT NOT NULL,
    allergen_id INT NOT NULL,
    PRIMARY KEY (student_id, allergen_id),
    CONSTRAINT fk_sa_student
        FOREIGN KEY (student_id) REFERENCES Student(student_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_sa_allergen
        FOREIGN KEY (allergen_id) REFERENCES Allergen(allergen_id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

-- 5) Food_Allergen mapping table
CREATE TABLE Food_Allergen (
    food_id INT NOT NULL,
    allergen_id INT NOT NULL,
    PRIMARY KEY (food_id, allergen_id),
    CONSTRAINT fk_fa_food
        FOREIGN KEY (food_id) REFERENCES Food_Item(food_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_fa_allergen
        FOREIGN KEY (allergen_id) REFERENCES Allergen(allergen_id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

-- Sample data: Students (5)
INSERT INTO Student (name, hostel, contact) VALUES
('Alice Smith', 'Hostel A', '9876543210'),
('Bob Johnson', 'Hostel B', '8765432109'),
('Charlie Brown', 'Hostel A', '7654321098'),
('Diana Prince', 'Hostel C', '6543210987'),
('Evan Wright', 'Hostel B', '5432109876');

-- Sample data: Allergens (4)
INSERT INTO Allergen (allergen_name) VALUES
('Peanuts'),
('Dairy'),
('Gluten'),
('Shellfish');

-- Sample data: Food items (5)
INSERT INTO Food_Item (food_name, category) VALUES
('Peanut Butter Sandwich', 'Breakfast'),
('Mac and Cheese', 'Lunch'),
('Grilled Chicken Salad', 'Lunch'),
('Shrimp Fried Rice', 'Dinner'),
('Vegan Scramble', 'Breakfast');

-- Student -> Allergen mappings
-- Alice -> Peanuts
-- Bob -> Dairy, Gluten
-- Charlie -> Shellfish
-- Diana -> none
-- Evan -> Peanuts, Dairy
INSERT INTO Student_Allergy (student_id, allergen_id) VALUES
(1, 1),
(2, 2), (2, 3),
(3, 4),
(5, 1), (5, 2);

-- Food -> Allergen mappings
-- Peanut Butter Sandwich -> Peanuts, Gluten
-- Mac and Cheese -> Dairy, Gluten
-- Grilled Chicken Salad -> none
-- Shrimp Fried Rice -> Shellfish
-- Vegan Scramble -> none
INSERT INTO Food_Allergen (food_id, allergen_id) VALUES
(1, 1), (1, 3),
(2, 2), (2, 3),
(4, 4);

-- Useful verification queries
SELECT * FROM Student;
SELECT * FROM Allergen;
SELECT * FROM Food_Item;
SELECT * FROM Student_Allergy;
SELECT * FROM Food_Allergen;

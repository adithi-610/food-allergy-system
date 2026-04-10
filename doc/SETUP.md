# Installation & Setup Guide

## Prerequisites

Before you begin, ensure you have the following installed:

- **Java Development Kit (JDK)**: 17 or higher
  - [Download from Oracle](https://www.oracle.com/java/technologies/downloads/)
  - Verify: `java -version`
  
- **MySQL Server**: 8.0 or higher
  - [Download from MySQL](https://dev.mysql.com/downloads/mysql/)
  - Verify: `mysql --version` (or check in MySQL Workbench)
  
- **MySQL Workbench**: Optional but recommended for database management
  - [Download from MySQL](https://dev.mysql.com/downloads/workbench/)

- **Git**: For version control
  - [Download from git-scm.com](https://git-scm.com/)

---

## Step 1: Clone or Download the Project

### Option A: Clone from GitHub
```bash
git clone https://github.com/yourusername/food-allergen-dbms.git
cd food-allergen-dbms
```

### Option B: Download as ZIP
1. Download the ZIP file
2. Extract it to your desired location
3. Open terminal and navigate to the folder

---

## Step 2: Verify MySQL is Running

### On macOS/Linux:
```bash
# Check if MySQL is running
mysql --version

# Start MySQL if not running
brew services start mysql
```

### On Windows:
```bash
# Check if MySQL service is running
net start MySQL80
```

### Using MySQL Workbench:
1. Open MySQL Workbench
2. Click on your local connection (default: "Local instance MySQL80")
3. If connected, you're good to go

---

## Step 3: Create Database & Load Schema

### Option A: Using MySQL Workbench (Recommended for beginners)

1. Open **MySQL Workbench**
2. Click on your local MySQL instance
3. Go to **File** → **Open SQL Script**
4. Select `sql/schema.sql` from your project folder
5. Click **Execute All** (lightning bolt icon) or press `Ctrl+Shift+Enter`
6. Verify success by running:
   ```sql
   USE messdb;
   SELECT COUNT(*) FROM Student;
   ```
   Should return: `5`

### Option B: Using Terminal/CLI

```bash
# Log in to MySQL
mysql -u root -p

# Enter your MySQL password when prompted
# Then run:
source sql/schema.sql;
```

Or in one command:
```bash
mysql -u root -p < sql/schema.sql
```

---

## Step 4: Download MySQL JDBC Driver

The project requires the **MySQL Connector/J** JDBC driver.

### Option A: Already Included (Recommended)
- The driver `mysql-connector-j-9.6.0.jar` is already in the project folder
- No additional download needed

### Option B: Download Manually (If needed)
1. Go to [MySQL Connector/J Download](https://dev.mysql.com/downloads/connector/j/)
2. Download version **9.6.0** or compatible
3. Extract the JAR file
4. Place `mysql-connector-j-9.6.0.jar` in the project root folder

**Verify JAR is present**:
```bash
ls -la mysql-connector-j-9.6.0.jar
```

---

## Step 5: Verify Database Connection

Before compiling, update credentials if needed (optional):

**Default credentials** (in `src/DatabaseConnection.java`):
```
URL: jdbc:mysql://localhost:3306/messdb
Username: root
Password: adithi123
```

If your MySQL setup is different, edit:
```bash
nano src/DatabaseConnection.java
```

Change these lines:
```java
private static final String USER = "root";           // Your MySQL username
private static final String PASSWORD = "adithi123";  // Your MySQL password
```

---

## Step 6: Compile Java Code

Navigate to the project root directory and run:

### On macOS/Linux:
```bash
javac -cp ".:mysql-connector-j-9.6.0.jar" src/*.java
```

### On Windows:
```bash
javac -cp ".;mysql-connector-j-9.6.0.jar" src/*.java
```

**Expected output**: No errors (silent on success)

**Verify compilation**:
```bash
ls -la src/*.class
```
You should see `.class` files for all Java files.

---

## Step 7: Run the Application

### Option A: CLI Application

```bash
# macOS/Linux
java -cp ".:src:mysql-connector-j-9.6.0.jar" Main

# Windows
java -cp ".;src;mysql-connector-j-9.6.0.jar" Main
```

**Expected output**:
```
===== Food Allergen Management System =====
1. Insert Student
2. View All Students
3. Update Student
4. Delete Student
5. Find Allergens for a Food Item
6. Find Unsafe Foods for a Student
7. Find Safe Foods for a Student
8. Exit
Enter your choice:
```

### Option B: Web UI Application

```bash
# macOS/Linux
java -cp ".:src:mysql-connector-j-9.6.0.jar" WebServerApp

# Windows
java -cp ".;src;mysql-connector-j-9.6.0.jar" WebServerApp
```

**Expected output**:
```
Web UI started at http://localhost:8080
```

**Open in browser**:
- Navigate to `http://localhost:8080`
- You should see the "MessGuard Control Panel" dashboard

---

## Step 8: Test the Application

### CLI Test Flow

1. **View All Students** (Option 2)
   - Should display the 5 sample students

2. **Find Allergens for a Food** (Option 5)
   - Enter: `Mac and Cheese`
   - Should find: `Dairy`, `Gluten`

3. **Find Unsafe Foods for a Student** (Option 6)
   - Enter: `2` (Bob Johnson)
   - Should find unsafe foods he's allergic to

4. **Find Safe Foods for a Student** (Option 7)
   - Enter: `2` (Bob Johnson)
   - Should find foods without his allergens

### Web UI Test Flow

1. Open **Student Desk** tab
   - View all students in a table
   - Try adding, editing, deleting a student

2. Click **Allergy Insights** tab
   - **Allergens In Food**: Enter "Mac and Cheese" → Should show `Dairy | Gluten`
   - **Unsafe Foods**: Enter student ID `2` → Should list unsafe foods
   - **Safe Foods**: Enter student ID `2` → Should list safe foods

---

## Troubleshooting

### Issue: "Connection refused"
**Causes**:
- MySQL server is not running
- Wrong hostname/port in `DatabaseConnection.java`
- Wrong credentials

**Solution**:
```bash
# Check if MySQL is running
mysql -u root -p
# Enter password to verify connection

# If not running, start it
brew services start mysql  # macOS
```

---

### Issue: "Access denied for user 'root'@'localhost'"
**Cause**: Wrong password

**Solution**:
1. Edit `src/DatabaseConnection.java`
2. Update the `PASSWORD` variable to match your MySQL password
3. Recompile: `javac -cp ".:mysql-connector-j-9.6.0.jar" src/*.java`

---

### Issue: "Can't find messdb database"
**Cause**: Schema not imported

**Solution**:
1. Ensure `sql/schema.sql` has been executed
2. Verify in MySQL Workbench:
   ```sql
   SHOW DATABASES;  -- Should list 'messdb'
   USE messdb;
   SHOW TABLES;     -- Should list 5 tables
   ```

---

### Issue: "JDBC driver not found"
**Cause**: MySQL Connector JAR not in classpath

**Solution**:
1. Verify JAR exists: `ls -la mysql-connector-j-9.6.0.jar`
2. Ensure it's in the project root (same directory as `src/`)
3. Recompile with correct classpath

---

### Issue: "Port 8080 already in use"
**Cause**: Another application is using port 8080

**Solution**:
```bash
# Kill process on port 8080 (macOS/Linux)
lsof -ti:8080 | xargs kill -9

# Or choose a different port (not recommended without code changes)
```

---

## File Structure Check

After setup, your folder should look like:

```
food-allergen-dbms/
├── src/
│   ├── Main.java
│   ├── Student.java
│   ├── StudentDAO.java
│   ├── AllergyQueryService.java
│   ├── DatabaseConnection.java
│   ├── WebServerApp.java
│   └── *.class            (compiled files)
├── sql/
│   └── schema.sql
├── web/
│   ├── index.html
│   └── assets/
│       ├── app.js
│       └── styles.css
├── doc/
│   ├── ARCHITECTURE.md
│   ├── DATABASE.md
│   ├── API.md
│   ├── SETUP.md
│   └── CONTRIBUTING.md
├── mysql-connector-j-9.6.0.jar
├── README.md
├── PROJECT_STATUS.md
└── .gitignore
```

---

## Next Steps

- **For Faculty Demo**: See [ARCHITECTURE.md](ARCHITECTURE.md) for system overview
- **For Development**: See [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines
- **For API Usage**: See [API.md](API.md) for endpoint documentation
- **For Database**: See [DATABASE.md](DATABASE.md) for schema details

---

## Quick Reference Commands

```bash
# Compile
javac -cp ".:mysql-connector-j-9.6.0.jar" src/*.java

# Run CLI
java -cp ".:src:mysql-connector-j-9.6.0.jar" Main

# Run Web Server
java -cp ".:src:mysql-connector-j-9.6.0.jar" WebServerApp

# Check MySQL
mysql -u root -p -e "SHOW DATABASES"

# View Java version
java -version

# Verify JAR
file mysql-connector-j-9.6.0.jar
```

---

## Support

If you encounter issues:

1. **Check the Troubleshooting section** above
2. **Verify all prerequisites** are installed
3. **Check README.md** for additional information
4. **Review Database.md** if there are schema-related issues

Happy coding! 🚀

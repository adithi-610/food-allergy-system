# 🍽️ Food Allergen Management System for College Mess

> A professional dual-interface DBMS application for managing student allergies and identifying safe food options in college dining facilities.

**Built with Java, JDBC, MySQL, and Vanilla JavaScript**

---

## 📋 Quick Links

- **📖 Full Setup Guide**: [SETUP.md](doc/SETUP.md)
- **🏗️ Architecture**: [ARCHITECTURE.md](doc/ARCHITECTURE.md)
- **🗄️ Database Schema**: [DATABASE.md](doc/DATABASE.md)
- **📡 REST API Docs**: [API.md](doc/API.md)
- **🤝 Contributing**: [CONTRIBUTING.md](doc/CONTRIBUTING.md)

---

## ✨ Features

### Core CRUD Operations
- ✅ **Create**: Insert new student records with hostel & contact info
- ✅ **Read**: View all students in a formatted table
- ✅ **Update**: Modify student information
- ✅ **Delete**: Remove student records with CASCADE integrity

### Advanced Allergy Queries
- 🔍 **Find Allergens in Food**: Identify all allergens in a specific food item
- 🚫 **Unsafe Foods**: List foods a student should avoid
- ✅ **Safe Foods**: Display food options safe for a student to eat

### Dual User Interfaces
1. **CLI Application** (`Main.java`)
   - Menu-driven console interface
   - Ideal for quick operations & testing
   - Beginner-friendly text-based I/O

2. **Web UI Application** (`WebServerApp.java`)
   - Professional responsive dashboard
   - Real-time form validation
   - Formatted result display
   - Tab-based navigation

---

## 🎯 System Architecture

```
┌─────────────────────────────────────────────────┐
│   User Interfaces (CLI + Web Browser)           │
└────────────────┬────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────┐
│   Business & Data Access Layer (Java)           │
│  - StudentDAO, AllergyQueryService              │
│  - WebServerApp (REST APIs)                     │
└────────────────┬────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────┐
│   JDBC Connection Management                    │
│   DatabaseConnection.java                       │
└────────────────┬────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────┐
│   MySQL Database (messdb)                       │
│   5 Tables: Student, Allergen, Food_Item,      │
│   Student_Allergy, Food_Allergen                │
└─────────────────────────────────────────────────┘
```

See [ARCHITECTURE.md](doc/ARCHITECTURE.md) for detailed system design.

---

## 📂 Project Structure

```
food-allergen-dbms/
├── src/                          # Java Source Files
│   ├── Main.java                # CLI Application Entry Point
│   ├── Student.java             # Student Model Class
│   ├── StudentDAO.java          # CRUD Data Access Object
│   ├── AllergyQueryService.java # Complex Query Logic
│   ├── DatabaseConnection.java  # JDBC Connection Management
│   └── WebServerApp.java        # Web Server + REST APIs
│
├── sql/
│   └── schema.sql               # Database Schema + Sample Data
│
├── web/                         # Frontend (SPA)
│   ├── index.html              # Main Dashboard HTML
│   └── assets/
│       ├── app.js              # JavaScript Logic & API Calls
│       └── styles.css          # Professional Styling
│
├── doc/                         # Comprehensive Documentation
│   ├── ARCHITECTURE.md         # System Design & Components
│   ├── DATABASE.md             # Schema Design & Queries
│   ├── API.md                  # REST API Documentation
│   ├── SETUP.md                # Installation Guide
│   └── CONTRIBUTING.md         # Development Guidelines
│
├── mysql-connector-j-9.6.0.jar # JDBC Driver (Included)
├── README.md                    # This File
├── PROJECT_STATUS.md           # Implementation Status
└── .gitignore                  # Git Ignore Rules
```

---

## 🚀 Quick Start

### Prerequisites
- **Java 17+** ([Download](https://www.oracle.com/java/technologies/downloads/))
- **MySQL 8.0+** ([Download](https://dev.mysql.com/downloads/mysql/))
- **Git** (optional, for cloning)

### Installation (5 minutes)

1. **Clone/Download Project**
   ```bash
   git clone https://github.com/yourusername/food-allergen-dbms.git
   cd food-allergen-dbms
   ```

2. **Create Database**
   ```bash
   mysql -u root -p < sql/schema.sql
   ```

3. **Compile**
   ```bash
   javac -cp ".:mysql-connector-j-9.6.0.jar" src/*.java
   ```

4. **Run CLI or Web UI**
   ```bash
   # CLI Application
   java -cp ".:src:mysql-connector-j-9.6.0.jar" Main

   # OR Web Server (visit http://localhost:8080)
   java -cp ".:src:mysql-connector-j-9.6.0.jar" WebServerApp
   ```

**Full Setup Guide**: See [SETUP.md](doc/SETUP.md)

---

## 📊 Database Schema

5 Tables with Referential Integrity:
- **Student**: Core student records
- **Allergen**: List of known allergens
- **Food_Item**: Menu items with categories
- **Student_Allergy**: Many-to-many mapping (student ↔ allergen)
- **Food_Allergen**: Many-to-many mapping (food ↔ allergen)

**Sample Data Included**:
- 5 students across 3 hostels
- 4 common allergens
- 5 food items with category tags
- Realistic mapping data

See [DATABASE.md](doc/DATABASE.md) for detailed schema, queries, and relationships.

---

## 🌐 REST API Endpoints

All endpoints return JSON and support CORS:

| Method | Endpoint | Purpose |
|--------|----------|---------|
| GET | `/api/students` | List all students |
| POST | `/api/students` | Create new student |
| PUT | `/api/students` | Update student |
| DELETE | `/api/students/{id}` | Delete student |
| GET | `/api/queries/food-allergens` | Allergens in food |
| GET | `/api/queries/unsafe-foods` | Unsafe foods for student |
| GET | `/api/queries/safe-foods` | Safe foods for student |
| GET | `/` | Serve web UI page |

**Full API Docs**: See [API.md](doc/API.md)

**Example Query**:
```bash
curl "http://localhost:8080/api/queries/unsafe-foods?studentId=2"
```

---

## 🎨 User Interfaces

### CLI Dashboard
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
```

### Web Dashboard
- **Student Desk Tab**: Manage students (View, Add, Edit, Delete)
- **Allergy Insights Tab**: Query results (3 advanced queries)
- **Real-time Validation**: Form error checking
- **Professional Design**: Responsive, modern UI

---

## 🛠️ Technologies

| Layer | Tech |
|-------|------|
| **Language** | Java 17+ |
| **Database** | MySQL 8.0+ |
| **JDBC Driver** | mysql-connector-j 9.6.0 |
| **Web Server** | JDK HttpServer |
| **Frontend** | Vanilla JavaScript (ES6+) |
| **Styling** | CSS3 + Responsive Design |

---

## 📖 Documentation

| Document | Purpose |
|----------|---------|
| **[SETUP.md](doc/SETUP.md)** | Step-by-step installation & troubleshooting |
| **[ARCHITECTURE.md](doc/ARCHITECTURE.md)** | System design, components, data flow |
| **[DATABASE.md](doc/DATABASE.md)** | Schema design, queries, relationships |
| **[API.md](doc/API.md)** | REST endpoints, examples, error handling |
| **[CONTRIBUTING.md](doc/CONTRIBUTING.md)** | Code style, testing, development workflow |

---

## 🔒 Database Credentials (Default)

```
Host: localhost
Port: 3306
Database: messdb
Username: root
Password: adithi123
```

⚠️ **For Production**: Use environment variables instead of hardcoding.

---

## ✅ Implemented Features

### CRUD Operations
1. ✅ Insert Student
2. ✅ View All Students
3. ✅ Update Student
4. ✅ Delete Student

### Advanced Queries
5. ✅ Find Allergens for Food Item (JOIN query)
6. ✅ Find Unsafe Foods for Student (Complex JOIN)
7. ✅ Find Safe Foods for Student (Subquery)

### Web Features
- ✅ REST API with JSON responses
- ✅ CORS support for cross-origin requests
- ✅ Static file serving (HTML, CSS, JS)
- ✅ Two-tab responsive interface
- ✅ Form validation & error handling
- ✅ Formatted result display (aligned text tables)

---

## 🐛 Troubleshooting

### Common Issues

**Connection Refused**
- Check MySQL is running: `mysql -u root -p`
- Verify credentials in `src/DatabaseConnection.java`

**Access Denied**
- Update password in `DatabaseConnection.java` to match your setup

**JAR Not Found**
- Ensure `mysql-connector-j-9.6.0.jar` is in project root

**Port 8080 In Use**
- Change application port or kill existing process

**Full Troubleshooting**: See [SETUP.md](doc/SETUP.md#troubleshooting)

---

## 📸 Project Status

| Item | Status |
|------|--------|
| Database Schema | ✅ Complete |
| CRUD Operations | ✅ Complete |
| Advanced Queries | ✅ Complete |
| CLI Interface | ✅ Complete |
| Web UI | ✅ Complete |
| REST APIs | ✅ Complete |
| Documentation | ✅ Complete |

See [PROJECT_STATUS.md](PROJECT_STATUS.md) for detailed progress.

---

## 🎓 Educational Value

This project demonstrates:
- ✅ Database design (5 tables, ER relationships)
- ✅ JDBC fundamentals (prepared statements, connections)
- ✅ SQL joins (3+ table queries)
- ✅ Object-oriented design (DAO pattern)
- ✅ REST API design
- ✅ Frontend-backend integration
- ✅ Error handling & user feedback
- ✅ UI/UX principles

**Perfect for**:
- College DBMS projects
- Java learning
- Full-stack demos
- Interview preparation

---

## 🚀 Next Steps

### For Faculty Presentation
1. See [PROJECT_STATUS.md](PROJECT_STATUS.md)
2. See [ARCHITECTURE.md](doc/ARCHITECTURE.md) for system overview
3. Show both CLI and Web UI running

### For Development
1. See [CONTRIBUTING.md](doc/CONTRIBUTING.md) for code style
2. See [API.md](doc/API.md) for adding endpoints
3. Follow git workflow with feature branches

### For Deployment
1. Use environment variables for credentials
2. Add input validation & authentication
3. Deploy with Docker or cloud platform
4. Set up CI/CD pipeline

---

## 📄 License

This project is open source. [Add your license here]

---

## 👤 Author

Created as a beginner-friendly DBMS learning project.

---

## 🤝 Contributing

Contributions welcome! See [CONTRIBUTING.md](doc/CONTRIBUTING.md) for guidelines.

---

## ❓ Support

- **Setup Issues**: Check [SETUP.md](doc/SETUP.md)
- **API Questions**: Check [API.md](doc/API.md)
- **Architecture**: Check [ARCHITECTURE.md](doc/ARCHITECTURE.md)
- **Database**: Check [DATABASE.md](doc/DATABASE.md)

---

## 🎉 Highlights

✨ **Dual Interface**: Use CLI for quick tests or Web UI for professional demo  
🔐 **Data Integrity**: Foreign keys with cascading rules  
📝 **Comprehensive Docs**: Everything documented for easy learning  
🚀 **Production-Ready Code**: Prepared statements, error handling, CORS support  
💡 **Educational**: Great for learning DBMS, Java, SQL, and Full-Stack concepts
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

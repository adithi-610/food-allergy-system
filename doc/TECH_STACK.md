# 🛠️ Technology Stack

**Complete breakdown of all technologies, frameworks, and libraries used in the Food Allergen Management System**

---

## 📊 Technology Stack Overview

```
┌─────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                       │
├──────────────────────┬──────────────────────────────────────┤
│   Backend → CLI      │      Frontend → Web Browser          │
│  ─────────────────   │  ──────────────────────────────     │
│  Java 17+            │  HTML5 + CSS3 + Vanilla JavaScript  │
│  Console I/O         │  Responsive Design, No Frameworks   │
└──────────────────────┴──────────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                   APPLICATION LAYER                         │
├─────────────────────────────────────────────────────────────┤
│           Java ↔ REST API (JDK HttpServer)                  │
│                                                             │
│  Architecture: MVC + DAO Pattern                            │
│  Database Access: JDBC (raw SQL)                            │
└─────────────────────────────────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                   DATABASE LAYER                            │
├─────────────────────────────────────────────────────────────┤
│           MySQL 8.0+ (messdb)                               │
│    5 Tables, Normalized to 3NF, Foreign Keys                │
└─────────────────────────────────────────────────────────────┘
```

---

## 🖥️ Backend Technologies

### Java

| Property | Detail |
|----------|--------|
| **Version** | 17+ (LTS) |
| **Purpose** | Core application language |
| **Use Cases** | CLI app, Web server, Business logic |
| **Installation** | [oracle.com/java](https://www.oracle.com/java/technologies/downloads/) |
| **Notes** | Modern language, excellent for DBMS projects |

**Why Java?**
- ✅ Strong typing & compile-time checking
- ✅ Rich standard library (collections, I/O, networking)
- ✅ Excellent JDBC support for databases
- ✅ Cross-platform (write once, run anywhere)
- ✅ Industry standard for enterprise applications

**Java Features Used:**
- Try-with-resources (automatic resource management)
- Text blocks (multi-line strings)
- Records (immutable data classes)
- Modern string formatting

---

### JDBC (Java Database Connectivity)

| Property | Detail |
|----------|--------|
| **Type** | Database API |
| **Version** | Built into JDK 17+ |
| **Purpose** | Connect Java to databases |
| **Driver** | mysql-connector-j 9.6.0 |
| **Architecture** | Driver Manager pattern |

**JDBC Features Used:**
- ✅ `Connection` - Database connections
- ✅ `PreparedStatement` - Parameterized queries (SQL injection prevention)
- ✅ `ResultSet` - Query results handling
- ✅ Exception handling - SQLException
- ✅ Auto-closing resources (try-with-resources blocks)

**Code Example:**
```java
try (Connection conn = DatabaseConnection.getConnection();
     PreparedStatement pstmt = conn.prepareStatement(sql)) {
    pstmt.setString(1, value);
    try (ResultSet rs = pstmt.executeQuery()) {
        // Process results
    }
}
```

---

### JDK HttpServer

| Property | Detail |
|----------|--------|
| **Name** | com.sun.net.httpserver |
| **Type** | Built-in HTTP Server |
| **Version** | Native to JDK 17+ |
| **Port** | 8080 (configurable) |
| **Frameworks** | None (lightweight) |

**Why JDK HttpServer?**
- ✅ No external dependencies (included in JDK)
- ✅ Lightweight & efficient
- ✅ Good for learning & small projects
- ✅ Supports HTTPS, CORS, custom handlers
- ⚠️ Not recommended for production (no authentication, rate limiting)

**Features Used:**
- `HttpServer.create()` - Server creation
- `HttpExchange` - Request/response handling
- `HttpHandler` - Endpoint logic
- `Headers` - HTTP header management
- CORS support (Access-Control-* headers)

**Code Example:**
```java
HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
server.createContext("/api/students", new StudentsHandler());
server.start();
```

---

## 🗄️ Database Technologies

### MySQL

| Property | Detail |
|----------|--------|
| **Version** | 8.0+ (Recommended: 8.0 LTS) |
| **Type** | Relational Database Management System |
| **Port** | 3306 (default) |
| **Installation** | [dev.mysql.com](https://dev.mysql.com/downloads/mysql/) |
| **Database Name** | `messdb` |

**Why MySQL?**
- ✅ Industry standard relational database
- ✅ Excellent for DBMS learning
- ✅ Free & open source
- ✅ Strong ACID compliance (Innodb)
- ✅ Great MySQL Workbench integration

**MySQL Features Used:**
- `CREATE TABLE` - Table creation
- `PRIMARY KEY` - Unique identifiers
- `FOREIGN KEY` - Referential integrity
- `AUTO_INCREMENT` - Auto-generated IDs
- `UNIQUE` constraints - Duplicate prevention
- `NOT NULL` constraints - Required fields
- `CASCADE` - Automatic cascading deletes/updates

**Database Schema:**
```
5 Tables Total:
├── Student (entity)
├── Allergen (reference)
├── Food_Item (reference)
├── Student_Allergy (junction, many-to-many)
└── Food_Allergen (junction, many-to-many)
```

---

### SQL (Structured Query Language)

| Property | Detail |
|----------|--------|
| **Type** | Database query language |
| **Standard** | ANSI SQL (MySQL dialect) |
| **Complexity** | Basic CRUD to Advanced JOINs |

**SQL Queries Used:**
1. **Simple CRUD**
   ```sql
   SELECT * FROM Student;
   INSERT INTO Student (name, hostel, contact) VALUES (?, ?, ?);
   UPDATE Student SET name = ? WHERE student_id = ?;
   DELETE FROM Student WHERE student_id = ?;
   ```

2. **Multi-table JOINs**
   ```sql
   SELECT f.food_name, a.allergen_name
   FROM Food_Item f
   JOIN Food_Allergen fa ON f.food_id = fa.food_id
   JOIN Allergen a ON fa.allergen_id = a.allergen_id;
   ```

3. **Subqueries**
   ```sql
   SELECT f.food_name
   FROM Food_Item f
   WHERE f.food_id NOT IN (
       SELECT fa.food_id FROM Food_Allergen fa ...
   );
   ```

---

## 🎨 Frontend Technologies

### HTML5

| Property | Detail |
|----------|--------|
| **Type** | Markup language |
| **Version** | HTML5 (latest standard) |
| **Features** | Semantic elements, meta tags, forms |
| **Doctype** | `<!DOCTYPE html>` |

**HTML5 Features Used:**
- ✅ Semantic elements: `<main>`, `<section>`, `<article>`, `<nav>`
- ✅ Meta viewport for responsive design
- ✅ Template element (`<template>`) for row cloning
- ✅ Form elements: `<input>`, `<form>`, `<label>`
- ✅ Data attributes: `data-tab`, `data-id`
- ✅ Accessibility attributes: `aria-hidden`

**Structure:**
```html
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta viewport>
  <title>MessGuard Control Panel</title>
</head>
<body>
  <header>, <main>, <template>
</body>
</html>
```

---

### CSS3

| Property | Detail |
|----------|--------|
| **Type** | Styling language |
| **Framework** | None (vanilla CSS, Tailwind-inspired) |
| **Responsive** | Media queries for mobile/tablet/desktop |
| **Features** | Grid, Flexbox, Animations, Gradients |

**CSS3 Features Used:**
- ✅ **CSS Grid** - Multi-column layouts
- ✅ **Flexbox** - Flexible component layout
- ✅ **CSS Variables** (Custom Properties) - Theming
- ✅ **Media Queries** - Responsive breakpoints (960px, 680px)
- ✅ **Gradients** - Linear & radial gradients for backgrounds
- ✅ **Animations** - `fadeUp`, `drift` keyframe animations
- ✅ **Backdrop Filter** - Glassmorphism effects (blur)
- ✅ **Box Shadow** - Depth and elevation
- ✅ **Transitions** - Smooth state changes

**Design System:**
```css
:root {
  --primary: #0f766e;    /* Teal */
  --accent: #b45309;     /* Amber */
  --danger: #b91c1c;     /* Red */
  --success: #15803d;    /* Green */
}
```

---

### JavaScript (Vanilla ES6+)

| Property | Detail |
|----------|--------|
| **Type** | Client-side scripting language |
| **Framework** | None (vanilla JavaScript) |
| **Standard** | ECMAScript 2020+ (ES11+) |
| **Runtime** | Web browser (Chrome, Firefox, Safari, Edge) |

**JavaScript Features Used:**
- ✅ **Fetch API** - HTTP requests to REST API
- ✅ **Async/Await** - Asynchronous operation handling
- ✅ **Arrow Functions** - Modern syntax
- ✅ **Template Literals** - String interpolation
- ✅ **Destructuring** - Object/array unpacking
- ✅ **Spread Operator** - Array/object spreading
- ✅ **DOM Manipulation** - querySelector, textContent, innerHTML
- ✅ **Event Listeners** - Click, submit, change events
- ✅ **Array Methods** - map, filter, forEach
- ✅ **Object Methods** - Object.keys, JSON.stringify

**Code Examples:**
```javascript
// Fetch API
const response = await fetch('/api/students');
const data = await response.json();

// DOM Manipulation
document.getElementById('studentsBody').innerHTML = '';

// Event Handling
refs.studentForm.addEventListener('submit', saveStudent);

// Array Processing
state.students.forEach(student => {
    // Process each student
});
```

---

### Google Fonts

| Property | Detail |
|----------|--------|
| **Service** | Web font CDN |
| **Fonts** | DM Sans, Space Grotesk |
| **URL** | [fonts.googleapis.com](https://fonts.googleapis.com) |
| **Purpose** | Professional typography |

**Fonts Used:**
- `DM Sans` (400, 500, 700) - Body text, excellent readability
- `Space Grotesk` (400, 500, 700) - Headings, geometric sans-serif

---

## 🔗 External Libraries & Dependencies

### MySQL Connector/J

| Property | Detail |
|----------|--------|
| **Name** | mysql-connector-j |
| **Version** | 9.6.0 |
| **File** | `mysql-connector-j-9.6.0.jar` |
| **Type** | JDBC Driver |
| **Size** | ~2.3 MB |
| **Location** | Project root (included) |
| **License** | GPL/Commercial |

**Download Source:**
```
https://dev.mysql.com/downloads/connector/j/
```

**Usage in Classpath:**
```bash
javac -cp ".:mysql-connector-j-9.6.0.jar" src/*.java
java -cp ".:src:mysql-connector-j-9.6.0.jar" Main
```

**Why This Version?**
- ✅ Latest stable version
- ✅ Java 17+ compatibility
- ✅ Excellent performance
- ✅ SSL/TLS support

---

## 📦 Project Dependencies Map

### Compile-Time Dependencies
```
├── JDK 17+ (Java language)
│   ├── java.base (core)
│   ├── java.sql (JDBC interface)
│   ├── java.net (HttpServer)
│   └── java.nio (file I/O)
└── mysql-connector-j-9.6.0.jar (JDBC implementation)
```

### Runtime Dependencies
```
├── MySQL 8.0+ (database server)
├── JDK 17+ (Java runtime)
└── Web browser (for web UI)
```

### No External Frameworks
```
❌ NOT used:
  - Spring / Spring Boot
  - Hibernate / JPA
  - Servlet containers (Tomcat, Jetty)
  - Frontend frameworks (React, Vue, Angular)
  - Build tools (Maven, Gradle)
```

---

## 🔄 Development Workflow Technologies

### Version Control

| Technology | Details |
|-----------|---------|
| **Git** | Version control system |
| **Repository** | GitHub (ready to push) |
| **.gitignore** | Configured (included) |
| **Workflow** | Feature branches, commits |

---

### Build & Compilation

| Technology | Details |
|-----------|---------|
| **Compiler** | `javac` (JDK native) |
| **Command** | `javac -cp path src/*.java` |
| **Output** | `.class` files (excluded from Git) |
| **Notes** | No build tool (Maven/Gradle) needed |

---

### Database Tools

| Technology | Purpose |
|-----------|---------|
| **MySQL Workbench** | Visual DB management (optional) |
| **MySQL CLI** | Command-line database interaction |
| **SQL Scripts** | `sql/schema.sql` for schema |

---

### Code Editors & IDEs

**Supported:**
- ✅ VS Code (with Java extensions)
- ✅ IntelliJ IDEA (Community Edition)
- ✅ Eclipse
- ✅ NetBeans
- ✅ Any text editor + terminal

**No IDE required** - can use any text editor + command line

---

## 📊 Dependency Version Summary

| Dependency | Version | Status | Notes |
|-----------|---------|--------|-------|
| **Java** | 17+ | ✅ Required | LTS version recommended |
| **MySQL** | 8.0+ | ✅ Required | For database |
| **MySQL Connector/J** | 9.6.0 | ✅ Included | In project folder |
| **Git** | Any | ⚠️ Optional | For version control |
| **MySQL Workbench** | Any | ⚠️ Optional | For DB management |
| **VS Code** | Latest | ⚠️ Optional | For editing |

---

## 🎯 Technology Selection Rationale

### Why No Frameworks?
1. **Educational Value** - Learn fundamentals deeply
2. **Lightweight** - No bloat, understand every line
3. **Learning Curve** - Easier for beginners
4. **Performance** - Direct control, minimal overhead

### Why This Stack?
| Component | Reason |
|-----------|--------|
| **Java** | Industry standard, educational, strong typing |
| **JDBC** | Direct DB control, learn SQL deeply |
| **JDK HttpServer** | Built-in, lightweight, no dependencies |
| **MySQL** | Standard DBMS, great for learning |
| **Vanilla JS** | No dependencies, full control |
| **HTML/CSS** | Open standards, semantic markup |

---

## 🚀 Upgrade Paths (For Future)

### To Add Authentication
```
Current: No auth
Future: JWT + Spring Security
```

### To Scale Database
```
Current: Single MySQL instance
Future: Master-slave replication, sharding
```

### To Modernize Frontend
```
Current: Vanilla JS + HTML
Future: React / Vue / Angular + TypeScript
```

### To Professionalize Backend
```
Current: JDK HttpServer
Future: Spring Boot / Quarkus / Micronaut
```

### To Add Caching
```
Current: No caching
Future: Redis / Memcached
```

---

## 📋 Complete Technology Checklist

| Layer | Tech | Version | Included | Required |
|-------|------|---------|----------|----------|
| **Language** | Java | 17+ | ❌ | ✅ |
| **Database** | MySQL | 8.0+ | ❌ | ✅ |
| **JDBC Driver** | mysql-connector-j | 9.6.0 | ✅ | ✅ |
| **Web Server** | JDK HttpServer | Built-in | ✅ | ✅ |
| **Frontend** | HTML5 + CSS3 + JS | ES6+ | ✅ | ✅ |
| **Fonts** | Google Fonts | Latest | ✅ (CDN) | ⚠️ |
| **Version Control** | Git | Any | ❌ | ⚠️ |
| **IDE** | VS Code / IntelliJ | Latest | ❌ | ⚠️ |

---

## 💡 Key Technical Decisions

### 1. No ORM (Hibernate/JPA)
**Rationale**: Learn raw SQL and JDBC deeply
**Trade-off**: More code, but better understanding

### 2. No Web Framework (Spring Boot)
**Rationale**: Understand HTTP mechanics
**Trade-off**: More manual routing, but educational

### 3. No Frontend Framework
**Rationale**: Vanilla JavaScript skills
**Trade-off**: No reusable components, but full control

### 4. DAO Pattern
**Rationale**: Clean separation of concerns
**Benefit**: Easy to test, modify, extend

### 5. Prepared Statements Everywhere
**Rationale**: SQL injection prevention
**Benefit**: Secure by default, good practice

---

## 🔐 Security Technology Notes

**Current Implementation:**
- ✅ Prepared statements (SQL injection prevention)
- ✅ JDBC connection management
- ❌ No authentication layer
- ❌ No encryption
- ❌ Credentials hardcoded (for demo)

**For Production:**
1. Add security framework (Spring Security)
2. Use environment variables for credentials
3. Add HTTPS/TLS
4. Implement OAuth2 or JWT
5. Add input validation framework
6. Use password manager (Vault/AWS Secrets)

---

## 📚 Learning Resources by Technology

| Technology | Resource |
|-----------|----------|
| **Java** | [Oracle Java Tutorials](https://docs.oracle.com/javase/tutorial/) |
| **JDBC** | [JDBC API Documentation](https://docs.oracle.com/javase/8/docs/technotes/guides/jdbc/) |
| **MySQL** | [MySQL Official Docs](https://dev.mysql.com/doc/) |
| **SQL** | [SQL Tutorial](https://www.w3schools.com/sql/) |
| **HTML5** | [MDN Web Docs](https://developer.mozilla.org/en-US/docs/Web/HTML) |
| **CSS3** | [MDN Web Docs](https://developer.mozilla.org/en-US/docs/Web/CSS) |
| **JavaScript** | [MDN Web Docs](https://developer.mozilla.org/en-US/docs/Web/JavaScript) |
| **Git** | [Git Book](https://git-scm.com/book/en/v2) |

---

## ✅ Verification Checklist

- ✅ Java 17+ installed: `java -version`
- ✅ MySQL running: `mysql -u root -p`
- ✅ JDBC JAR present: `ls mysql-connector-j-9.6.0.jar`
- ✅ Browser supports ES6+: All modern browsers
- ✅ All sources compile: `javac -cp ".:mysql-connector-j-9.6.0.jar" src/*.java`

---

## 🎓 Educational Coverage

This tech stack covers:

| Topic | Covered |
|-------|---------|
| **Database Design** | ✅ MySQL schema design |
| **SQL** | ✅ CRUD + JOINs + Subqueries |
| **JDBC** | ✅ Connections, statements, result sets |
| **Java OOP** | ✅ Classes, inheritance, patterns |
| **Web Development** | ✅ HTTP, REST, APIs |
| **Frontend** | ✅ HTML, CSS, JavaScript |
| **Architecture** | ✅ MVC, DAO patterns |
| **Clean Code** | ✅ Naming, organization, comments |

---

## 🎯 Summary

**This is a deliberately simple, educational tech stack:**

| Aspect | Approach |
|--------|----------|
| **Philosophy** | "Do more with less" |
| **Goal** | Learning, not production |
| **Complexity** | Low (befitting educational needs) |
| **Dependencies** | Minimal (only JDBC driver) |
| **Portability** | High (Java portability) |
| **Scalability** | Moderate (suitable for learning scale) |

**Perfect for understanding fundamentals without framework overhead.** 🎓


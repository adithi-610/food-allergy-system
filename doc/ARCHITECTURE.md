# System Architecture

## Overview

The **Food Allergen Management System** is a dual-interface platform that allows students and staff to manage allergen information for a college mess (dining facility). It supports both a **Console-based CLI** and a **Web-based UI**, sharing the same core database and business logic.

## System Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                    Presentation Layer                           │
├──────────────────────────┬──────────────────────────────────────┤
│     CLI Interface        │      Web Interface (SPA)             │
│    (Main.java)           │   (HTML/CSS/JavaScript)             │
│    - Menu-driven         │   - Tab-based dashboard             │
│    - Text-based I/O      │   - Real-time form validation      │
└──────────────────────────┴──────────────────────────────────────┘
                           │
                           │ Invokes
                           ▼
┌─────────────────────────────────────────────────────────────────┐
│                   Application Layer (Java)                       │
├──────────────────────┬─────────────────┬─────────────────────────┤
│   Business Logic     │   Data Access   │   Web Server            │
│ ─────────────────    │ ──────────      │ ──────────             │
│ StudentDAO           │ StudentDAO      │ WebServerApp.java      │
│ AllergyQueryService  │ (CRUD)          │ - REST API endpoints   │
│                      │                 │ - Static file serving  │
│                      │                 │ - CORS handling        │
└──────────────────────┴─────────────────┴─────────────────────────┘
                           │
                           │ Uses
                           ▼
┌─────────────────────────────────────────────────────────────────┐
│              Database Access Layer (JDBC)                        │
├─────────────────────────────────────────────────────────────────┤
│              DatabaseConnection.java                             │
│         (Connection pooling via DriverManager)                   │
└─────────────────────────────────────────────────────────────────┘
                           │
                           │ Connects to
                           ▼
┌─────────────────────────────────────────────────────────────────┐
│                    MySQL Database (messdb)                       │
├────────────────────────────────────────────────────────────────┤
│  Schema: 5 Tables (Student, Allergen, Food_Item, Mappings)    │
└─────────────────────────────────────────────────────────────────┘
```

## Component Breakdown

### 1. **CLI Application (Main.java)**
- **Purpose**: Provides a console-based menu interface for end users
- **Responsibilities**:
  - Display main menu and handle user input
  - Route user choices to appropriate service classes
  - Format and display results in the console
- **Interaction**:
  - Calls `StudentDAO` for CRUD operations
  - Calls `AllergyQueryService` for complex queries
  - Uses `DatabaseConnection` implicitly through DAOs

### 2. **Web Server (WebServerApp.java)**
- **Purpose**: Serves REST APIs and static web assets
- **Built with**: JDK's built-in `com.sun.net.httpserver` (no external frameworks)
- **Responsibilities**:
  - HTTP request routing
  - JSON serialization/deserialization
  - CORS header management
  - Static file serving (HTML, CSS, JS)
  - Request body parsing and validation
- **Endpoints**:
  - **CRUD**: `/api/students` (GET, POST, PUT, DELETE)
  - **Queries**: `/api/queries/*` (GET with query parameters)
  - **Static**: `/assets/*`, `/` (index.html)

### 3. **Data Access Layer (DAO Pattern)**
- **StudentDAO.java**:
  - Handles all CRUD operations on the Student table
  - Prepared statements for SQL injection prevention
  - Exception handling and user feedback
- **AllergyQueryService.java**:
  - Complex JOIN queries
  - Business logic for allergen matching
  - Results formatting

### 4. **Database Connection (DatabaseConnection.java)**
- **Purpose**: Centralized JDBC connection management
- **Pattern**: Utility class with static method
- **Configuration**:
  - URL: `jdbc:mysql://localhost:3306/messdb`
  - User: `root`
  - Password: `adithi123` (hardcoded for demo; use env vars in production)

### 5. **Frontend (Web Assets)**
- **index.html**: Main HTML structure with two tabs
  - Student Desk (CRUD operations)
  - Allergy Insights (Query results)
- **app.js**: Client-side logic
  - API communication via Fetch API
  - DOM manipulation
  - Form validation
  - Result formatting (aligned text tables)
- **styles.css**: Professional UI styling
  - Tailwind-inspired design
  - Responsive layouts
  - Animation effects

## Data Flow

### CLI Flow: Insert Student
```
User Input (Main.java)
    ↓
Parse Input
    ↓
Create Student Object
    ↓
studentDAO.insertStudent(student)
    ↓
DatabaseConnection.getConnection()
    ↓
Execute SQL INSERT
    ↓
Display Success/Error Message
```

### Web Flow: Query Allergens
```
User enters food name in Web UI
    ↓
Click "Run" button
    ↓
JavaScript: fetch('/api/queries/food-allergens?foodName=...')
    ↓
WebServerApp receives HTTP GET request
    ↓
Parse query parameter
    ↓
Execute SQL JOIN query via DatabaseConnection
    ↓
Format results as JSON array
    ↓
Send HTTP 200 response with JSON
    ↓
JavaScript: Parse JSON and format as aligned text
    ↓
Display in <pre> element on page
```

## Design Patterns

| Pattern | Implementation | Purpose |
|---------|----------------|---------|
| **DAO** | StudentDAO, AllergyQueryService | Abstraction of data access logic |
| **Singleton-like** | DatabaseConnection | Centralized connection management |
| **MVC** | Main (Controller), DAO (Model), Console (View) | Separation of concerns in CLI |
| **REST** | WebServerApp handlers | Standard HTTP API design |
| **Template Method** | Handler classes in WebServerApp | Common request->response pattern |

## Technology Stack

| Layer | Technology | Version |
|-------|-----------|---------|
| Backend Language | Java | 17+ |
| Database | MySQL | 8.0+ |
| JDBC Driver | mysql-connector-j | 9.6.0 |
| Web Server | JDK HttpServer | Built-in |
| Frontend | Vanilla JavaScript | ES6+ |
| Styling | CSS3 | Custom + responsive design |

## Scalability & Extension Points

1. **Database**: Scale MySQL with indexing on foreign keys and frequently queried columns
2. **API**: Add caching layer for frequently run queries
3. **Authentication**: Implement JWT-based auth in WebServerApp handlers
4. **Validation**: Add input validation middleware before database operations
5. **Logging**: Integrate structured logging (Log4j, SLF4J) for debugging
6. **Testing**: Add unit tests for DAO and service classes

## Security Considerations

⚠️ **Current Implementation** (Demo/Educational Purpose):
- Credentials hardcoded
- No input validation
- No authentication/authorization
- No SQL injection prevention at Web layer (relies on JDBC prepared statements)

✅ **For Production**:
- Store credentials in environment variables
- Implement comprehensive input validation
- Add role-based access control (RBAC)
- Use HTTPS
- Enable SQL query auditing

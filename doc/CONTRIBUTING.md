# Contributing Guide

## Code Style & Conventions

### Java Code Style

1. **Naming Conventions**:
   - Classes: `PascalCase` (e.g., `StudentDAO`, `DatabaseConnection`)
   - Methods: `camelCase` (e.g., `insertStudent`, `viewAllStudents`)
   - Variables: `camelCase` (e.g., `studentId`, `foodName`)
   - Constants: `UPPER_SNAKE_CASE` (e.g., `DB_URL`, `DEFAULT_PORT`)

2. **Indentation**:
   - Use **4 spaces** per indentation level
   - Never use tabs

3. **Comments**:
   - Add comments for complex logic
   - Use JavaDoc style for public methods:
     ```java
     /**
      * Inserts a new student record into the database.
      * @param student The student object to insert
      */
     public void insertStudent(Student student) { ... }
     ```

4. **Line Length**:
   - Keep lines under 100 characters when possible
   - Break long method calls across multiple lines

### JavaScript Code Style

1. **Naming**:
   - Functions: `camelCase` (e.g., `runFoodAllergens()`, `formatUnsafeFoods()`)
   - Variables: `camelCase` (e.g., `foodName`, `studentData`)
   - Constants: `UPPER_SNAKE_CASE`

2. **Formatting**:
   - Use 2 spaces for indentation
   - Use semicolons at end of statements
   - Use single quotes for strings where possible

3. **Comments**:
   - Use `//` for single-line comments
   - Use `/* */` for multi-line or function documentation

### SQL Style

1. **Formatting**:
   - Keywords: UPPERCASE (SELECT, FROM, WHERE, JOIN)
   - Table/Column names: lowercase_with_underscores
   - Indent subqueries

2. **Example**:
   ```sql
   SELECT f.food_name, a.allergen_name
   FROM Food_Item f
   JOIN Food_Allergen fa ON f.food_id = fa.food_id
   JOIN Allergen a ON fa.allergen_id = a.allergen_id
   WHERE f.food_name = ?
   ORDER BY a.allergen_name;
   ```

---

## Development Workflow

### 1. Create a Feature Branch

```bash
git checkout -b feature/your-feature-name
```

**Branch naming conventions**:
- `feature/add-search` (new feature)
- `bugfix/connection-error` (bug fix)
- `docs/update-readme` (documentation)
- `refactor/dao-optimization` (code refactoring)

### 2. Make Your Changes

- Keep commits small and focused
- Write clear commit messages:
  ```bash
  git commit -m "Add pagination to student list endpoint"
  ```

- Test your changes before committing

### 3. Push & Create Pull Request

```bash
git push origin feature/your-feature-name
```

Create a PR on GitHub with:
- Clear title
- Description of changes
- Any related issues
- Screenshots/demo if applicable

---

## Adding New Features

### Adding a Database Table

1. **Create table definition** in `sql/schema.sql`
2. **Update `DATABASE.md`** with new schema documentation
3. **Create DAO class** for data access (e.g., `StudentDAO.java`)
4. **Test with SQL script**:
   ```bash
   mysql -u root -p messdb < sql/schema.sql
   ```

### Adding a REST API Endpoint

1. **Create handler class** in `WebServerApp.java`:
   ```java
   private static class NewHandler implements HttpHandler {
       @Override
       public void handle(HttpExchange exchange) throws IOException {
           // Implementation
       }
   }
   ```

2. **Register endpoint** in `main()` method:
   ```java
   server.createContext("/api/new-endpoint", new NewHandler());
   ```

3. **Document in `doc/API.md`**:
   - Endpoint URL
   - HTTP method
   - Parameters
   - Request/response examples
   - Error cases

4. **Update web UI** if needed in `web/assets/app.js`

### Adding a CLI Menu Option

1. **Add case** in `Main.java` switch statement:
   ```java
   case 9 -> {
       System.out.print("Enter search term: ");
       String term = scanner.nextLine();
       searchResults(term);
   }
   ```

2. **Implement method**:
   ```java
   private static void searchResults(String term) {
       // Implementation
   }
   ```

3. **Update menu** in `printMenu()` method

4. **Document** in README.md

---

## Testing Guidelines

### Manual Testing Checklist

Before submitting, test:

- [ ] **CLI Application**:
  - [ ] All menu options work
  - [ ] Input validation (empty fields, invalid numbers)
  - [ ] Error handling (invalid student ID, missing data)
  - [ ] Output formatting is clear

- [ ] **Web Application**:
  - [ ] All tabs function (Student Desk, Allergy Insights)
  - [ ] Form validation works
  - [ ] CRUD operations complete successfully
  - [ ] Query results display correctly
  - [ ] Responsive design on mobile/tablet

- [ ] **Database**:
  - [ ] New data persists after app restart
  - [ ] Referential integrity maintained
  - [ ] No duplicate data

### Unit Testing (Future)

```java
// Example test (using JUnit)
import org.junit.Test;
import static org.junit.Assert.*;

public class StudentDAOTest {
    @Test
    public void testInsertStudent() {
        Student student = new Student("Test", "A", "1234567890");
        studentDAO.insertStudent(student);
        // Assert that student was inserted
    }
}
```

---

## Documentation Standards

### Updating Documentation

1. **README.md**: Update for user-facing changes
2. **API.md**: Update for endpoint changes
3. **ARCHITECTURE.md**: Update for structural changes
4. **DATABASE.md**: Update for schema changes
5. **SETUP.md**: Update for installation changes

### Writing Documentation

- Use clear, simple language
- Include examples where possible
- Add diagrams for complex concepts
- Keep documentation aligned with code

---

## Code Review Checklist

When reviewing code, ensure:

- [ ] **Style**: Follows conventions above
- [ ] **Functionality**: Feature works as intended
- [ ] **Performance**: No unnecessary database calls or loops
- [ ] **Security**: No SQL injection, hardcoded passwords, etc.
- [ ] **Comments**: Complex logic is explained
- [ ] **Testing**: Changes are tested
- [ ] **Documentation**: Changes are documented

---

## Performance Optimization Tips

### Database Queries

1. **Use prepared statements** (already done):
   ```java
   PreparedStatement pstmt = conn.prepareStatement(sql);
   pstmt.setString(1, value);  // Prevents SQL injection
   ```

2. **Create indexes** on frequently searched columns:
   ```sql
   CREATE INDEX idx_food_name ON Food_Item(food_name);
   ```

3. **Avoid N+1 queries**: Fetch related data in one query using JOIN

### Java Code

1. **Reuse connections** (done in DAO):
   ```java
   try (Connection conn = DatabaseConnection.getConnection()) {
       // Use connection
   }  // Auto-closes
   ```

2. **Minimize object creation** in loops
3. **Use appropriate data structures** (ArrayList vs LinkedList)

### Web Frontend

1. **Minimize DOM manipulation**: Cache references
2. **Debounce input handlers** for rapid events
3. **Lazy load images** if adding media

---

## Commit Message Guidelines

Follow this format:

```
<type>: <subject>

<body>

<footer>
```

**Types**:
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation
- `style`: Code style (formatting, missing semicolons)
- `refactor`: Code refactoring
- `perf`: Performance improvement
- `test`: Adding tests

**Example**:
```
feat: add search functionality to student list

- Implement full-text search on student names
- Add search input to Student Desk tab
- Update API with /api/students/search endpoint

Fixes #42
```

---

## Common Issues & Solutions

### Issue: JAR file not recognized
**Solution**: Ensure `mysql-connector-j-9.6.0.jar` is in project root

### Issue: Compilation errors
**Solution**:
```bash
# Clean compiled files
find src -name "*.class" -delete

# Recompile
javac -cp ".:mysql-connector-j-9.6.0.jar" src/*.java
```

### Issue: Changes not reflected in running app
**Solution**: Stop the application, recompile, and restart

---

## Future Enhancement Ideas

1. **Authentication**: Add login/logout functionality
2. **Caching**: Implement student list caching
3. **Reporting**: Generate allergen reports by hostel
4. **Mobile App**: React Native or Flutter app
5. **Analytics**: Track most common allergens
6. **Notifications**: Alert students about menu items
7. **Deployment**: Docker containerization
8. **Testing**: Unit and integration tests

---

## Getting Help

- Check [README.md](../README.md) for overview
- Check [SETUP.md](SETUP.md) for installation help
- Check [ARCHITECTURE.md](ARCHITECTURE.md) for design questions
- Check [API.md](API.md) for endpoint details

---

## License

This project is open source. Add your appropriate license here.

---

## Questions?

Open an issue on GitHub or contact the maintainers.

Happy coding! 🚀

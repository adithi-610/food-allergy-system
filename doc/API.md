# REST API Documentation

## Base URL

```
http://localhost:8080
```

## API Endpoints

### Student Management

#### 1. Get All Students

**Endpoint**: `GET /api/students`

**Description**: Retrieves a list of all students in the database.

**Request**:
```bash
curl -X GET http://localhost:8080/api/students
```

**Response** (200 OK):
```json
[
  {
    "studentId": 1,
    "name": "Alice Smith",
    "hostel": "Hostel A",
    "contact": "9876543210"
  },
  {
    "studentId": 2,
    "name": "Bob Johnson",
    "hostel": "Hostel B",
    "contact": "8765432109"
  }
]
```

**Error Response** (500):
```json
{
  "error": "Connection refused or database error"
}
```

---

#### 2. Create a New Student

**Endpoint**: `POST /api/students`

**Description**: Inserts a new student record into the database.

**Request**:
```bash
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Fiona Green",
    "hostel": "Hostel D",
    "contact": "4321098765"
  }'
```

**Request Body**:
```json
{
  "name": "Fiona Green",
  "hostel": "Hostel D",
  "contact": "4321098765"
}
```

**Response** (201 Created):
```json
{
  "message": "Student created",
  "studentId": 6
}
```

**Error Response** (400):
```json
{
  "error": "name, hostel, contact are required"
}
```

---

#### 3. Update a Student

**Endpoint**: `PUT /api/students`

**Description**: Updates an existing student's information.

**Request**:
```bash
curl -X PUT http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{
    "studentId": 1,
    "name": "Alice Smith Updated",
    "hostel": "Hostel B",
    "contact": "9999999999"
  }'
```

**Request Body**:
```json
{
  "studentId": 1,
  "name": "Alice Smith Updated",
  "hostel": "Hostel B",
  "contact": "9999999999"
}
```

**Response** (200 OK):
```json
{
  "message": "Student updated"
}
```

**Error Response** (404):
```json
{
  "error": "Student not found"
}
```

---

#### 4. Delete a Student

**Endpoint**: `DELETE /api/students/{studentId}`

**Description**: Deletes a student record by ID.

**Request**:
```bash
curl -X DELETE http://localhost:8080/api/students/1
```

**Response** (200 OK):
```json
{
  "message": "Student deleted"
}
```

**Error Response** (404):
```json
{
  "error": "Student not found"
}
```

---

### Allergy Queries

#### 5. Get Allergens in a Food

**Endpoint**: `GET /api/queries/food-allergens`

**Description**: Retrieves all allergens contained in a specific food item.

**Query Parameters**:
| Parameter | Type | Required | Example |
|-----------|------|----------|---------|
| `foodName` | string | Yes | `Mac and Cheese` |

**Request**:
```bash
curl -X GET "http://localhost:8080/api/queries/food-allergens?foodName=Mac%20and%20Cheese"
```

**Response** (200 OK):
```json
[
  {
    "foodName": "Mac and Cheese",
    "allergenName": "Dairy"
  },
  {
    "foodName": "Mac and Cheese",
    "allergenName": "Gluten"
  }
]
```

**Error Response** (400):
```json
{
  "error": "foodName query parameter is required"
}
```

---

#### 6. Get Unsafe Foods for a Student

**Endpoint**: `GET /api/queries/unsafe-foods`

**Description**: Returns all foods that contain allergens the student is allergic to.

**Query Parameters**:
| Parameter | Type | Required | Example |
|-----------|------|----------|---------|
| `studentId` | integer | Yes | `2` |

**Request**:
```bash
curl -X GET "http://localhost:8080/api/queries/unsafe-foods?studentId=2"
```

**Response** (200 OK):
```json
[
  {
    "studentName": "Bob Johnson",
    "foodName": "Mac and Cheese",
    "allergenName": "Dairy"
  },
  {
    "studentName": "Bob Johnson",
    "foodName": "Mac and Cheese",
    "allergenName": "Gluten"
  },
  {
    "studentName": "Bob Johnson",
    "foodName": "Peanut Butter Sandwich",
    "allergenName": "Gluten"
  }
]
```

**Error Response** (400):
```json
{
  "error": "studentId query parameter is required"
}
```

---

#### 7. Get Safe Foods for a Student

**Endpoint**: `GET /api/queries/safe-foods`

**Description**: Returns all foods that do NOT contain any of the student's allergens.

**Query Parameters**:
| Parameter | Type | Required | Example |
|-----------|------|----------|---------|
| `studentId` | integer | Yes | `2` |

**Request**:
```bash
curl -X GET "http://localhost:8080/api/queries/safe-foods?studentId=2"
```

**Response** (200 OK):
```json
[
  {
    "foodName": "Grilled Chicken Salad",
    "category": "Lunch"
  },
  {
    "foodName": "Shrimp Fried Rice",
    "category": "Dinner"
  },
  {
    "foodName": "Vegan Scramble",
    "category": "Breakfast"
  }
]
```

**Error Response** (400):
```json
{
  "error": "studentId query parameter is required"
}
```

---

## HTTP Status Codes

| Code | Meaning | Common Cause |
|------|---------|-------------|
| 200 | OK | Successful GET, PUT, DELETE |
| 201 | Created | Successful POST |
| 204 | No Content | Successful CORS preflight |
| 400 | Bad Request | Missing/invalid parameters |
| 404 | Not Found | Resource doesn't exist |
| 405 | Method Not Allowed | Wrong HTTP method for endpoint |
| 500 | Internal Server Error | Database or server error |

---

## CORS & Preflight Requests

All endpoints support **CORS** (Cross-Origin Resource Sharing).

**Automatic handling**:
- `Origin` header is set to `*` (any origin)
- `Access-Control-Allow-Methods`: `GET,POST,PUT,DELETE,OPTIONS`
- `Access-Control-Allow-Headers`: `Content-Type`

**Preflight Request**:
```bash
curl -X OPTIONS http://localhost:8080/api/students \
  -H "Access-Control-Request-Method: POST"
```

**Response**:
```
HTTP/1.1 204 No Content
Access-Control-Allow-Origin: *
Access-Control-Allow-Methods: GET,POST,PUT,DELETE,OPTIONS
Access-Control-Allow-Headers: Content-Type
```

---

## Content Type & Encoding

All requests and responses use:
- **Content-Type**: `application/json; charset=UTF-8`
- **Encoding**: UTF-8

---

## Authentication

⚠️ **Current Implementation**: None (public access)

For production, implement:
- JWT-based authentication
- API key validation
- Role-based access control (RBAC)

---

## Rate Limiting

⚠️ **Current Implementation**: None

For production, consider:
- Requests per minute per IP
- Exponential backoff for failed requests

---

## Error Handling

All error responses follow this format:

```json
{
  "error": "Human-readable error message"
}
```

**Examples**:
```json
{ "error": "studentId query parameter is required" }
{ "error": "Student not found" }
{ "error": "name, hostel, contact are required" }
```

---

## Examples with JavaScript Fetch API

### Get all students
```javascript
fetch('http://localhost:8080/api/students')
  .then(res => res.json())
  .then(data => console.log(data))
  .catch(err => console.error(err));
```

### Create a student
```javascript
fetch('http://localhost:8080/api/students', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    name: 'John Doe',
    hostel: 'Hostel A',
    contact: '1234567890'
  })
})
  .then(res => res.json())
  .then(data => console.log(data))
  .catch(err => console.error(err));
```

### Query unsafe foods
```javascript
fetch('http://localhost:8080/api/queries/unsafe-foods?studentId=1')
  .then(res => res.json())
  .then(data => console.log(data))
  .catch(err => console.error(err));
```

---

## Performance Notes

- **GET /api/students**: O(n) where n = number of students
- **GET /api/queries/*** : Join queries; consider indexing on food_name after 10k+ records
- **POST/PUT/DELETE**: Small overhead for transaction commit

---

## Future Enhancements

1. Add pagination: `?page=1&limit=20`
2. Add filtering: `?hostel=A&name=Alice`
3. Add sorting: `?sort=name&order=asc`
4. Add caching headers for GET requests
5. Implement batch operations

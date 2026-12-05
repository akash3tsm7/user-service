# user-service

Spring Boot microservice that owns user data. It was extracted from the original `LoanApplication` monolith, and `loan-application` calls it over REST.

- **Port:** 8081
- **Database:** MySQL, `user_service_db`
- **Stack:** Java 25, Spring Boot 4.2.0, Spring Web MVC, Spring Data JPA (Hibernate), Bean Validation, MySQL

## Package layout

```
com.akash.user_service
├── controller   UserController
├── dto          UserRequestDTO, UserResponseDTO, UserProfile, ErrorResponse
├── entity       User
├── exception    UserNotFoundException, EmailAlreadyExistsException, GlobalExceptionHandler
├── repository   UserRepository
└── service      UserService (interface)
    └── impl     UserServiceImpl
```

## Run locally

**1. Create the database and user**

```sql
CREATE DATABASE user_service_db;
CREATE USER 'user_service_app'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON user_service_db.* TO 'user_service_app'@'localhost';
```

**2. Set the DB password**

```bash
# macOS / Linux
export USER_DB_PASSWORD=your_password
# Windows PowerShell
$env:USER_DB_PASSWORD="your_password"
```

**3. Start**

```bash
./mvnw spring-boot:run
```

Tables are created automatically (`spring.jpa.hibernate.ddl-auto=update`). Start this service **before** `loan-application`.

## API

Base path: `/api/users`

| Method | Path | Description | Success |
|---|---|---|---|
| POST | `/api/users` | Create a user | 201 |
| GET | `/api/users/{id}` | Get a user by id | 200 |
| GET | `/api/users` | List all users | 200 |
| PUT | `/api/users/{id}` | Update a user | 200 |
| DELETE | `/api/users/{id}` | Delete a user | 204 |
| GET | `/api/users/{id}/profile` | Age and monthly income, used by loan-application | 200 |

**Create a user**

```bash
curl -X POST http://localhost:8081/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Akash","email":"akash@example.com","phone":"9999999999","age":22,"monthlyIncome":50000}'
```

**Validation rules**

| Field | Rule |
|---|---|
| `name` | required, max 100 chars |
| `email` | required, valid format, max 150 chars, unique |
| `phone` | optional, max 20 chars |
| `age` | required, 18 to 120 |
| `monthlyIncome` | required, greater than 0, max 10 integer digits and 2 decimals |

**Errors** use a common body (`timestamp`, `status`, `message`):

| Status | When |
|---|---|
| 400 | validation failure, malformed JSON, bad path value |
| 404 | user not found |
| 409 | email already exists |

More requests are in `user-api.http`.

## Design notes

- The user table is private to this service. `loan-application` never touches it and only calls the REST API.
- Deleting a user does not cascade to loans, because they live in a different service and database. This is a known trade-off of splitting the monolith.

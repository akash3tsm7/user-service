# user-service

Spring Boot microservice that owns user data. It was extracted from the original `LoanApplication` monolith, and `loan-application` calls it over REST.

- **Port:** 8081
- **Database:** MySQL, `user_service_db`
- **Stack:** Java 25, Spring Boot 4.2.0, Spring Web MVC, Spring Data JPA (Hibernate), Bean Validation, Lombok, MapStruct, springdoc-openapi (Swagger UI), MySQL

## Package layout

```
com.akash.user_service
├── config       OpenApiConfig (Swagger / OpenAPI metadata)
├── controller   UserController
├── dto          UserRequestDTO, UserResponseDTO, UserProfile
├── entity       User
├── exception    UserNotFoundException, EmailAlreadyExistsException, ErrorResponse, GlobalExceptionHandler
├── mapper       UserMapper (MapStruct)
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

## API docs (Swagger)

With the service running:

- Swagger UI: <http://localhost:8081/swagger-ui.html>
- OpenAPI JSON: <http://localhost:8081/v3/api-docs>

Every endpoint can be tried from Swagger UI ("Try it out"), and the possible response codes are listed per endpoint.

## Code conventions

- **Lombok** removes boilerplate: `@Getter`/`@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor`. `User` has a `protected` no-args constructor for JPA and no setter on `id`. Records are left as they are.
- **MapStruct** generates `UserMapperImpl` at compile time (entity to DTO, DTO to entity, in-place update, and the `UserProfile` view), so there is no hand-written conversion code in the service.
- **Springdoc** annotations (`@Tag`, `@Operation`, `@ApiResponse`, `@Schema`) document the API.

## Tests

```bash
./mvnw test
```

Tests run on in-memory H2, so no MySQL or environment variables are needed. They cover:

- the service logic with Mockito (including the real generated mapper)
- the repository (`@DataJpaTest`)
- the controller, validation and error handling (`@WebMvcTest`)
- the full API end to end (`@SpringBootTest` with MockMvc)

## Design notes

- The user table is private to this service. `loan-application` never touches it and only calls the REST API.
- Deleting a user does not cascade to loans, because they live in a different service and database. This is a known trade-off of splitting the monolith; a soft delete would be the usual next step.

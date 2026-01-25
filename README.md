# Digital Banking - Account Management Service

A Spring Boot microservice for managing bank receivers with account and payment setup capabilities.

## Service Details

- **Service Name**: AccountManagementService
- **Bounded Context**: Account & Payment Setup
- **Java Version**: 17
- **Spring Boot Version**: 3.2.0
- **Build Tool**: Maven

## Key Functionalities

1. **Add Receiver** - Add a new receiver for an account
2. **Deactivate Receiver** - Deactivate an existing receiver
3. **Delete Receiver** - Permanently delete a receiver
4. **Fetch Receiver List** - Retrieve all receivers for an account

## Project Structure

```
DigitalBanking/
├── src/
│   ├── main/
│   │   ├── java/com/digitalbanking/
│   │   │   ├── controller/
│   │   │   │   └── ReceiverController.java
│   │   │   ├── service/
│   │   │   │   └── AccountManagementService.java
│   │   │   ├── repository/
│   │   │   │   └── ReceiverRepository.java
│   │   │   ├── entity/
│   │   │   │   └── Receiver.java
│   │   │   ├── dto/
│   │   │   │   ├── AddReceiverRequest.java
│   │   │   │   ├── ReceiverResponse.java
│   │   │   │   ├── ReceiverDetailsDto.java
│   │   │   │   └── DeleteReceiverResponse.java
│   │   │   ├── exception/
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   ├── ErrorResponse.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   └── DigitalBankingApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/digitalbanking/
│           ├── service/
│           │   └── AccountManagementServiceTest.java
│           └── controller/
│               └── ReceiverControllerIntegrationTest.java
├── pom.xml
└── README.md
```

## API Endpoints

### 1. Add Receiver
**Endpoint**: `POST /api/v1/receivers`

**Request Body**:
```json
{
  "customerId": 1,
  "receiverName": "John Doe",
  "bankCode": "SBIN",
  "accountNumber": "1234567890",
  "ifsc": "SBIN0001"
}
```

**Response** (201 Created):
```json
{
  "receiverId": 1,
  "status": "ACTIVE"
}
```

### 2. Deactivate Receiver
**Endpoint**: `PATCH /api/v1/receivers/{receiverId}/deactivate`

**Response** (200 OK):
```json
{
  "receiverId": 1,
  "status": "INACTIVE"
}
```

### 3. Delete Receiver
**Endpoint**: `DELETE /api/v1/receivers/{receiverId}`

**Response** (200 OK):
```json
{
  "message": "Receiver deleted successfully"
}
```

### 4. Fetch Receiver List
**Endpoint**: `GET /api/v1/receivers/account/{customerId}`

**Response** (200 OK):
```json
[
  {
    "receiverId": 1,
    "customerId": 1,
    "receiverName": "John Doe",
    "bankCode": "SBIN",
    "accountNumber": "1234567890",
    "ifsc": "SBIN0001",
    "status": "ACTIVE"
  }
]
```

### 5. Fetch Active Receivers (Additional)
**Endpoint**: `GET /api/v1/receivers/account/{customerId}/active`

**Response** (200 OK):
```json
[
  {
    "receiverId": 1,
    "customerId": 1,
    "receiverName": "John Doe",
    "bankCode": "SBIN",
    "accountNumber": "1234567890",
    "ifsc": "SBIN0001",
    "status": "ACTIVE"
  }
]
```

### 6. Get Receiver Details
**Endpoint**: `GET /api/v1/receivers/{receiverId}`

**Response** (200 OK):
```json
{
  "receiverId": 1,
  "customerId": 1,
  "receiverName": "John Doe",
  "bankCode": "SBIN",
  "accountNumber": "1234567890",
  "ifsc": "SBIN0001",
  "status": "ACTIVE"
}
```

## Error Responses

### Not Found (404)
```json
{
  "error": "NOT_FOUND",
  "message": "Receiver not found with ID: 999",
  "timestamp": 1641234567890
}
```

### Validation Error (400)
```json
{
  "error": "VALIDATION_ERROR",
  "message": "customerId: Account ID is required, receiverName: Receiver name is required",
  "timestamp": 1641234567890
}
```

### Internal Server Error (500)
```json
{
  "error": "INTERNAL_SERVER_ERROR",
  "message": "An unexpected error occurred. Please try again later.",
  "timestamp": 1641234567890
}
```

## Dependencies

- **Spring Boot Web Starter**: REST API support
- **Spring Boot Data JPA**: ORM and database operations
- **H2 Database**: In-memory database for development
- **Lombok**: Reduce boilerplate code
- **Spring Boot Validation**: Input validation
- **JUnit 5**: Unit testing framework
- **Mockito**: Mocking framework for tests

## Building the Project

```bash
mvn clean install
```

## Running the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### H2 Console (Optional)
Access H2 database console at: `http://localhost:8080/h2-console`

## Testing

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=AccountManagementServiceTest
```

### Run Integration Tests
```bash
mvn test -Dtest=ReceiverControllerIntegrationTest
```

## Database Configuration

The application uses H2 in-memory database by default. Configuration can be modified in `application.properties`:

- **Database URL**: `jdbc:h2:mem:digitalbanking`
- **Username**: `sa`
- **Password**: (empty)
- **DDL Auto**: `create-drop` (creates tables on startup, drops on shutdown)

To use a different database (e.g., PostgreSQL, MySQL), update the dependencies and configuration in `application.properties`.

## Features

✅ RESTful API design
✅ Request/Response DTOs with validation
✅ JPA/Hibernate ORM
✅ Global exception handling
✅ Service layer with business logic
✅ Transactional operations
✅ Unit tests with Mockito
✅ Integration tests with MockMvc
✅ Lombok for cleaner code
✅ H2 in-memory database
✅ Comprehensive logging

## Best Practices Implemented

1. **Separation of Concerns**: Controller, Service, Repository layers
2. **DTOs**: Separate DTOs for requests and responses
3. **Exception Handling**: Global exception handler for consistent error responses
4. **Validation**: Input validation using Jakarta Validation annotations
5. **Transactions**: Proper transaction management
6. **Logging**: Comprehensive logging at service and controller levels
7. **Testing**: Both unit tests and integration tests
8. **Timestamps**: Created and updated timestamps for audit trail

## Future Enhancements

- Add authentication and authorization (Spring Security)
- Implement pagination for receiver list
- Add search/filter functionality
- Integration with payment gateway
- API documentation with Swagger/OpenAPI
- Caching mechanisms
- Database migration with Liquibase/Flyway
- Docker containerization
- Cloud deployment configuration

## License

This project is provided as-is for educational and development purposes.


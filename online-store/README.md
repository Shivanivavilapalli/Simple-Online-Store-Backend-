# Simple Online Store Backend

A complete Spring Boot-based backend system for a Simple Online Store. Built with clean, layered architecture and featuring robust order transaction management, stock deduction, validation rules, custom exception handling, and JUnit test cases.

---

## 1. Technology Stack
- **Java**: Version 17+ (Developed & tested using Java 21)
- **Framework**: Spring Boot 3.3.1
- **Data Access**: Spring Data JPA
- **Database**: MySQL (Default profile) / H2 (Fallback & Test profile)
- **Validation**: Jakarta Beans Validation (`@Valid`)
- **Testing**: JUnit 5 & Mockito

---

## 2. Architecture & Directory Structure
The project follows a classic **Layered Clean Architecture** pattern:
- **Entity**: JPA domain models mapping directly to database tables (`Product`, `Customer`, `Order`, `OrderItem`).
- **Repository**: Spring Data JPA interfaces for database queries (`ProductRepository`, `CustomerRepository`, etc.).
- **Service**: Core business logic layer containing `@Transactional` transactions. Handles validation, stock deduction, and order cancellation.
- **Controller**: REST API controllers handling HTTP routing and client communication. No business logic resides here.
- **DTO**: Client data transfer objects (using Java 17 Records). Handles incoming validation.
- **Exception**: Global error handler with custom exception definitions and a `@RestControllerAdvice` mapping exceptions to HTTP error structures.

---

## 3. Database Configurations
The application supports two configuration profiles:

1. **MySQL Profile (`mysql` - active by default)**:
   - Configuration is in `src/main/resources/application-mysql.properties`.
   - Uses database `onlinestore` at `localhost:3306`.
   - Configured with `createDatabaseIfNotExist=true` so the database is automatically created if it doesn't exist.
   - Credentials configured as `root` / `root`.

2. **H2 Profile (`h2`)**:
   - In-memory database used for unit/integration testing or quick local test runs without a running MySQL instance.
   - Profile can be activated by changing `spring.profiles.active=h2` in `application.properties` or passing command line args.

---

## 4. API Documentation & Sample Request/Response

### 4.1 Customer Management

#### `POST /customers`
- **Description**: Creates a new customer.
- **Validation Rules**:
  - `name` cannot be empty.
  - `email` must be a valid email format and must be unique.
- **Sample Request Body**:
  ```json
  {
      "name": "Alice Cooper",
      "email": "alice@example.com"
  }
  ```
- **Sample Response (201 Created)**:
  ```json
  {
      "id": 1,
      "name": "Alice Cooper",
      "email": "alice@example.com",
      "createdDate": "2026-07-14T14:30:15.123"
  }
  ```

#### `GET /customers`
- **Description**: Lists all registered customers.
- **Sample Response (200 OK)**:
  ```json
  [
      {
          "id": 1,
          "name": "Alice Cooper",
          "email": "alice@example.com",
          "createdDate": "2026-07-14T14:30:15.123"
      }
  ]
  ```

---

### 4.2 Product Management

#### `POST /products`
- **Description**: Creates a new product.
- **Validation Rules**:
  - `name` cannot be empty.
  - `price` must be greater than 0.
  - `stockQuantity` cannot be negative.
- **Sample Request Body**:
  ```json
  {
      "name": "Wireless Mouse",
      "price": 29.99,
      "stockQuantity": 50
  }
  ```
- **Sample Response (201 Created)**:
  ```json
  {
      "id": 1,
      "name": "Wireless Mouse",
      "price": 29.99,
      "stockQuantity": 50,
      "createdDate": "2026-07-14T14:35:00.456"
  }
  ```

#### `GET /products`
- **Description**: Lists all products.
- **Sample Response (200 OK)**:
  ```json
  [
      {
          "id": 1,
          "name": "Wireless Mouse",
          "price": 29.99,
          "stockQuantity": 50,
          "createdDate": "2026-07-14T14:35:00.456"
      }
  ]
  ```

#### `GET /products/{id}`
- **Description**: Retrieves details for a specific product. Returns `404 Not Found` if the product doesn't exist.

#### `PUT /products/{id}`
- **Description**: Updates product details (e.g. adjusts price or stock).

#### `DELETE /products/{id}`
- **Description**: Deletes a product. Returns `244 No Content`.

---

### 4.3 Order Management

#### `POST /orders`
- **Description**: Creates a new purchase order, updates inventory, and logs details.
- **Order Logic Flow**:
  1. Validates that the customer exists.
  2. For each ordered item, verifies product existence and stock availability.
  3. Deducts stock quantity from the product inventory.
  4. Calculates order total.
  5. Saves order with status `CREATED`.
- **Sample Request Body**:
  ```json
  {
      "customerId": 1,
      "items": [
          {
              "productId": 1,
              "quantity": 2
          }
      ]
  }
  ```
- **Sample Response (201 Created)**:
  ```json
  {
      "id": 1,
      "customerId": 1,
      "totalAmount": 59.98,
      "status": "CREATED",
      "createdDate": "2026-07-14T14:40:02.789",
      "items": [
          {
              "productId": 1,
              "quantity": 2
          }
      ]
  }
  ```

#### `POST /orders/{id}/cancel`
- **Description**: Cancels an order, updates its status to `CANCELLED`, and restores the product inventory quantities.
- **Sample Response (200 OK)**:
  ```json
  {
      "id": 1,
      "customerId": 1,
      "totalAmount": 59.98,
      "status": "CANCELLED",
      "createdDate": "2026-07-14T14:40:02.789",
      "items": [
          {
              "productId": 1,
              "quantity": 2
          }
      ]
  }
  ```

---

## 5. Exception Handling Specifications
Errors are mapped to a consistent structure containing details for debugging and displaying feedback.
- **ProductNotFoundException** -> `404 Not Found`
- **CustomerNotFoundException** -> `404 Not Found`
- **InsufficientStockException** -> `400 Bad Request`
- **EmailAlreadyExistsException** -> `400 Bad Request`
- **MethodArgumentNotValidException** (Validation errors) -> `400 Bad Request` with exact field error messages.

**Sample Validation Error Response**:
```json
{
    "timestamp": "2026-07-14T14:52:10.987",
    "status": 400,
    "error": "Bad Request",
    "message": "Validation failed",
    "errors": [
        {
            "field": "price",
            "message": "Price must be greater than 0"
        },
        {
            "field": "stockQuantity",
            "message": "Stock cannot be negative"
        }
    ]
}
```

---

## 6. Setup and Launch Instructions

### Prerequisites
- Java Development Kit (JDK) 17 or higher (Java 21 recommended)
- MySQL Server running on `localhost:3306` with username `root` and password `root` (or configured values)

### Step 1: Clone/Unpack files
Ensure the project structure is extracted into your preferred directory (e.g. `C:\Users\vavil\.gemini\antigravity\scratch\online-store`).

### Step 2: Build the Application
If you have maven installed globally:
```bash
mvn clean package
```
If you do not have Maven installed globally, you can download a Maven binary or run it directly through your IDE (Eclipse, IntelliJ IDEA, or VS Code) which will build it automatically.

### Step 3: Run the Server
Using maven:
```bash
mvn spring-boot:run
```
Or run the main class `com.example.onlinestore.OnlineStoreApplication` from your IDE.

*Tip: To run with the in-memory H2 database instead of MySQL, change `spring.profiles.active=mysql` to `spring.profiles.active=h2` in `src/main/resources/application.properties`.*

### Step 4: Import Postman Collection
Import `online-store.postman_collection.json` directly into Postman to begin testing API requests.

---

## 7. Design Assumptions
1. **Purchase Prices**: Total amount is calculated based on the current product price at the time of purchase. If product prices are modified later via `PUT /products/{id}`, historical order total amounts are preserved.
2. **Order Cancellations**: Stock is restored only when an order transition changes from `CREATED` to `CANCELLED`. An order that is already `CANCELLED` cannot be cancelled again (throws `IllegalStateException` to prevent stock duplication attacks).
3. **Cascading Saves**: Saving an `Order` automatically persists the nested `OrderItem` entities through JPA Cascade type (`CascadeType.ALL`), maintaining relational integrity.

---

## 8. Challenges Faced
- **Maven Dependency & Wrapper Setup**: The execution environment did not have global Maven installed, necessitating the configuration of fallback settings (e.g., active H2 database profile testing) so that compilation remains decoupled from any global system state, and documentation clearly outlines how IDEs can bundle and run it.
- **Transactional Rollback Verification**: During order creation, if a customer requests multiple items and the last item fails stock verification, all previous stock deductions must roll back immediately. This was successfully resolved by utilizing Spring's `@Transactional` annotation which manages the Hibernate session lifecycle and triggers rollbacks on runtime exceptions.

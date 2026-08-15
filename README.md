# Simple Online Store Backend

A backend REST API application for managing products, customers, and orders in an online store using Java, Spring Boot, Spring Data JPA, and MySQL.

## Features

* Product management
* Customer management
* Order management
* CRUD operations
* RESTful APIs
* JPA entity relationships
* MySQL database integration
* Request validation
* Exception handling
* API testing using Postman

## Tech Stack

* **Java 17**
* **Spring Boot**
* **Spring Web**
* **Spring Data JPA**
* **Hibernate**
* **MySQL**
* **Maven**
* **Postman**

## Architecture

```text
Client / Postman
       |
       v
   Controller
       |
       v
    Service
       |
       v
   Repository
       |
       v
 JPA / Hibernate
       |
       v
     MySQL
```

## Project Structure

```text
src/main/java
└── com.example
    ├── controller
    ├── service
    ├── repository
    ├── entity
    ├── dto
    └── exception
```

## Database

The application uses MySQL for persistent data storage.

Main entities include:

* Product
* Customer/User
* Order
* Order Item

JPA relationships are used to represent relationships between the entities.

## API Operations

The backend provides REST APIs for:

| Operation | HTTP Method |
| --------- | ----------- |
| Create    | POST        |
| Read      | GET         |
| Update    | PUT         |
| Delete    | DELETE      |

Example:

```text
POST   /api/products
GET    /api/products
GET    /api/products/{id}
PUT    /api/products/{id}
DELETE /api/products/{id}
```

## Sample Request

### Create Product

```http
POST http://localhost:8080/api/products
```

Example JSON:

```json
{
    "name": "Laptop",
    "price": 55000,
    "description": "Business laptop",
    "quantity": 10
}
```

> Update the endpoint and JSON fields above if your actual controller uses different names.

## How to Run

### 1. Clone the repository

```bash
git clone https://github.com/Shivanivavilapalli/Simple-Online-Store-Backend-.git
```

### 2. Configure MySQL

Create a MySQL database and update the database configuration in:

```text
src/main/resources/application.properties
```

Example:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/online_store
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### 3. Run the application

Open the project in Spring Tool Suite, Eclipse, or IntelliJ IDEA and run the Spring Boot application.

The application runs on:

```text
http://localhost:8080
```

## API Testing

All REST APIs can be tested using **Postman**.

The main testing flow is:

```text
Create Product
      ↓
Get Products
      ↓
Update Product
      ↓
Create Order
      ↓
View Order
      ↓
Update Order
      ↓
Delete Records
```

## JPA

Spring Data JPA and Hibernate are used for database persistence.

Repositories extend:

```java
JpaRepository
```

This provides standard operations such as:

```text
save()
findById()
findAll()
deleteById()
```

## Exception Handling

The application handles invalid requests and resources that are not found using appropriate exception handling and HTTP status codes.

## Future Enhancements

* Spring Security
* JWT authentication
* Role-based authorization
* Pagination and sorting
* Swagger/OpenAPI documentation
* Payment integration
* Docker deployment

## Author

**Shivani Vavilapalli**

Java | Spring Boot | Spring Data JPA | MySQL

# bank_rest

A banking management system built with Spring Boot that provides user management, card operations, and secure authentication with role-based access control.


## Features

### Core Functionality
- User Management: Complete CRUD operations for user accounts
- Card Management: Create, block, activate, and delete bank cards
- Balance Operations: Check card balances and transfer money between cards
- Role-based Access Control: Separate functionalities for Users and Administrators
- Secure Authentication: JWT-based authentication with password encryption

### Storage Options
- PostgreSQL relational database
- JPA/Hibernate for object-relational mapping and data access
- Spring Data JPA repositories for database operations

### REST API
- Admin Endpoints: User and card management with full administrative privileges
- User Endpoints: Personal card operations and balance management
- Authentication Endpoints: User registration, login, and admin registration
- OpenAPI 3.0 documentation with detailed schemas and examples
- JWT Bearer Token authentication for secure API access

### Additional Features
- Input Validation: Comprehensive request validation with custom constraints
- Password Security: BCrypt password encoding
- Card Security: Masked card numbers and secure balance operations
- Pagination Support: For user card listings
- Status Management: Card status lifecycle
- Error Handling: Structured error responses with appropriate HTTP status codes


## Getting Started

### Prerequisites
- Java 17 or later
- Maven 3.6 or later
- PostgreSQL 17.4 or later
- Docker 27.4.0 or later

### Clone the Repository
```sh
git clone git@github.com:DawydowGerman/bank_rest.git
  ```
  ```sh
cd bank_rest
  ```

### Build with Maven
  ```sh
  mvn clean package
  ```

### Run the Application

- Option 1: With PostgreSQL
  ```sh
  mvn spring-boot:run
  ```

- Option 2: With Docker
  ```sh
  docker-compose up --build
  ```
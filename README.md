# Product Management API

A RESTful API for managing products and their items, built with **Spring Boot 3**, **Spring Security (JWT)**, **PostgreSQL**, and **Swagger/OpenAPI**.

## Architecture

```
com.assesment.product
├── config/          # Security & Swagger configuration
├── controller/      # REST controllers (ProductController, AuthController)
├── dto/             # Request/Response DTOs & API wrappers
├── entity/          # JPA entities (Product, Item, User, RefreshToken)
├── exception/       # Custom exceptions & GlobalExceptionHandler
├── repository/      # Spring Data JPA repositories
├── security/        # JWT filter, service, UserDetailsService
└── service/         # Business logic layer
```

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 17 | Language |
| Spring Boot 3.5.6 | Framework |
| Spring Data JPA | ORM / Data access |
| Spring Security + JWT | Authentication & authorization |
| PostgreSQL | Database |
| Springdoc OpenAPI | API documentation |
| JUnit 5 + Mockito | Testing |
| Docker | Containerization |

## Setup Instructions

### Prerequisites
- Java 17+
- Maven 3.8+
- PostgreSQL (or Docker)

### Database Setup
```bash
# Create the database
psql -U postgres -c "CREATE DATABASE assesment;"
```

### Run Locally
```bash
# Clone the repository
git clone <repository-url>
cd product

# Build and run
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`.

### Run with Docker
```bash
docker-compose up --build
```

This starts both PostgreSQL and the application.

## API Documentation

Once the app is running, open Swagger UI:

- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI JSON**: [http://localhost:8080/api-docs](http://localhost:8080/api-docs)

## API Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/auth/register` | Register a new user |
| POST | `/api/v1/auth/login` | Login and get JWT tokens |
| POST | `/api/v1/auth/refresh` | Refresh access token |

### Products
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/v1/products` | List all products (paginated) | No |
| GET | `/api/v1/products/{id}` | Get product by ID | No |
| POST | `/api/v1/products` | Create product | Yes |
| PUT | `/api/v1/products/{id}` | Update product | Yes |
| DELETE | `/api/v1/products/{id}` | Delete product | Yes |
| GET | `/api/v1/products/{id}/items` | List items for product | No |
| POST | `/api/v1/products/{id}/items` | Add item to product | Yes |

### Authentication Usage
```bash
# 1. Register
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123","fullName":"Test User"}'

# 2. Login
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123"}'

# 3. Use the access token
curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <access_token>" \
  -d '{"productName":"My Product"}'
```

## Testing

```bash
# Run all tests
./mvnw test
```

Tests use an H2 in-memory database, so no PostgreSQL setup is needed for running tests.

## Security Features

- **JWT Authentication** with access + refresh token rotation
- **BCrypt** password hashing
- **Role-based authorization** (USER / ADMIN)
- **Stateless sessions** (no server-side session storage)
- **CORS** configured
- **Input validation** via Jakarta Validation

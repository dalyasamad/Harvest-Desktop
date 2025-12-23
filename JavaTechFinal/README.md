# 	Harvest - Supply Chain Management System

## Table of Contents
1. [Overview](#overview)
2. [Architecture](#architecture)
3. [Prerequisites](#prerequisites)
4. [Project Setup](#project-setup)
   - [Database Setup](#database-setup)
   - [Backend Setup](#backend-setup)
   - [JavaFX Client Setup](#javafx-client-setup)
5. [Configuration](#configuration)
6. [Running the Application](#running-the-application)
7. [Testing](#testing)
8. [Project Structure](#project-structure)
9. [Technology Stack](#technology-stack)
10. [Documentation](#documentation)

## Overview

Harvest JT is a comprehensive desktop application designed to help produce suppliers manage their business with restaurants and supermarkets. The system facilitates quotation creation, invoice generation, payment recording, and client order management in one integrated platform.

### Key Features
- **User Authentication**: Secure JWT-based authentication for suppliers and clients
- **Product Management**: Complete product catalog with stock tracking
- **Quotation System**: Create, manage, and track quotations
- **Order Management**: Process and track client orders
- **Invoice Generation**: Automated invoice creation from orders
- **Audit Logging**: Comprehensive audit trail for all system actions
- **Role-Based Access**: Separate dashboards for suppliers and clients

## Architecture

The application follows a three-tier architecture:

```
┌─────────────────────┐
│   JavaFX Client     │  (Frontend - Desktop Application)
└──────────┬──────────┘
           │
           │ HTTP/REST
           │
┌──────────▼──────────┐
│  Spring Boot API    │  (Backend - RESTful Web Services)
└──────────┬──────────┘
           │
           │ JDBC
           │
┌──────────▼──────────┐
│   PostgreSQL DB     │  (Data Layer)
└─────────────────────┘
```

## Prerequisites

### Required Software
- **Java Development Kit (JDK) 17** or higher
  - Download from: https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html
  - Verify installation: `java -version`

- **Apache Maven 3.6+**
  - Download from: https://maven.apache.org/download.cgi
  - Verify installation: `mvn -version`

- **PostgreSQL 12+**
  - Download from: https://www.postgresql.org/download/
  - Verify installation: `psql --version`

- **IDE (Recommended)**
  - IntelliJ IDEA (recommended)
  - Eclipse
  - Visual Studio Code with Java extensions

### Required Knowledge
- Java 17 fundamentals
- Spring Boot basics
- JavaFX basics
- SQL/PostgreSQL basics
- RESTful API concepts

## Project Setup

### Database Setup

1. **Install PostgreSQL**
   - Follow installation instructions for your operating system
   - During installation, remember the `postgres` user password

2. **Create Database**
   ```sql
   -- Connect to PostgreSQL as superuser
   psql -U postgres
   
   -- Create database
   CREATE DATABASE harvest_jt;
   
   -- Verify creation
   \l
   ```

3. **Database Connection**
   - The application will automatically create tables on first run using Hibernate
   - Ensure PostgreSQL service is running
   - Default connection settings (can be changed in `application.yml`):
     - Host: `localhost`
     - Port: `5432`
     - Database: `harvest_jt`
     - Username: `postgres`
     - Password: `2006` (change in configuration)

### Backend Setup

1. **Clone/Navigate to Project**
   ```bash
   cd csis231-api
   ```

2. **Configure Database Connection**
   Edit `src/main/resources/application.yml`:
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/harvest_jt
       username: postgres
       password: YOUR_POSTGRES_PASSWORD  # Change this
   ```

3. **Configure JWT Secret** (Optional)
   Edit `src/main/resources/application.yml`:
   ```yaml
   jwt:
     secret: YOUR_SECRET_KEY_HERE  # Use a strong secret in production
     expiration: 86400000  # 24 hours in milliseconds
   ```

4. **Build Project**
   ```bash
   mvn clean install
   ```

5. **Verify Setup**
   ```bash
   mvn spring-boot:run
   ```
   - Application should start on port 8080
   - Check console for "Started ApiApplication"

### JavaFX Client Setup

1. **Navigate to Client Project**
   ```bash
   cd demo
   ```

2. **Verify JavaFX Dependencies**
   - JavaFX dependencies are configured in `pom.xml`
   - Ensure JavaFX modules are available (included in JDK 17)

3. **Configure Backend URL**
   Edit `src/main/resources/client.properties`:
   ```properties
   api.base.url=http://localhost:8080/api
   ```

4. **Build Client**
   ```bash
   mvn clean install
   ```

## Configuration

### Backend Configuration (`csis231-api/src/main/resources/application.yml`)

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/harvest_jt
    username: postgres
    password: 2006
  jpa:
    hibernate:
      ddl-auto: update  # Creates/updates tables automatically
    show-sql: true      # Shows SQL queries in console
    properties:
      hibernate.format_sql: true

jwt:
  secret: mySecretKeyForJWTTokenGenerationMustBeAtLeast256BitsLongForHS512Algorithm
  expiration: 86400000  # Token expiration (24 hours)
```

### Client Configuration (`demo/src/main/resources/client.properties`)

```properties
api.base.url=http://localhost:8080/api
```

## Running the Application

### Step 1: Start PostgreSQL
- **Windows**: Start PostgreSQL service from Services
- **Linux/Mac**: `sudo systemctl start postgresql` or `brew services start postgresql`

### Step 2: Start Backend API

**Option A: Using Maven**
```bash
cd csis231-api
mvn spring-boot:run
```

**Option B: Using IDE**
1. Open `csis231-api` in your IDE
2. Locate `ApiApplication.java`
3. Run the main method
4. Wait for "Started ApiApplication" message

**Expected Output:**
```
Started ApiApplication in X.XXX seconds
Tomcat started on port 8080
```

### Step 3: Start JavaFX Client

**Option A: Using Maven**
```bash
cd demo
mvn clean javafx:run
```

**Option B: Using IDE**
1. Open `demo` project in your IDE
2. Locate `HelloApplication.java` or `Launcher.java`
3. Run the main method

**Option C: Using JavaFX Plugin**
```bash
cd demo
mvn clean javafx:run
```

## Testing

### Backend API Testing

#### 1. Login Test (Get JWT Token)

**Using Postman:**
1. Create POST request to `http://localhost:8080/api/auth/login`
2. Headers: `Content-Type: application/json`
3. Body:
   ```json
   {
     "email": "your-email@example.com",
     "password": "your-password"
   }
   ```
4. Copy the `token` from response

**Using curl:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"your-email@example.com","password":"your-password"}'
```

#### 2. Test Protected Endpoints

**Using Postman:**
1. Add header: `Authorization: Bearer YOUR_TOKEN_HERE`
2. Test endpoints:
   - GET `/api/products`
   - GET `/api/users`
   - POST `/api/products?userId=1`

**Using curl:**
```bash
curl -X GET http://localhost:8080/api/products \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

#### 3. API Documentation

Complete API documentation is available in [API_DOCUMENTATION.md](docs/API_DOCUMENTATION.md) with:
- All endpoints documented
- Request/response examples
- Authentication guide
- Error codes

**Note**: Swagger UI is not included due to version compatibility issues with Spring Boot 3.5.5. Use the comprehensive API documentation file or Postman for testing.

### End-to-End Testing

1. **Start Backend**: Ensure API is running on port 8080
2. **Start Client**: Launch JavaFX application
3. **Login**: Use valid credentials
4. **Test Features**:
   - Create/View products
   - Create quotations
   - Place orders
   - Generate invoices

### Test Scenarios

See [TESTING_GUIDE.md](csis231-api/TESTING_GUIDE.md) for comprehensive testing instructions.

## Project Structure

```
JavaTechFinal/
├── csis231-api/                 # Backend Spring Boot Application
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/csis231/api/
│   │   │   │       ├── ApiApplication.java
│   │   │   │       ├── audit/          # Audit logging
│   │   │   │       ├── client/         # Client management
│   │   │   │       ├── common/         # Common utilities
│   │   │   │       ├── config/         # Configuration
│   │   │   │       ├── invoice/        # Invoice management
│   │   │   │       ├── invoiceitem/    # Invoice items
│   │   │   │       ├── order/          # Order management
│   │   │   │       ├── orderitem/      # Order items
│   │   │   │       ├── product/        # Product management
│   │   │   │       ├── quotation/      # Quotation management
│   │   │   │       ├── quotationitem/  # Quotation items
│   │   │   │       ├── supplier/       # Supplier management
│   │   │   │       └── user/           # User management
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── migrations/
│   │   └── test/
│   └── pom.xml
│
├── demo/                        # JavaFX Client Application
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/example/demo/
│   │   │   │       ├── HelloApplication.java
│   │   │   │       ├── api/            # API client
│   │   │   │       ├── model/          # Data models
│   │   │   │       └── [controllers]/  # UI controllers
│   │   │   └── resources/
│   │   │       ├── client.properties
│   │   │       └── com/example/demo/
│   │   │           └── fxml/           # FXML UI files
│   │   └── test/
│   └── pom.xml
│
└── docs/                        # Documentation
    ├── API_DOCUMENTATION.md
    ├── DATABASE_SCHEMA.md
    ├── TECHNICAL_DOCUMENTATION.md
    └── THIRD_PARTY_LIBRARIES.md
```

## Technology Stack

### Backend
- **Framework**: Spring Boot 3.5.5
- **Security**: Spring Security with JWT
- **ORM**: Hibernate (JPA)
- **Database**: PostgreSQL
- **Validation**: Jakarta Validation
- **Build Tool**: Maven

### Frontend
- **Framework**: JavaFX 17
- **UI Language**: FXML
- **HTTP Client**: Java HTTP Client
- **JSON Processing**: Jackson

### Third-Party Libraries

#### Backend Dependencies
- **Spring Boot Starter Web** (3.5.5) - Web framework
- **Spring Boot Starter Data JPA** (3.5.5) - Database access
- **Spring Boot Starter Security** (3.5.5) - Security framework
- **Spring Boot Starter Validation** (3.5.5) - Input validation
- **PostgreSQL Driver** (42.7.7) - Database connectivity
- **JJWT** (0.11.5) - JWT token handling
  - jjwt-api
  - jjwt-impl
  - jjwt-jackson
- **Lombok** (1.18.38) - Code generation
- **Hibernate** (6.6.26.Final) - ORM framework

#### Frontend Dependencies
- **JavaFX Controls** (17.0.14) - UI components
- **JavaFX FXML** (17.0.14) - UI markup
- **Jackson Core** (2.17.2) - JSON processing
- **Jackson Databind** (2.17.2) - JSON binding
- **Jackson Annotations** (2.17.2) - JSON annotations
- **Jackson JSR310** (2.17.2) - Date/time support

## Documentation

Comprehensive documentation is available in the following files:

1. **[Documentation Index](docs/DOCUMENTATION_INDEX.md)** - Quick reference guide to all documentation
2. **[API_DOCUMENTATION.md](docs/API_DOCUMENTATION.md)** - Complete API endpoint documentation with request/response examples
3. **[DATABASE_SCHEMA.md](docs/DATABASE_SCHEMA.md)** - Database schema, tables, relationships, and ERD
4. **[TECHNICAL_DOCUMENTATION.md](docs/TECHNICAL_DOCUMENTATION.md)** - Technical documentation for all methods with parameters and return types
5. **[THIRD_PARTY_LIBRARIES.md](docs/THIRD_PARTY_LIBRARIES.md)** - Complete list of third-party tools and libraries used

### Documentation Structure

All documentation follows the requirements and includes:
- ✅ Project setup instructions (backend, database, JavaFX environment)
- ✅ API endpoints and usage documentation
- ✅ Database schema documentation (tables, relationships, ERD)
- ✅ List of third-party tools/libraries used
- ✅ How to run and test your application end-to-end
- ✅ Technical documentation for every method (parameters + returns)

## Troubleshooting

### Backend Issues

**Port 8080 already in use:**
- Change port in `application.yml`: `server.port: 8081`
- Or stop the process using port 8080

**Database connection failed:**
- Verify PostgreSQL is running
- Check database credentials in `application.yml`
- Ensure database `harvest_jt` exists

**JWT token not working:**
- Verify JWT secret is configured
- Check token expiration time
- Ensure token is sent as: `Bearer <token>`

### Client Issues

**JavaFX application won't start:**
- Verify JavaFX dependencies are available
- Check Java version (must be 17+)
- Ensure backend API is running

**Connection to backend failed:**
- Verify backend is running on port 8080
- Check `client.properties` configuration
- Verify network connectivity

## Support

For issues or questions:
1. Check the documentation files
2. Review error logs in console
3. Verify all prerequisites are installed
4. Ensure database is properly configured

## License

This project is developed for CSIS231 course purposes.

---

**Last Updated**: December 2025
**Version**: 1.0.0


# Third-Party Libraries and Tools

## Backend Dependencies

### Spring Framework (Spring Boot 3.5.5)

#### Spring Boot Starter Web
- **GroupId**: `org.springframework.boot`
- **ArtifactId**: `spring-boot-starter-web`
- **Version**: 3.5.5
- **Purpose**: Provides embedded Tomcat server and Spring MVC framework for REST API development
- **Key Features**:
  - RESTful web services
  - HTTP message conversion (JSON)
  - Web application framework

#### Spring Boot Starter Data JPA
- **GroupId**: `org.springframework.boot`
- **ArtifactId**: `spring-boot-starter-data-jpa`
- **Version**: 3.5.5
- **Purpose**: Provides JPA and Hibernate integration for database access
- **Key Features**:
  - Object-relational mapping (ORM)
  - Repository pattern support
  - Transaction management

#### Spring Boot Starter Security
- **GroupId**: `org.springframework.boot`
- **ArtifactId**: `spring-boot-starter-security`
- **Version**: 3.5.5
- **Purpose**: Provides authentication and authorization framework
- **Key Features**:
  - JWT authentication
  - Password encoding
  - Security filter chain

#### Spring Boot Starter Validation
- **GroupId**: `org.springframework.boot`
- **ArtifactId**: `spring-boot-starter-validation`
- **Version**: 3.5.5
- **Purpose**: Provides Bean Validation (Jakarta Validation) framework
- **Key Features**:
  - Input validation annotations
  - Custom validation rules
  - Error message handling

### Database

#### PostgreSQL Driver
- **GroupId**: `org.postgresql`
- **ArtifactId**: `postgresql`
- **Version**: 42.7.7
- **Purpose**: JDBC driver for PostgreSQL database connectivity
- **Scope**: Runtime

### JWT Support

#### JJWT API
- **GroupId**: `io.jsonwebtoken`
- **ArtifactId**: `jjwt-api`
- **Version**: 0.11.5
- **Purpose**: Java API for JSON Web Tokens (JWT)
- **Key Features**:
  - Token generation
  - Token parsing
  - Claims handling

#### JJWT Implementation
- **GroupId**: `io.jsonwebtoken`
- **ArtifactId**: `jjwt-impl`
- **Version**: 0.11.5
- **Purpose**: Implementation of JJWT API
- **Scope**: Runtime

#### JJWT Jackson
- **GroupId**: `io.jsonwebtoken`
- **ArtifactId**: `jjwt-jackson`
- **Version**: 0.11.5
- **Purpose**: Jackson integration for JSON serialization in JWT
- **Scope**: Runtime

### ORM Framework

#### Hibernate Core
- **GroupId**: `org.hibernate.orm`
- **ArtifactId**: `hibernate-core`
- **Version**: 6.6.26.Final
- **Purpose**: Hibernate ORM framework (included via Spring Data JPA)
- **Key Features**:
  - Object-relational mapping
  - Query language (HQL)
  - Schema generation

### Utilities

#### Project Lombok
- **GroupId**: `org.projectlombok`
- **ArtifactId**: `lombok`
- **Version**: 1.18.38
- **Purpose**: Reduces boilerplate code with annotations
- **Key Features**:
  - Automatic getter/setter generation
  - Constructor generation
  - Builder pattern
- **Scope**: Optional (compile-time)


### Testing

#### Spring Boot Starter Test
- **GroupId**: `org.springframework.boot`
- **ArtifactId**: `spring-boot-starter-test`
- **Version**: 3.5.5
- **Purpose**: Testing framework and utilities
- **Scope**: Test
- **Includes**:
  - JUnit 5
  - Mockito
  - AssertJ
  - Spring Test

---

## Frontend Dependencies

### JavaFX

#### JavaFX Controls
- **GroupId**: `org.openjfx`
- **ArtifactId**: `javafx-controls`
- **Version**: 17.0.14
- **Purpose**: JavaFX UI controls library
- **Key Features**:
  - Button, Label, TextField, etc.
  - TableView, ListView
  - Charts and graphs

#### JavaFX FXML
- **GroupId**: `org.openjfx`
- **ArtifactId**: `javafx-fxml`
- **Version**: 17.0.14
- **Purpose**: FXML markup language support for JavaFX
- **Key Features**:
  - XML-based UI definition
  - Scene Builder integration
  - MVC separation

### JSON Processing

#### Jackson Core
- **GroupId**: `com.fasterxml.jackson.core`
- **ArtifactId**: `jackson-core`
- **Version**: 2.17.2
- **Purpose**: Core Jackson JSON processing library
- **Key Features**:
  - JSON parsing
  - JSON generation
  - Streaming API

#### Jackson Databind
- **GroupId**: `com.fasterxml.jackson.core`
- **ArtifactId**: `jackson-databind`
- **Version**: 2.17.2
- **Purpose**: Data binding for Jackson (object mapping)
- **Key Features**:
  - Object-to-JSON conversion
  - JSON-to-object conversion
  - Annotation support

#### Jackson Annotations
- **GroupId**: `com.fasterxml.jackson.core`
- **ArtifactId**: `jackson-annotations`
- **Version**: 2.17.2
- **Purpose**: Annotations for Jackson data binding
- **Key Features**:
  - `@JsonProperty`
  - `@JsonIgnore`
  - Custom serialization control

#### Jackson JSR310
- **GroupId**: `com.fasterxml.jackson.datatype`
- **ArtifactId**: `jackson-datatype-jsr310`
- **Version**: 2.17.2
- **Purpose**: Support for Java 8 date/time types
- **Key Features**:
  - LocalDateTime support
  - LocalDate support
  - ISO-8601 formatting

### Testing (Frontend)

#### JUnit Jupiter API
- **GroupId**: `org.junit.jupiter`
- **ArtifactId**: `junit-jupiter-api`
- **Version**: 5.12.1
- **Purpose**: JUnit 5 API for testing
- **Scope**: Test

#### JUnit Jupiter Engine
- **GroupId**: `org.junit.jupiter`
- **ArtifactId**: `junit-jupiter-engine`
- **Version**: 5.12.1
- **Purpose**: JUnit 5 test engine
- **Scope**: Test

---

## Build Tools

### Apache Maven
- **Version**: 3.6+ (required)
- **Purpose**: Project build and dependency management
- **Configuration Files**:
  - `pom.xml` (backend)
  - `pom.xml` (frontend)

### JavaFX Maven Plugin
- **GroupId**: `org.openjfx`
- **ArtifactId**: `javafx-maven-plugin`
- **Version**: 0.0.8
- **Purpose**: Maven plugin for building and running JavaFX applications

---

## Development Tools

### Java Development Kit (JDK)
- **Version**: 17 or higher (required)
- **Vendor**: Oracle / OpenJDK
- **Purpose**: Java runtime and development tools

### PostgreSQL
- **Version**: 12+ (required)
- **Purpose**: Relational database management system
- **Connection**: JDBC

---

## Runtime Environment

### Embedded Tomcat Server
- **Included in**: `spring-boot-starter-web`
- **Version**: 10.1.44 (via Spring Boot 3.5.5)
- **Purpose**: Embedded web server for Spring Boot application
- **Default Port**: 8080

### HikariCP Connection Pool
- **Included in**: `spring-boot-starter-jdbc`
- **Version**: 6.3.2
- **Purpose**: High-performance JDBC connection pool
- **Features**: Connection pooling, monitoring, leak detection

---

## Security Libraries

### BCrypt
- **Included in**: `spring-security-crypto`
- **Purpose**: Password hashing algorithm
- **Features**:
  - Secure password storage
  - Salt generation
  - Slow hashing for security

### Spring Security
- **Version**: 6.5.3 (via Spring Boot 3.5.5)
- **Components Used**:
  - Spring Security Core
  - Spring Security Web
  - Spring Security Config
  - Spring Security Crypto

---

## Logging

### Logback
- **Included in**: `spring-boot-starter-logging`
- **Version**: 1.5.18
- **Purpose**: Logging framework
- **Components**:
  - Logback Classic
  - Logback Core
  - SLF4J API

---

## Summary

### Backend Libraries Count
- **Total Dependencies**: 15+ (including transitive)
- **Major Frameworks**: Spring Boot, Hibernate, Spring Security
- **Key Libraries**: JWT (JJWT), PostgreSQL Driver, Validation

### Frontend Libraries Count
- **Total Dependencies**: 7+
- **Major Frameworks**: JavaFX
- **Key Libraries**: Jackson (JSON processing)

### Total Technology Stack
- **Programming Language**: Java 17
- **Backend Framework**: Spring Boot 3.5.5
- **Frontend Framework**: JavaFX 17
- **Database**: PostgreSQL 12+
- **Build Tool**: Maven 3.6+
- **Security**: JWT + Spring Security

---

**Last Updated**: December 2025


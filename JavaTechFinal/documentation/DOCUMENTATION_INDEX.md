# Documentation Index

## Overview

This document provides an index to all documentation available for the JavaTechFinal project. All documentation files are located in the `docs/` directory.

---

## Main Documentation Files

### 1. README.md (Root)
**Location**: `/README.md`

**Contents**:
- Project overview and features
- Architecture diagram
- Prerequisites and setup instructions
- Configuration guide
- Running instructions
- Testing guide
- Project structure
- Technology stack summary
- Troubleshooting

**Audience**: All users (developers, testers, administrators)

---

### 2. API Documentation
**Location**: `/docs/API_DOCUMENTATION.md`

**Contents**:
- Complete list of all REST API endpoints
- Authentication guide
- Request/response examples
- Error response formats
- Status codes
- Endpoint organization by module:
  - Authentication
  - User Management
  - Product Management
  - Client Management
  - Supplier Management
  - Quotation Management
  - Order Management
  - Invoice Management
  - Audit Logging

**Audience**: Frontend developers, API consumers, integration developers

**Key Sections**:
- Base URL and authentication
- Endpoint descriptions
- Request parameters
- Response formats
- Error handling

---

### 3. Database Schema Documentation
**Location**: `/docs/DATABASE_SCHEMA.md`

**Contents**:
- Complete database schema description
- Entity Relationship Diagram (ERD)
- All 12 tables with:
  - Column definitions
  - Data types
  - Constraints
  - Indexes
- Relationships between tables
- Enumerations (status values)
- Business rules and constraints
- Migration information

**Audience**: Database administrators, backend developers, system architects

**Key Sections**:
- ERD diagram
- Table schemas
- Relationships summary
- Enumerations
- Constraints and business rules

---

### 4. Technical Documentation
**Location**: `/docs/TECHNICAL_DOCUMENTATION.md`

**Contents**:
- Method-level documentation
- Parameters and return types
- Functionality descriptions
- Module organization:
  - Authentication Module
  - User Management Module
  - Product Management Module
  - Client Management Module
  - Supplier Management Module
  - Quotation Management Module
  - Order Management Module
  - Invoice Management Module
  - Configuration Classes
  - Exception Handling

**Audience**: Developers (backend), code reviewers, maintainers

**Key Sections**:
- Method signatures
- Parameter descriptions
- Return value types
- Behavior descriptions
- Exception handling

---

### 5. Third-Party Libraries
**Location**: `/docs/THIRD_PARTY_LIBRARIES.md`

**Contents**:
- Complete list of all dependencies
- Backend libraries:
  - Spring Framework components
  - Database drivers
  - JWT libraries
  - ORM frameworks
  - Utilities
- Frontend libraries:
  - JavaFX components
  - JSON processing
- Build tools
- Development tools
- Runtime environment

**Audience**: Developers, system administrators, security auditors

**Key Sections**:
- Library versions
- Purpose descriptions
- Key features
- Dependency summaries

---

## Quick Reference Guide

### For New Developers
1. Start with **README.md** for setup
2. Review **DATABASE_SCHEMA.md** for data model
3. Check **API_DOCUMENTATION.md** for endpoints
4. Read **TECHNICAL_DOCUMENTATION.md** for implementation details

### For Frontend Developers
1. Focus on **API_DOCUMENTATION.md**
2. Reference **DATABASE_SCHEMA.md** for data structures
3. Check **THIRD_PARTY_LIBRARIES.md** for API client libraries

### For Database Administrators
1. Primary document: **DATABASE_SCHEMA.md**
2. Reference: **THIRD_PARTY_LIBRARIES.md** (for PostgreSQL version)

### For System Administrators
1. Start with **README.md** (setup and configuration)
2. Review **THIRD_PARTY_LIBRARIES.md** (runtime requirements)
3. Check **API_DOCUMENTATION.md** (API endpoints)

### For Code Reviewers
1. **TECHNICAL_DOCUMENTATION.md** (method signatures)
2. **DATABASE_SCHEMA.md** (data model consistency)
3. **API_DOCUMENTATION.md** (API contract)

---

## Documentation Standards

All documentation follows these standards:
- Markdown format (.md files)
- Clear section headings
- Code examples where applicable
- Tables for structured data
- Consistent formatting
- Last updated dates

---

## Updating Documentation

When adding new features:
1. Update relevant documentation files
2. Add new endpoints to API_DOCUMENTATION.md
3. Update database schema if changes made
4. Document new methods in TECHNICAL_DOCUMENTATION.md
5. Add new dependencies to THIRD_PARTY_LIBRARIES.md
6. Update README.md if setup changes

---

## Additional Resources

- JavaDoc comments in source code
- Inline code comments
- Configuration files (application.yml)
- Build files (pom.xml)

---

**Last Updated**: December 2025


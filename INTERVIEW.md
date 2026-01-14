# PrintApp

A multi-tenant print job management service. This document helps you orient yourself quickly in the codebase.

## Overview

**Purpose:** Manage print jobs for multiple tenants in a single application instance. Create a new print job. List jobs. Get a specific job.

## Tech Stack

- **Java 17** with Spring Boot 3.2
- **Spring Data JPA** + PostgreSQL
- **Flyway** for database migrations
- **Maven** (wrapper included)

## Architecture

**3-layer design:**
```
┌─────────────┐
│ Controller  │  ← REST endpoints, DTOs, validation
├─────────────┤
│  Service    │  ← Business logic, tenant validation
├─────────────┤
│ Repository  │  ← Database access (JPA)
└─────────────┘
```

**No JPA relationships** - foreign keys stored as simple `Long` fields for clarity.

## Data Model

```
┌──────────────────┐                     ┌─────────────────┐
│   tenant         │                     │  Tenant Context │
├──────────────────┤                     ├─────────────────┤
│ id (PK, UUID)    │                     │ Every request   │
│ name             │                     │ must include:   │
│ created_at       │                     │ X-Tenant-Id     │
└──────────────────┘                     │ header (UUID)   │
         ↑                               └─────────────────┘
         │ (FK)
         │
         ├──────────────────┬──────────────────┐
         │                  │                  │
┌──────────────────┐ ┌──────────────────┐ ┌──────────────────┐
│   app_user       │ │   printer        │ │   print_job      │
├──────────────────┤ ├──────────────────┤ ├──────────────────┤
│ id (PK)          │ │ id (PK)          │ │ id (PK)          │
│ tenant_id (FK)   │ │ tenant_id (FK)   │ │ tenant_id (FK)   │
│ email            │ │ name             │ │ user_id          │
│ display_name     │ │ location         │ │ printer_id       │
└──────────────────┘ └──────────────────┘ │ title            │
                                          │ pages            │
                                          │ status           │ ──→ QUEUED/PRINTING/COMPLETED/FAILED
                                          │ created_at       │
                                          └──────────────────┘
```

### Relationships

- **1 Tenant** has many Users, Printers, and PrintJobs (enforced by FK constraints)
- **1 User** can create many PrintJobs
- **1 Printer** can process many PrintJobs
- All queries are automatically scoped by `tenant_id`
- Database enforces referential integrity through foreign keys

## API Endpoints

**Key Concept:** Every API request requires an `X-Tenant-Id` header. All data is isolated by tenant.

Base path: `/api`

| Method | Endpoint         | Purpose                        | Auth         |
|--------|------------------|--------------------------------|--------------|
| POST   | `/api/jobs`      | Create a new print job         | X-Tenant-Id  |
| GET    | `/api/jobs`      | List jobs (with filters)       | X-Tenant-Id  |
| GET    | `/api/jobs/{id}` | Get a specific job             | X-Tenant-Id  |

### Example Requests

```bash
# Create a new print job
curl -X POST http://localhost:8080/api/jobs \
  -H "X-Tenant-Id: 123e4567-e89b-12d3-a456-426614174000" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "printerId": 1,
    "title": "Quarterly Report",
    "pages": 25
  }'
```

Response:
```json
{
  "id": 6,
  "userId": 1,
  "printerId": 1,
  "title": "Quarterly Report",
  "pages": 25,
  "status": "QUEUED",
  "createdAt": "2026-01-14T10:30:00Z"
}
```

```bash
# List all jobs
curl -X GET http://localhost:8080/api/jobs \
  -H "X-Tenant-Id: 123e4567-e89b-12d3-a456-426614174000"
```

Response:
```json
{
  "content": [
    {
      "id": 1,
      "userId": 1,
      "printerId": 1,
      "title": "Quarterly Report Q4 2023",
      "pages": 25,
      "status": "COMPLETED",
      "createdAt": "2026-01-12T10:00:00Z"
    }
  ],
  "totalElements": 5,
  "totalPages": 1,
  "size": 20,
  "number": 0
}
```

```bash
# Get a specific job by ID
curl -X GET http://localhost:8080/api/jobs/1 \
  -H "X-Tenant-Id: 123e4567-e89b-12d3-a456-426614174000"
```

Response:
```json
{
  "id": 1,
  "userId": 1,
  "printerId": 1,
  "title": "Quarterly Report Q4 2023",
  "pages": 25,
  "status": "COMPLETED",
  "createdAt": "2026-01-12T10:00:00Z"
}
```

### Filtering & Pagination

```
GET /api/jobs?status=COMPLETED&userId=1&page=0&size=10
```

Supports:
- `status` - Filter by job status (QUEUED, PRINTING, COMPLETED, FAILED)
- `userId` - Filter by user ID
- `printerId` - Filter by printer ID
- `page`, `size` - Standard Spring Data pagination

## Multi-Tenancy Implementation

### TenantInterceptor
- Runs on every request (before controller)
- Extracts `X-Tenant-Id` header
- Validates it's a valid UUID and exists in the database
- Returns 400 if missing, invalid, or unknown tenant

### TenantContext
- ThreadLocal storage of current tenant UUID
- Service layer reads tenant from context
- Automatically cleared after request completes

### Repository Layer
All queries include tenant scoping:
```java
findByTenantId(UUID tenantId, Pageable pageable)
findByTenantIdAndId(UUID tenantId, Long id)
```

## Project Structure

```
src/main/java/com/kalas/interview/printapp/
├── PrintAppApplication.java          # Main entry point
├── tenant/
│   ├── TenantContext.java            # ThreadLocal UUID storage
│   ├── TenantInterceptor.java        # Request interceptor
│   └── WebConfig.java                # Interceptor registration
├── domain/
│   ├── TenantEntity.java             # @Entity for tenant
│   ├── UserEntity.java               # @Entity for app_user
│   ├── PrinterEntity.java            # @Entity for printer
│   ├── PrintJobEntity.java           # @Entity for print_job
│   └── JobStatus.java                # Enum
├── repository/
│   ├── TenantRepository.java         # JpaRepository for tenant validation
│   ├── UserRepository.java           # JpaRepository
│   ├── PrinterRepository.java        # JpaRepository
│   └── PrintJobRepository.java       # JpaRepository + custom queries
├── service/
│   └── JobService.java               # Business logic
├── web/
│   ├── JobController.java            # REST controller
│   ├── dto/
│   │   ├── CreateJobRequest.java     # Request DTO
│   │   └── JobResponse.java          # Response DTO
│   └── error/
│       ├── ApiExceptionHandler.java  # @ControllerAdvice
│       └── ErrorResponse.java        # Error DTO
└── exception/
    ├── ResourceNotFoundException.java
    └── BadRequestException.java
```

## Database Migrations

Located in `src/main/resources/db/migration/`

- **V1__init.sql** - Creates 4 tables (tenant, app_user, printer, print_job) with foreign key constraints and indexes
- **V2__seed.sql** - Inserts demo tenant and sample data

Flyway runs automatically on startup.

## Error Handling

All errors return JSON:
```json
{
  "code": "ERROR_CODE",
  "message": "Human-readable message"
}
```

**Common Error Codes:**
- `MISSING_TENANT` - No X-Tenant-Id header (400)
- `INVALID_TENANT` - Invalid UUID format (400)
- `UNKNOWN_TENANT` - Tenant not found in database (400)
- `NOT_FOUND` - Resource not found or wrong tenant (404)
- `BAD_REQUEST` - Invalid request data (400)
- `VALIDATION_ERROR` - Field validation failed (400)


**Application runs on:** http://localhost:8080
**All endpoints require:** `X-Tenant-Id` header
**Demo tenant:** `123e4567-e89b-12d3-a456-426614174000`

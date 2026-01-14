# PrintApp - Print Job Management Service

A simple multi-tenant print job management service built with Spring Boot. Designed for interview demonstrations - candidates can orient themselves in 5
minutes.

## Purpose

This service manages print jobs across multiple tenants. Each tenant is isolated via a required `X-Tenant-Id` header. The service tracks users, printers,
and print jobs with basic CRUD operations and filtering.

## Tech Stack

- **Java 17**
- **Spring Boot 3.2** (MVC)
- **Spring Data JPA**
- **PostgreSQL**
- **Flyway** (database migrations)
- **Maven** (build tool)

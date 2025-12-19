# Workforce Scheduling Application

## Description
Spring Boot application that assigns employees to shifts based on skills, availability, and maximum weekly working hours.

## Features
- Employee, Shift, Availability management
- Automatic shift assignment
- JWT-secured REST APIs
- Third-party API integration with audit logging
- MySQL persistence
- Global exception handling

## Tech Stack
Java 8, Spring Boot, Spring Data JPA, Spring Security (JWT), MySQL

## Scheduling Logic
Employees are assigned to shifts if:
- Required skills match
- Employee is available
- Max weekly hours are not exceeded
- No overlapping shifts exist

If no employee is available, a scheduling conflict is returned.

## How to Run
1. Create database `workforce_db`
2. Configure `application.properties`
3. Run `mvn spring-boot:run`


# Employees Project

## Overview

This project is a backend application developed as a technical assignment to demonstrate skills in Java, Spring Boot, and data processing.

The main goal of the application is to process employee project assignments and calculate overlapping work periods between employees in order to identify the pair of employees who have worked together on common projects for the longest time.

The application exposes REST endpoints for file upload, data processing, and result retrieval.

---

## Prerequisites

To run this project locally, make sure you have the following installed:

- Docker
- Docker Compose
- Java 17+ (optional if running outside Docker)
- Maven (optional if running outside Docker)

---

## How to Run the Application

### 1. Start Docker Environment

Before running the application, Docker must be started, as the system depends on containerized services including the database.

Ensure Docker is running on your machine.

---

### 2. Build and Start All Services

The application is fully containerized and starts all required services automatically including application and PostgreSQL database.

Run:

```bash  
docker-compose up --build  
```

This command will:

- Build the Spring Boot application image
- Start the application container
- Start the PostgreSQL database container
- Apply database migrations automatically using Flyway

---

### 3. Access the Application

Once all services are running, the application will be available at:

`  
http://localhost:8080  
`

---

## Swagger and API Access

The application provides API documentation and testing capabilities through Swagger.

Once the application is running, Swagger UI can be accessed at:

```
http://localhost:8080/swagger-ui.html
```

This interface allows you to explore all available endpoints, view request and response models, and execute API calls directly from the browser without using external tools such as Postman.

---

## Architecture Notes

- Spring Boot is used as the main framework
- PostgreSQL is used as the relational database
- Flyway is used for database migrations
- Docker is used to containerize the full system
- REST API is used for file upload and processing
- CSV input is used as the main data source

---

## Database Migrations

Database schema is managed using Flyway.

Migration scripts are located in:

```  
src/main/resources/db/migration/  
```

They are automatically executed on application startup.

---

//

## Stopping the Application

To stop all running containers:

```bash  
docker-compose down  
```

---

## Purpose of the Project

This project is not a production system, but a demonstration of:

- Backend architecture design
- Data processing logic
- Clean code practices
- REST API design
- Dockerized development environment
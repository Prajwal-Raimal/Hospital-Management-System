# 🏥 Hospital Management System (HMS)

A backend REST API application built using **Java, Spring Boot, Spring Data JPA, Hibernate, and MySQL** to manage hospital operations, including patients, doctors, appointments, and billing.

The project follows a layered architecture and focuses on clean code, maintainability, data validation, exception handling, and comprehensive testing.

---

## 📌 Project Overview

The Hospital Management System provides RESTful APIs to simplify and manage essential hospital operations.

It allows users to manage patient and doctor records, schedule appointments, and handle billing information through structured API endpoints.

The application uses Spring Boot for backend development, MySQL for persistent data storage, and H2 in-memory database for automated testing.

## 🚀 Features

### 1. Patient Management
- Register new patients.
- Retrieve patient details.
- Update patient information.
- Delete patient records.
- Manage patient information with validation.

### 2. Doctor Management
- Register new doctors.
- Retrieve doctor details.
- Update doctor information.
- Delete doctor records.
- Manage doctor speciality and contact information.

### 3. Appointment Management
- Schedule appointments between patients and doctors.
- Retrieve appointment details.
- Retrieve appointments based on patient and doctor.
- Validate patient and doctor references.

### 4. Billing Management
- Generate bills for patients.
- Associate bills with appointments.
- Manage payment methods.
- Track payment status.
- Maintain billing information.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Programming Language |
| Spring Boot | Backend Framework |
| Spring Web | REST API Development |
| Spring Data JPA | Database Operations |
| Hibernate | ORM Framework |
| MySQL | Production Database |
| H2 Database | Testing Database |
| Maven | Dependency Management |
| JUnit 5 | Unit Testing |
| Mockito | Mocking Dependencies |
| MockMvc | Controller Layer Testing |
| SLF4J | Application Logging |
| Swagger / OpenAPI | API Documentation |

## 🏗️ Project Architecture

The application follows a layered architecture to separate responsibilities and improve maintainability.

```text
Client
  |
  v
Controller Layer
  |
  v
Service Layer
  |
  v
Repository Layer
  |
  v
Database (MySQL)
```

### Package Structure

```text
com.hms
│
├── controller
├── service
│   └── impl
├── repository
├── entity
├── dto
│   ├── request
│   └── response
├── mapper
├── exception
│
└── HospitalManagementSystemApplication.java
```

## 🧪 Testing

Testing is implemented to verify application functionality and business logic.

**Testing technologies:**
- JUnit 5
- Mockito
- Spring Boot Test
- MockMvc
- H2 In-Memory Database

**Testing coverage includes:**
- Service layer unit testing.
- Repository layer testing using `@DataJpaTest`.
- Controller layer testing using MockMvc.
- Positive and negative test scenarios.
- Exception handling and validation testing.

The test environment uses an H2 in-memory database, keeping automated tests independent of the production MySQL database.

## ⚙️ Installation and Setup

### Prerequisites

Make sure you have installed:

- JDK 21 or later.
- MySQL Server.
- Git.
- Maven (optional when using Maven Wrapper).

### Step 1: Clone the Repository

```bash
git clone https://github.com/Prajwal-Raimal/Hospital-Management-System.git
```

### Step 2: Navigate to the Project

```bash
cd Hospital-Management-System
```

### Step 3: Create MySQL Database

```sql
CREATE DATABASE hospital_management_system;
```

### Step 4: Configure Database Credentials

Open `src/main/resources/application.properties` and configure:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/hospital_management_system
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

Set your MySQL credentials using environment variables.

### Step 5: Run the Application

Using Maven:

```bash
mvn spring-boot:run
```

Using Maven Wrapper on Windows:

```bash
mvnw.cmd spring-boot:run
```

### Step 6: Run Tests

```bash
mvn test
```

Or on Windows:

```bash
mvnw.cmd test
```

## 🔗 API Modules

| Module | Operations |
|---|---|
| Patient | Create, Read, Update, Delete |
| Doctor | Create, Read, Update, Delete |
| Appointment | Create, Read, Filter |
| Bill | Create, Read, Update, Delete (as implemented) |

For detailed endpoint information, refer to the controller classes and API documentation.

## 📂 Database Configuration

**Development Database:**
- MySQL
- Database: `hospital_management_system`

**Testing Database:**
- H2 In-Memory Database
- Database: `hms_test_db`
- Hibernate DDL: `create-drop`

Separate configurations are maintained for development and testing environments.

## 🎯 Learning Outcomes

Through this project, I gained practical experience in:

- Developing RESTful APIs using Spring Boot.
- Implementing layered architecture.
- Understanding JPA entity relationships.
- Performing database operations using Spring Data JPA.
- Implementing DTOs and entity mapping.
- Handling exceptions and request validation.
- Writing unit and integration tests.
- Using Mockito for dependency mocking.
- Managing multiple database environments.
- Maintaining a structured Maven project.

## 🔮 Future Enhancements

- Authentication and authorization using Spring Security.
- Role-based access control for Admin, Doctors, and Staff.
- Pagination and sorting.
- Appointment availability management.
- Advanced reporting and analytics.
- Deployment to a cloud platform.

## 👨‍💻 Author

**Prajwal Raimal**

Java Backend Developer | Java | Spring Boot | REST APIs | Hibernate | MySQL

- GitHub: [Prajwal-Raimal](https://github.com/Prajwal-Raimal)
- LinkedIn: [Connect with me on LinkedIn](https://www.linkedin.com/in/prajwal-raimal-9848b0294/)

---

⭐ If you find this project useful, consider giving it a star!

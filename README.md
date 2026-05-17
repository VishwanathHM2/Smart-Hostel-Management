# 🏨 Smart Hostel Management System

A full-featured, production-ready **Hostel Management System** built with **Java 17 + Spring Boot 3 + MySQL + Thymeleaf + Bootstrap 5**.

---

## 📋 Table of Contents
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Quick Setup](#quick-setup)
- [Database Setup](#database-setup)
- [Running the Application](#running-the-application)
- [Demo Credentials](#demo-credentials)
- [API Documentation](#api-documentation)
- [Architecture Overview](#architecture-overview)
- [Module Breakdown](#module-breakdown)

---

## ✅ Features

### Admin Panel
- 📊 Real-time dashboard with charts (rooms, attendance, fees)
- 👥 Full student management (add, edit, checkout, room allocation)
- 🚪 Room management (add, edit, delete, occupancy tracking)
- 📣 Complaint management with resolution workflow
- 📅 Daily attendance marking with bulk support
- 💰 Fee tracking, payment recording, receipt generation
- 📢 Announcement management

### Student Portal
- 🏠 Personalised dashboard with charts
- 📋 Profile view with room details
- 🗓️ Attendance history and percentage
- 📝 Raise & track complaints
- 💳 View fee history and pending dues

### System
- 🔐 Spring Security with BCrypt (role-based: ADMIN / STUDENT)
- 📡 REST API (`/api/v1/**`) for all modules
- ✅ JUnit 5 + Mockito unit tests
- 🛡️ CSRF protection, session management
- 📦 Clean MVC layered architecture

---

## 🛠 Tech Stack

| Layer          | Technology                              |
|----------------|-----------------------------------------|
| Language       | Java 17                                 |
| Framework      | Spring Boot 3.2                         |
| Security       | Spring Security 6 + BCrypt              |
| Persistence    | Spring Data JPA + Hibernate + JDBC      |
| Database       | MySQL 8.x                               |
| Frontend       | Thymeleaf + Bootstrap 5 + Chart.js      |
| Build Tool     | Maven                                   |
| Testing        | JUnit 5 + Mockito                       |
| Logging        | SLF4J + Logback                         |

---

## 📁 Project Structure

```
smart-hostel-management/
├── src/
│   ├── main/
│   │   ├── java/com/hostel/
│   │   │   ├── SmartHostelApplication.java       ← Entry point
│   │   │   ├── config/
│   │   │   │   └── SecurityConfig.java           ← Spring Security config
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java           ← Login / Register
│   │   │   │   ├── AdminController.java          ← All admin pages
│   │   │   │   ├── StudentController.java        ← Student portal pages
│   │   │   │   └── ApiController.java            ← REST API endpoints
│   │   │   ├── dto/
│   │   │   │   ├── RegisterDTO.java
│   │   │   │   ├── StudentDTO.java
│   │   │   │   ├── RoomDTO.java
│   │   │   │   ├── ComplaintDTO.java
│   │   │   │   ├── FeeDTO.java
│   │   │   │   └── DashboardStatsDTO.java
│   │   │   ├── entity/
│   │   │   │   ├── User.java
│   │   │   │   ├── Student.java
│   │   │   │   ├── Room.java
│   │   │   │   ├── Complaint.java
│   │   │   │   ├── Attendance.java
│   │   │   │   ├── Fee.java
│   │   │   │   ├── Visitor.java
│   │   │   │   ├── Announcement.java
│   │   │   │   └── LeaveRequest.java
│   │   │   ├── exception/
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   ├── DuplicateResourceException.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── StudentRepository.java
│   │   │   │   ├── RoomRepository.java
│   │   │   │   ├── ComplaintRepository.java
│   │   │   │   ├── AttendanceRepository.java
│   │   │   │   ├── FeeRepository.java
│   │   │   │   ├── VisitorRepository.java
│   │   │   │   ├── AnnouncementRepository.java
│   │   │   │   └── LeaveRequestRepository.java
│   │   │   ├── security/
│   │   │   │   └── CustomUserDetailsService.java
│   │   │   └── service/
│   │   │       ├── UserService.java (interface)
│   │   │       ├── StudentService.java (interface)
│   │   │       ├── RoomService.java (interface)
│   │   │       ├── ComplaintService.java (interface)
│   │   │       ├── AttendanceService.java (interface)
│   │   │       ├── FeeService.java (interface)
│   │   │       ├── VisitorService.java (interface)
│   │   │       ├── LeaveRequestService.java (interface)
│   │   │       └── impl/
│   │   │           ├── UserServiceImpl.java
│   │   │           ├── StudentServiceImpl.java
│   │   │           ├── RoomServiceImpl.java
│   │   │           ├── ComplaintServiceImpl.java
│   │   │           ├── AttendanceServiceImpl.java
│   │   │           ├── FeeServiceImpl.java
│   │   │           ├── VisitorServiceImpl.java
│   │   │           ├── LeaveRequestServiceImpl.java
│   │   │           └── DashboardService.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── schema.sql
│   │       ├── data.sql
│   │       ├── static/
│   │       │   ├── css/main.css
│   │       │   └── js/main.js
│   │       └── templates/
│   │           ├── auth/login.html
│   │           ├── auth/register.html
│   │           ├── common/layout.html
│   │           ├── admin/dashboard.html
│   │           ├── admin/students.html
│   │           ├── admin/student-form.html
│   │           ├── admin/rooms.html
│   │           ├── admin/room-form.html
│   │           ├── admin/complaints.html
│   │           ├── admin/complaint-detail.html
│   │           ├── admin/attendance.html
│   │           ├── admin/fees.html
│   │           ├── admin/student-fees.html
│   │           ├── admin/announcements.html
│   │           ├── student/dashboard.html
│   │           ├── student/profile.html
│   │           ├── student/complaints.html
│   │           ├── student/fees.html
│   │           ├── student/attendance.html
│   │           └── error/error.html
│   └── test/java/com/hostel/service/
│       ├── StudentServiceTest.java
│       ├── ComplaintServiceTest.java
│       ├── RoomServiceTest.java
│       └── AttendanceServiceTest.java
└── pom.xml
```

---

## ⚡ Quick Setup

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.x
- Git

### 1. Clone the Repository
```bash
git clone https://github.com/yourusername/smart-hostel-management.git
cd smart-hostel-management
```

### 2. Configure the Database
Open `src/main/resources/application.properties` and update:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/smart_hostel_db?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD_HERE
```

---

## 🗄 Database Setup

### Step 1 – Create the Database
```sql
CREATE DATABASE smart_hostel_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### Step 2 – Run the Schema
```bash
mysql -u root -p smart_hostel_db < src/main/resources/schema.sql
```

### Step 3 – Load Sample Data
```bash
mysql -u root -p smart_hostel_db < src/main/resources/data.sql
```

> **Note:** `spring.jpa.hibernate.ddl-auto=update` will auto-manage tables. For production, use `validate`.

---

## ▶ Running the Application

```bash
# Build
mvn clean package -DskipTests

# Run
mvn spring-boot:run

# Or run the jar
java -jar target/smart-hostel-management-1.0.0.jar
```

Visit: **http://localhost:8080/auth/login**

---

## 🔑 Demo Credentials

| Role    | Username   | Password   |
|---------|------------|------------|
| Admin   | `admin`    | `admin123` |
| Student | `john.doe` | `student123` |
| Student | `jane.smith` | `student123` |

---

## 📡 API Documentation

Base URL: `http://localhost:8080/api/v1`

### Authentication
All API endpoints require a valid session cookie (login via web UI first).

### Students
| Method | Endpoint               | Description           |
|--------|------------------------|-----------------------|
| GET    | `/students`            | Get all students      |
| GET    | `/students/{id}`       | Get student by ID     |
| PUT    | `/students/{id}`       | Update student        |

### Rooms
| Method | Endpoint               | Description           |
|--------|------------------------|-----------------------|
| GET    | `/rooms`               | Get all rooms         |
| GET    | `/rooms/available`     | Get available rooms   |
| GET    | `/rooms/{id}`          | Get room by ID        |
| POST   | `/rooms`               | Create room           |
| PUT    | `/rooms/{id}`          | Update room           |

### Complaints
| Method | Endpoint                      | Description              |
|--------|-------------------------------|--------------------------|
| GET    | `/complaints`                 | Get all complaints       |
| GET    | `/complaints/student/{id}`    | Get by student           |
| POST   | `/complaints`                 | Raise complaint          |
| PUT    | `/complaints/{id}/status`     | Update status            |

### Attendance
| Method | Endpoint                       | Description              |
|--------|--------------------------------|--------------------------|
| GET    | `/attendance/student/{id}`     | Get student attendance   |
| POST   | `/attendance`                  | Mark attendance          |

### Fees
| Method | Endpoint               | Description              |
|--------|------------------------|--------------------------|
| GET    | `/fees/student/{id}`   | Get student fees         |
| POST   | `/fees`                | Create fee record        |
| POST   | `/fees/{id}/pay`       | Record payment           |

### Dashboard
| Method | Endpoint               | Description              |
|--------|------------------------|--------------------------|
| GET    | `/dashboard/stats`     | Get dashboard statistics |

---

## 🏗 Architecture Overview

```
Browser / REST Client
        │
        ▼
┌──────────────────────┐
│   Controller Layer   │  ← Handles HTTP requests & responses
│  (MVC + REST APIs)   │
└──────────┬───────────┘
           │
           ▼
┌──────────────────────┐
│   Service Layer      │  ← Business logic, transactions
│   (Interfaces + Impl)│
└──────────┬───────────┘
           │
           ▼
┌──────────────────────┐
│  Repository Layer    │  ← Spring Data JPA queries
│  (JPA Repositories)  │
└──────────┬───────────┘
           │
           ▼
┌──────────────────────┐
│    MySQL Database    │  ← Persistent storage
└──────────────────────┘
```

**Security Flow:**
```
Request → Spring Security Filter Chain
        → CustomUserDetailsService
        → BCrypt Password Verification
        → Role-Based Access (ADMIN / STUDENT)
        → Controller
```

---

## 📦 Module Breakdown

| Module         | Description                                                         |
|----------------|---------------------------------------------------------------------|
| Auth           | BCrypt login, registration, session management, role-based redirect |
| Student Mgmt   | CRUD, room allocation, search/pagination, profile management        |
| Room Mgmt      | Add/edit/delete rooms, occupancy tracking, availability status      |
| Complaint Mgmt | Raise complaints, category/priority system, admin resolution flow   |
| Attendance     | Daily marking, bulk marking, percentage calculator, history         |
| Fee Mgmt       | Fee creation, payment recording, receipt generation, overdue alerts |
| Visitor Mgmt   | Check-in/out, approval workflow, visitor history                    |
| Announcements  | Create/manage hostel-wide announcements by type and audience        |
| Leave Requests | Student leave application, admin approval/rejection workflow        |
| REST API       | Full JSON API for all modules (`/api/v1/**`)                        |
| Unit Tests     | JUnit 5 + Mockito tests for all service layers                      |

---

## 🚀 Interview Tips

This project demonstrates:
- **MVC Architecture** — Clean separation of concerns
- **Spring Security** — Role-based access, CSRF, session management
- **Spring Data JPA** — Custom JPQL queries, pagination, relationships
- **REST API Design** — Consistent endpoints with proper HTTP methods
- **Exception Handling** — Global handler with custom exceptions
- **DTO Pattern** — Separation of entities from API/UI layers
- **Service Layer** — Business logic with `@Transactional`
- **Unit Testing** — Mockito mocks, assertion patterns

---

*Built with ❤️ for Java Full Stack Engineer placements.*

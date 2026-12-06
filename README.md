# 🌱 Krushi Saheli – Agricultural Employment Marketplace

### Growing Together. Empowering Agriculture.

**Krushi Saheli** is an AgriTech employment marketplace designed to connect farmers with agricultural workers through a centralized digital platform. It simplifies agricultural job discovery, recruitment, application management, and employment coordination while bringing greater accessibility and transparency to agricultural employment.

The platform provides role-based functionality for farmers, workers, and administrators, helping streamline the agricultural hiring process through a modern web application.

---

## 📌 Table of Contents

- [Overview](#-overview)
- [Problem Statement](#-problem-statement)
- [Our Solution](#-our-solution)
- [Key Features](#-key-features)
- [Technology Stack](#-technology-stack)
- [System Architecture](#-system-architecture)
- [Project Structure](#-project-structure)
- [Getting Started](#-getting-started)
- [Backend Setup](#-backend-setup)
- [Frontend Setup](#-frontend-setup)
- [Testing](#-testing)
- [Security](#-security)
- [Future Enhancements](#-future-enhancements)
- [Author](#-author)

---

## 🌾 Overview

Agriculture depends heavily on the availability of skilled and reliable workers. However, finding suitable agricultural employment and managing recruitment can be challenging when the process depends on informal communication and disconnected networks.

Krushi Saheli aims to bridge this gap by providing a dedicated digital platform where:

- Farmers can create and manage agricultural job opportunities.
- Agricultural workers can discover suitable jobs and apply.
- Both parties can manage employment-related activities.
- Administrators can monitor platform activity and manage users.

The application follows a modular backend architecture using Spring Boot and a React-based frontend.

## ❗ Problem Statement

Traditional agricultural recruitment often faces challenges such as:

- Difficulty finding available agricultural workers.
- Limited access to organized agricultural job opportunities.
- Lack of a centralized application and recruitment process.
- Challenges in tracking attendance and employment activities.
- Limited transparency in managing worker-farmer interactions.

## 💡 Our Solution

Krushi Saheli provides a centralized agricultural employment marketplace that digitizes important recruitment and employment workflows.

By combining secure authentication, role-based access, job management, application tracking, attendance management, reviews, notifications, and administrative tools, the platform aims to make agricultural employment more organized and accessible.

---

## ✨ Key Features

### 👨‍🌾 Farmer Module

- Farmer registration and authentication.
- Farmer profile management.
- Agricultural job creation and management.
- Job updates, closure, and cancellation.
- View and manage worker applications.
- Employment management.
- Attendance tracking.
- Payment management.
- Worker reviews and feedback.

### 👷 Agricultural Worker Module

- Worker registration and authentication.
- Worker profile management.
- Skills and professional information management.
- Browse and search agricultural job opportunities.
- Filter and sort job listings.
- Apply for available jobs.
- Track application-related activities.
- Employment and attendance-related workflows.
- Receive notifications.

### 🛡️ Admin Module

- Administrative dashboard and analytics.
- User management.
- Job management.
- Application management.
- Platform activity monitoring.
- Administrative activity logs.
- Complaint management.

### ⚙️ Platform Features

- JWT-based authentication.
- Role-based access control.
- RESTful API architecture.
- Pagination, filtering, and sorting.
- Input validation and structured error handling.
- MySQL database persistence.
- Modular backend organization.
- Service-layer unit testing.

---

## 🛠️ Technology Stack

| Category | Technologies |
|---|---|
| Backend | Java 21, Spring Boot |
| Security | Spring Security, JWT |
| Backend Architecture | REST APIs, Layered Architecture |
| ORM | Spring Data JPA, Hibernate |
| Database | MySQL |
| Frontend | React.js, JavaScript |
| Frontend Build Tool | Vite |
| Styling | Tailwind CSS |
| HTTP Client | Axios |
| UI Components | Lucide React, Framer Motion |
| Data Visualization | Recharts |
| Testing | JUnit 5, Mockito |
| Build Tool | Maven |
| Version Control | Git, GitHub |

---

## 🏗️ System Architecture

Krushi Saheli follows a modular, layered backend architecture with a separate React frontend.

```mermaid
flowchart TD
    A[React Frontend] --> B[REST API Layer]
    B --> C[Spring Security and JWT]
    C --> D[Controller Layer]
    D --> E[Service Layer]
    E --> F[Repository Layer]
    F --> G[(MySQL Database)]
```

### Backend Architecture

The backend is organized into separate layers to improve maintainability, separation of concerns, and scalability.

- **Controller Layer:** Handles incoming HTTP requests and API responses.
- **Service Layer:** Contains application business logic.
- **Repository Layer:** Manages database operations through Spring Data JPA.
- **Entity Layer:** Represents database entities.
- **Security Layer:** Handles authentication and authorization.

The backend is organized into feature-based modules, including authentication, users, farmers, workers, jobs, applications, employment, attendance, payments, reviews, notifications, locations, complaints, and administration.

---

## 📁 Project Structure

```text
Krushi-Saheli/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/krushisaheli/
│   │   │       ├── config/
│   │   │       ├── security/
│   │   │       ├── auth/
│   │   │       ├── user/
│   │   │       ├── farmer/
│   │   │       ├── worker/
│   │   │       ├── job/
│   │   │       ├── application/
│   │   │       ├── employment/
│   │   │       ├── attendance/
│   │   │       ├── payment/
│   │   │       ├── review/
│   │   │       ├── notification/
│   │   │       ├── location/
│   │   │       ├── complaint/
│   │   │       └── admin/
│   │   │
│   │   └── resources/
│   │       └── application-example.properties
│   │
│   └── test/
│       └── java/
│
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── assets/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── services/
│   │   └── ...
│   ├── package.json
│   └── vite.config.js
│
├── .gitignore
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

---

## 🚀 Getting Started

Follow these instructions to run Krushi Saheli locally.

### Prerequisites

Make sure the following software is installed:

- Java Development Kit (JDK) 21 or compatible version.
- Node.js and npm.
- MySQL Server.
- Git.

### 1. Clone the Repository

```bash
git clone https://github.com/vaishnaviG0306/Krushi-Saheli.git
cd Krushi-Saheli
```

### 2. Backend Setup

**Step 1: Configure the database**

Create a MySQL database:

```sql
CREATE DATABASE krushi_saheli;
```

**Step 2: Configure application properties**

Create a local configuration file at:

```text
src/main/resources/application.properties
```

Use the example configuration in `src/main/resources/application-example.properties` as a reference.

Update your local MySQL username, password, and JWT secret.

Do not commit your actual credentials or secret keys to GitHub.

**Step 3: Run the Spring Boot application**

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS/Linux:

```bash
./mvnw spring-boot:run
```

The backend runs on:

```text
http://localhost:8080
```

### 3. Frontend Setup

Open a separate terminal:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the development server:

```bash
npm run dev
```

Vite will display the local frontend URL in the terminal, typically:

```text
http://localhost:5173
```

---

## 🧪 Testing

The backend uses JUnit 5 and Mockito for service-layer unit testing.

The test suite covers business logic across multiple application modules.

Run backend tests using:

**Windows:**

```powershell
.\mvnw.cmd test
```

**macOS/Linux:**

```bash
./mvnw test
```

The project has achieved **306 passing service unit tests across 24 service classes** in the reported test run.

---

## 🔐 Security

Security is an important part of Krushi Saheli.

Implemented security mechanisms include:

- JWT-based authentication.
- Role-based authorization.
- Spring Security integration.
- Request validation.
- Centralized exception handling.
- Separation of local configuration from committed source code.
- Git ignore rules for sensitive configuration files.

**Important:** Configure database credentials and JWT secrets locally. Never expose private credentials in public repositories.

---

## 🔮 Future Enhancements

Potential enhancements to extend the platform include:

- Cloud deployment and production infrastructure.
- Mobile-friendly experience and dedicated mobile application.
- Real-time communication between farmers and workers.
- Location-based job recommendations.
- Multilingual support for regional accessibility.
- Advanced analytics and reporting.
- Integration with secure online payment gateways.
- Automated job recommendations.

---

## 🎯 Project Goals

Krushi Saheli aims to contribute to agricultural digital transformation by:

- Making agricultural employment opportunities easier to discover.
- Connecting farmers and workers through a centralized platform.
- Improving recruitment and employment management workflows.
- Encouraging technology adoption in the agricultural sector.

---

## 👩‍💻 Author

**Vaishnavi Gawali**

B.Tech – Computer Science and Engineering

- GitHub: [@vaishnaviG0306](https://github.com/vaishnaviG0306)
- LinkedIn: [Vaishnavi Gawali](https://linkedin.com/in/vaishnavi-g-ab79563a1)

---

## ⭐ Support

If you find this project interesting, consider giving the repository a star!

**Krushi Saheli – Growing Together. Empowering Agriculture.** 🌱

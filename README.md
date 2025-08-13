# Leave Management System (Spring Boot + JWT Security)

## 📌 Overview
This is an **MVP Leave Management System** designed for a startup with 50 employees.  
It supports:
- Adding employees (with role-based access)
- Applying, approving, and rejecting leave requests
- Tracking leave balances for each employee
- **JWT Authentication & Role-Based Authorization**
- Secure password storage using **BCrypt**
- HR-only employee creation

---

## 🚀 Features
- **Employee Management**
    - HR can add employees with default leave allocations
    - Passwords stored securely (BCrypt)
- **Leave Management**
    - Employees can apply for leave
    - HR can approve/reject leave requests
    - Leave balances updated automatically
- **Authentication & Security**
    - JWT-based authentication
    - Role-based access (HR, EMPLOYEE)
    - Secured API endpoints

---

## 🏗 Architecture
- **Backend:** Spring Boot 3.x
- **Security:** Spring Security, JWT
- **Database:** MySQL
- **Build Tool:** Maven
- **Java Version:** 17+

---
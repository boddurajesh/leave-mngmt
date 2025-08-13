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



## ⚙️ Setup Steps

### 1. Clone Repository
```bash
https://github.com/boddurajesh/leave-mngmt.git
cd leave-mngmt



## 2. Configure Database
##  Create a MySQL database:

sql
Copy
Edit
CREATE DATABASE leave_mgmt;
Update application.properties:

properties
spring.datasource.url=jdbc:mysql://localhost:3306/leave_mgmt
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.jpa.hibernate.ddl-auto=update



## 3. Build and Run
mvn clean install
mvn spring-boot:run


## 4. Access Application
API base URL: http://localhost:8080
Default seeded HR account:
{
  "email": "admin@local",
  "password": "admin123"
}




## 📜 Assumptions
Every employee has a default leave balance assigned on creation.
HR role is required to create new employees and approve/reject leaves.
Passwords are never stored in plain text — always encrypted with BCrypt.
JWT tokens expire after a fixed duration for security.
Only future-dated leaves can be applied.



## 🔍 Edge Cases Handled
Cannot apply leave with end date before start date.
Cannot apply leave before employee joining date.
Rejects duplicate emails during employee creation.
Unauthorized users cannot access restricted endpoints.
Returns appropriate HTTP error codes for invalid actions.



 ## Potential Improvements
Add email notifications for leave status updates.
Add leave history report generation (PDF/Excel).
Add Swagger/OpenAPI documentation for better API discovery.
Support partial leave days (half-day leave).
Implement pagination & sorting for leave lists.
Frontend integration (React/Angular) for better user experience.



## 📡 API Endpoints
Authentication
Method	Endpoint	Description
POST	/api/auth/login	Authenticate & get JWT token
POST	/api/auth/register	Register new employee


## Login Request

{
  "email": "admin@local",
  "password": "admin123"
}


## Login Response

{
  "token": "eyJhbGciOiJIUzI1NiIs..."
}


## Employee Management
Method	Endpoint	Role Required	Description
POST	/api/employees	HR	Create a new employee
GET	/api/employees	HR	Get all employees
GET	/api/employees/{id}	HR/EMPLOYEE	Get employee by ID



## Leave Management
Method	Endpoint	Role Required	Description
POST	/api/leaves/apply	EMPLOYEE	Apply for leave
GET	/api/leaves/my	EMPLOYEE	Get my leave requests
PUT	/api/leaves/{id}/approve	HR	Approve leave request
PUT	/api/leaves/{id}/reject



## Apply Leave Request

{
  "startDate": "2025-08-15",
  "endDate": "2025-08-20",
  "leaveType": "ANNUAL",
  "reason": "Vacation trip"
}


## login screenshot
![img.png](img.png)


## create new employee
![img_1.png](img_1.png)








# SecureGate: Zero Trust Access Control and Cybersecurity Monitoring Dashboard

SecureGate is a Java Full Stack + ReactJS cybersecurity monitoring application that implements a Zero Trust access-control workflow. It validates user identity, role permissions, device trust status, protected resource sensitivity, and contextual risk score before allowing, denying, or requiring step-up authentication for access requests.

The application provides a centralized dashboard for monitoring users, devices, access requests, security alerts, audit logs, and high-risk activities.

---

## Project Description

This project is designed as a full-stack cybersecurity application using **Java Spring Boot** for the backend and **ReactJS** for the frontend. It demonstrates secure authentication, role-based authorization, risk-based access decisions, alert generation, and audit logging in a Zero Trust-style architecture.

Instead of granting access only based on username and password, the system evaluates multiple factors:

- Who is the user?
- What role does the user have?
- Which device is being used?
- Is the device trusted, untrusted, or blocked?
- What protected resource is being requested?
- How sensitive is the resource?
- What is the calculated risk score?
- Should access be allowed, denied, or require step-up authentication?

---

## Key Features

- JWT-based login and authentication
- Spring Security-based protected APIs
- Role-Based Access Control for Admin, Analyst, User, and Auditor roles
- User management with block and unblock functionality
- Device management with trusted, untrusted, and blocked device status
- Protected resource management with sensitivity levels
- Zero Trust access request workflow
- Risk scoring engine
- Access decision engine
- Allow, Deny, and Step-Up Authentication decisions
- OTP-based demo step-up authentication
- Automated alert generation for suspicious or high-risk activity
- Audit logging for login, access, OTP, and security events
- Dashboard statistics and visual analytics
- ReactJS sidebar navigation with protected routes
- CSV export for audit logs
- H2 in-memory database for quick testing
- MySQL-ready backend configuration

---

## Tech Stack

### Frontend

- ReactJS
- Vite
- React Router DOM
- Axios
- Recharts
- HTML
- CSS

### Backend

- Java
- Spring Boot
- Spring Web
- Spring Security
- Spring Data JPA
- Hibernate
- JWT
- BCrypt Password Encoder
- Lombok

### Database

- H2 Database for demo/testing
- MySQL-ready configuration

### Tools

- Maven
- npm
- VS Code
- Postman
- Git and GitHub

---

## Project Folder Structure

```text
zero-trust-fullstack-codebase-v2/
│
├── backend/
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com/zerotrust/dashboard/
│           │       ├── config/
│           │       ├── controller/
│           │       ├── dto/
│           │       ├── model/
│           │       │   ├── entity/
│           │       │   └── enums/
│           │       ├── repository/
│           │       ├── security/
│           │       ├── service/
│           │       └── ZeroTrustDashboardApplication.java
│           │
│           └── resources/
│               └── application.properties
│
├── frontend/
│   ├── package.json
│   ├── index.html
│   └── src/
│       ├── main.jsx
│       └── style.css
│
├── README.md
└── .gitignore
```

---

## Main Application Workflow

```text
User Login
   ↓
JWT Authentication
   ↓
Role-Based Authorization
   ↓
User Requests Access to a Protected Resource
   ↓
Backend Checks User + Role + Device + Resource
   ↓
Risk Scoring Engine Calculates Risk
   ↓
Decision Engine Makes Access Decision
   ↓
ALLOW / DENY / STEP_UP_AUTH
   ↓
Audit Log Is Stored
   ↓
Alert Is Generated If Suspicious
   ↓
Dashboard Updates Security Statistics
```

---

## User Roles

| Role | Description |
|---|---|
| ADMIN | Full access to users, devices, resources, alerts, audit logs, and dashboard |
| ANALYST | Can monitor alerts, logs, dashboard, and suspicious activity |
| USER | Can request access to protected resources |
| AUDITOR | Can view audit logs and reports |

---

## Access Decision Logic

The access decision engine evaluates risk and policy conditions.

| Condition | Decision |
|---|---|
| Low risk + allowed role + trusted device | ALLOW |
| Medium risk | STEP_UP_AUTH |
| High risk | DENY |
| Blocked user | DENY |
| Blocked device | DENY |
| Wrong role | DENY |
| Critical resource + untrusted device | DENY |

---

## Risk Scoring Factors

The risk score is calculated using several factors:

| Factor | Risk Impact |
|---|---|
| Blocked user | Very high risk |
| Blocked device | Very high risk |
| Untrusted device | Increases risk |
| Trusted device | Reduces risk |
| Failed login attempts | Increases risk |
| High or critical resource sensitivity | Increases risk |
| Role mismatch | Increases risk |
| Unusual access time | Increases risk |

Risk levels:

| Score Range | Risk Level |
|---|---|
| 0–30 | LOW |
| 31–70 | MEDIUM |
| 71–100 | HIGH |

---

## Demo Credentials

Use these accounts after starting the backend and frontend:

| Role | Email | Password |
|---|---|---|
| Admin | admin@zt.com | admin123 |
| Analyst | analyst@zt.com | analyst123 |
| User | user@zt.com | user123 |

---

## Prerequisites

Before running the project, install:

- Java JDK 17 or above
- Apache Maven
- Node.js
- npm
- VS Code or another IDE

Check versions:

```bash
java -version
javac -version
mvn -version
node -v
npm -v
```

---

## Backend Setup

Open a terminal and go to the backend folder:

```bash
cd backend
```

Run the Spring Boot backend:

```bash
mvn clean spring-boot:run
```

If successful, you should see:

```text
Tomcat started on port 8080
Started ZeroTrustDashboardApplication
```

Backend URL:

```text
http://localhost:8080
```

---

## Frontend Setup

Open another terminal and go to the frontend folder:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Run the frontend:

```bash
npm run dev
```

Frontend URL:

```text
http://localhost:5173
```

---

## H2 Database Console

The backend uses H2 in-memory database by default.

Open:

```text
http://localhost:8080/h2-console
```

Use these details:

```text
JDBC URL: jdbc:h2:mem:zerotrustdb
Username: sa
Password: 
```

Leave the password blank.

---

## Main API Endpoints

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Login and receive JWT token |

### Users

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/users` | Get all users |
| PUT | `/api/users/{id}/block` | Block a user |
| PUT | `/api/users/{id}/unblock` | Unblock a user |
| PUT | `/api/users/{id}/roles` | Update user roles |

### Devices

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/devices` | Get all devices |
| GET | `/api/devices/user/{id}` | Get devices by user |
| POST | `/api/devices/register` | Register a device |
| PUT | `/api/devices/{id}/trust` | Mark device as trusted |
| PUT | `/api/devices/{id}/block` | Block a device |

### Protected Resources

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/resources` | Get all resources |
| POST | `/api/resources` | Add a protected resource |
| PUT | `/api/resources/{id}` | Update a resource |
| DELETE | `/api/resources/{id}` | Delete a resource |

### Access Requests

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/access/request` | Submit an access request |
| POST | `/api/access/verify-otp` | Verify OTP for step-up authentication |
| GET | `/api/access/all` | Get all access requests |
| GET | `/api/access/my/{userId}` | Get access requests by user |

### Alerts

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/alerts` | Get all alerts |
| PUT | `/api/alerts/{id}/status` | Update alert status |

### Audit Logs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/audit-logs` | Get all audit logs |

### Dashboard

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/dashboard/stats` | Get dashboard statistics |

---

## Frontend Pages

| Page | Description |
|---|---|
| Login Page | User login using demo credentials |
| Dashboard | Security overview with statistics and charts |
| Request Access | User requests access to protected resources |
| Devices | View, register, trust, and block devices |
| Users | View, block, and unblock users |
| Resources | Add and view protected resources |
| Alerts | View and update security alerts |
| Audit Logs | View and export audit logs |

---

## Switching from H2 to MySQL

By default, the project uses H2 for quick testing.

To use MySQL, create a database:

```sql
CREATE DATABASE zero_trust_dashboard;
```

Then update `backend/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/zero_trust_dashboard
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
spring.jpa.hibernate.ddl-auto=update
```

Then restart the backend:

```bash
mvn clean spring-boot:run
```

---

## Troubleshooting

### Maven is not recognized

If this appears:

```text
'mvn' is not recognized as an internal or external command
```

Install Apache Maven and add Maven `bin` folder to system PATH.

Example Maven path:

```text
C:\Program Files\Apache\Maven\apache-maven-3.9.15\bin
```

Then restart VS Code.

---

### Backend is running but frontend cannot login

Check that backend is running on:

```text
http://localhost:8080
```

Also check that frontend is running on:

```text
http://localhost:5173
```

The backend CORS setting allows frontend requests from `http://localhost:5173`.

---

### Port 8080 already in use

Stop the process using port 8080 or change backend port in `application.properties`:

```properties
server.port=8081
```

If changing the backend port, also update frontend API base URL in `frontend/src/main.jsx`.

---

### Port 5173 already in use

Vite may start frontend on another available port. Use the port shown in terminal.

---

### Blank page after frontend changes

Stop the frontend and restart:

```bash
Ctrl + C
npm run dev
```

Then hard refresh the browser:

```text
Ctrl + Shift + R
```

---

## Suggested Future Enhancements

- Email-based OTP instead of demo OTP display
- OAuth2 login support
- SSO integration
- SAML and OpenID Connect support
- WebSocket-based live alerts
- PDF security reports
- Docker Compose setup
- AWS deployment using EC2/RDS/S3
- CloudWatch-style monitoring integration
- ML-based anomaly detection
- More advanced device fingerprinting
- Real-time suspicious activity detection

---

## Resume One-Line Description

Developed a Java Spring Boot and ReactJS-based Zero Trust cybersecurity dashboard that validates user identity, device trust, resource sensitivity, and risk score to enable secure access decisions, alerts, audit logs, and centralized monitoring.

---

## Author

Sneha Chakraborty

---

## License

This project is created for academic, portfolio, and learning purposes.

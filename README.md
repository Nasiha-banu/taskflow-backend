# TaskFlow Backend

TaskFlow Backend is the Spring Boot REST API for a full-stack Team Project & Task Management Application.

The backend manages authentication, authorization, workspaces, projects, tasks, team members, task progress, history, email notifications, and password recovery.

---

## Project Overview

TaskFlow allows Admins and Team Members to collaborate on projects and tasks.

### Roles

- ADMIN
- MEMBER

### Main workflow

```text
Admin
  ↓
Workspace
  ↓
Projects
  ↓
Tasks
  ↓
Assigned Member
```

---

## Features

### Admin Features

- Admin registration
- Workspace creation
- Email verification
- Secure login
- JWT authentication
- Create projects
- View projects
- Create tasks
- Assign tasks to team members
- Set task priority
- Set task deadline
- Update task details
- Update task status
- Delete tasks
- Invite team members
- View workspace members
- View project tasks
- View member progress updates
- View task activity history
- View deadline changes
- Profile management
- Password reset

### Team Member Features

- Register through an invitation
- Email verification
- Secure login
- View assigned tasks
- View project information
- View task priority
- View task deadline
- Update task status
- Add progress updates/comments
- View progress updates
- View task history
- Profile management
- Password reset

---

## Task Status

Tasks use the following status values:

```text
TODO
IN_PROGRESS
COMPLETED
```

Typical workflow:

```text
TODO
  ↓
IN_PROGRESS
  ↓
COMPLETED
```

Status changes are recorded in task history.

---

## Task Priority

Tasks support four priority levels:

```text
LOW
MEDIUM
HIGH
URGENT
```

---

## Task Deadlines

Admins can assign a deadline to a task.

Example:

```text
Task: Build Login Page
Priority: HIGH
Deadline: 05 Sep 2026
Assigned To: Team Member
```

When a deadline is changed, the previous and new deadlines are stored in task history.

Example:

```text
DEADLINE_CHANGED

Previous Deadline: 05 Sep 2026
New Deadline: 10 Sep 2026
Performed By: admin@example.com
```

---

## Progress Updates

Team members can add progress updates without changing the task status.

Example:

```text
Status: IN_PROGRESS

Progress Updates:

"Login page UI completed."

"API integration is in progress."

"Testing completed."
```

Administrators can view the progress updates associated with tasks.

---

## Email Notifications

The backend supports email notifications for:

- Account verification
- Team member invitations
- Task assignment
- Task deletion
- Password reset

Email is configured using Gmail SMTP.

---

## Authentication and Security

The application uses:

- Spring Security
- JWT authentication
- Role-based authorization
- Password hashing
- Email verification
- Protected REST endpoints
- Workspace validation
- Form/input validation
- Error handling

JWT tokens are used to authenticate protected API requests.

---

## Technology Stack

### Backend

- Java 17
- Spring Boot
- Spring Web MVC
- Spring Data JPA
- Spring Security
- JWT
- Spring Validation
- Spring Mail
- Maven

### Database

- MySQL

---

## Project Structure

```text
taskflow-backend
│
├── src
│   └── main
│       ├── java
│       │   └── com
│       │       └── taskflow
│       │           └── taskflowbackend
│       │               ├── config
│       │               ├── controller
│       │               ├── dto
│       │               ├── entity
│       │               ├── enums
│       │               ├── repository
│       │               ├── security
│       │               └── service
│       │
│       └── resources
│           └── application.properties
│
├── pom.xml
├── README.md
└── .gitignore
```

---

## Main Entities

The backend contains the following major entities:

```text
User
Workspace
Project
Task
TaskHistory
ProgressUpdate
InvitationToken
EmailVerificationToken
PasswordResetToken
```

---

## Database Relationships

The main relationship structure is:

```text
Workspace
   │
   ├── Users
   │
   └── Projects
          │
          └── Tasks
                 │
                 ├── Assigned User
                 ├── Assigned By
                 ├── Task History
                 └── Progress Updates
```

---

## REST API Endpoints

### Authentication

```text
POST /api/users/admin/register
POST /api/users/login
GET  /api/users/verify-email
POST /api/users/forgot-password
POST /api/users/reset-password
```

### User Management

```text
GET /api/users
```

### Invitations

```text
POST /api/invitations
GET  /api/invitations/{token}
POST /api/invitations/register
```

### Members

```text
GET /api/members
```

### Projects

```text
GET  /api/projects
POST /api/projects
```

### Tasks

```text
GET    /api/tasks
GET    /api/tasks/my-tasks
GET    /api/tasks/user/{userId}
GET    /api/tasks/project/{projectId}
POST   /api/tasks
PUT    /api/tasks/{taskId}
PUT    /api/tasks/{taskId}/status
DELETE /api/tasks/{taskId}
```

### Progress Updates

```text
GET  /api/tasks/{taskId}/updates
POST /api/tasks/{taskId}/updates
```

### History

```text
GET /api/history/all
GET /api/history/my-history
```

### Profile

```text
GET /api/profile/me
PUT /api/profile/me
```

### Dashboard

```text
GET /api/dashboard
```

---

## Database Setup

Create the MySQL database:

```sql
CREATE DATABASE taskflow_final_db;
```

The local development database is:

```text
taskflow_final_db
```

---

## Application Configuration

Configure the database and email settings in:

```text
src/main/resources/application.properties
```

Example local configuration:

```properties
spring.application.name=taskflow-backend

spring.datasource.url=jdbc:mysql://localhost:3306/taskflow_final_db
spring.datasource.username=root
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

server.port=8081

spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=YOUR_EMAIL
spring.mail.password=YOUR_APP_PASSWORD

spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

app.frontend-url=http://localhost:5173

app.jwt.secret=YOUR_JWT_SECRET
```

Do not commit real passwords, Gmail App Passwords, or JWT secrets to GitHub.

---

## Requirements

Install the following before running the backend:

- Java 17
- Maven
- MySQL

---

## Running the Backend

### 1. Start MySQL

Make sure MySQL Server is running.

### 2. Create the database

```sql
CREATE DATABASE taskflow_final_db;
```

### 3. Configure application.properties

Set the database and email configuration.

### 4. Start the backend

From the project directory:

```bash
mvn spring-boot:run
```

The backend runs on:

```text
http://localhost:8081
```

---

## Frontend Integration

The React frontend communicates with this backend through REST APIs.

Local backend:

```text
http://localhost:8081/api
```

Local frontend:

```text
http://localhost:5173
```

The frontend sends the JWT token using the Authorization header:

```text
Authorization: Bearer <JWT_TOKEN>
```

---

## Authentication Flow

### Admin Registration

```text
Admin Registration
       ↓
Workspace Creation
       ↓
Admin Account Creation
       ↓
Verification Email
       ↓
Email Verification
       ↓
Login
       ↓
Admin Dashboard
```

### Member Invitation

```text
Admin
  ↓
Invite Member
  ↓
Invitation Email
  ↓
Member Registration
  ↓
Verification Email
  ↓
Email Verification
  ↓
Login
  ↓
Assigned Tasks
```

---

## Task Management Flow

```text
Admin
  ↓
Create Project
  ↓
Create Task
  ↓
Set Priority
  ↓
Set Deadline
  ↓
Assign Member
  ↓
Member Receives Task
  ↓
Member Updates Status
  ↓
Member Adds Progress Update
  ↓
History Records Activity
```

---

## Error Handling

The backend handles common errors including:

- Invalid login credentials
- Unverified email
- Invalid verification token
- Expired verification token
- Invalid invitation
- Expired invitation
- Duplicate email
- Missing required fields
- Invalid task
- Project not found
- Task not found
- Unauthorized access
- Forbidden operations
- Invalid password reset token
- Expired password reset token

---

## Optional Features Implemented

The project also includes several optional enhancements:

- Email notifications
- Task activity history
- Email verification
- Password reset
- Progress updates
- Workspace validation

---

## Future Improvements

Possible future improvements:

- Search and filters
- File attachments
- Docker support
- Automated tests
- Advanced reporting
- More detailed analytics

---

## Assignment Deliverables

This project was developed as a full-stack team project and task management application.

The submission includes:

- Frontend source code
- Backend source code
- Database design
- REST API endpoints
- Authentication and authorization
- Form validation
- Error handling
- Task activity history
- Email notifications

---

## Author

TaskFlow Project

A full-stack Team Project & Task Management Application built for a Full Stack Developer assignment.

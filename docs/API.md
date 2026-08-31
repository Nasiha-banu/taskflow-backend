# TaskFlow API Documentation

## Base URL

```text
http://localhost:8081/api
```

---

# Authentication

## 1. Admin Registration

**POST**

```text
/users/admin/register
```

**Access:** Public

**Purpose:** Creates a new Admin account and workspace.

### Request Body

```json
{
  "name": "Nasiha Banu",
  "email": "admin@example.com",
  "password": "password123",
  "workspaceName": "Team A"
}
```

---

## 2. Login

**POST**

```text
/users/login
```

**Access:** Public

**Purpose:** Authenticates an Admin or Team Member and returns a JWT token.

### Request Body

```json
{
  "email": "admin@example.com",
  "password": "password123"
}
```

### Response

```json
{
  "token": "JWT_TOKEN",
  "role": "ADMIN",
  "userId": 1,
  "name": "Nasiha Banu",
  "email": "admin@example.com"
}
```

---

## 3. Verify Email

**GET**

```text
/users/verify-email?token={token}
```

**Access:** Public

**Purpose:** Verifies the user's email address using the verification token.

---

## 4. Forgot Password

**POST**

```text
/users/forgot-password
```

**Access:** Public

**Purpose:** Sends a password reset email.

### Request Body

```json
{
  "email": "user@example.com"
}
```

---

## 5. Reset Password

**POST**

```text
/users/reset-password
```

**Access:** Public

**Purpose:** Resets the user's password using a valid reset token.

### Request Body

```json
{
  "token": "RESET_TOKEN",
  "newPassword": "newpassword123"
}
```

---

# Users

## 6. Get All Users

**GET**

```text
/users
```

**Access:** ADMIN

**Purpose:** Returns users available to the Admin.

### Authentication

```text
Authorization: Bearer <JWT_TOKEN>
```

---

# Members

## 7. Get Workspace Members

**GET**

```text
/members
```

**Access:** ADMIN

**Purpose:** Returns members belonging to the Admin's workspace.

---

# Invitations

## 8. Send Member Invitation

**POST**

```text
/invitations
```

**Access:** ADMIN

**Purpose:** Sends an invitation email to a new team member.

### Request Body

```json
{
  "email": "member@example.com"
}
```

---

## 9. Validate Invitation

**GET**

```text
/invitations/{token}
```

**Access:** Public

**Purpose:** Validates an invitation token and returns invitation information.

---

## 10. Register Through Invitation

**POST**

```text
/invitations/register
```

**Access:** Public

**Purpose:** Creates a Team Member account using a valid invitation.

### Request Body

```json
{
  "token": "INVITATION_TOKEN",
  "name": "Arshia",
  "password": "password123"
}
```

---

# Projects

## 11. Get Projects

**GET**

```text
/projects
```

**Access:** ADMIN

**Purpose:** Returns projects in the Admin's workspace.

---

## 12. Create Project

**POST**

```text
/projects
```

**Access:** ADMIN

**Purpose:** Creates a new project.

### Request Body

```json
{
  "name": "Website Redesign",
  "description": "Redesign the company website"
}
```

---

# Tasks

## 13. Get All Workspace Tasks

**GET**

```text
/tasks
```

**Access:** ADMIN

**Purpose:** Returns tasks belonging to the Admin's workspace.

---

## 14. Get My Tasks

**GET**

```text
/tasks/my-tasks
```

**Access:** ADMIN, MEMBER

**Purpose:** Returns tasks assigned to the logged-in user.

---

## 15. Get Tasks by User

**GET**

```text
/tasks/user/{userId}
```

**Access:** ADMIN, MEMBER

**Purpose:** Returns tasks assigned to a specific user.

---

## 16. Get Tasks by Project

**GET**

```text
/tasks/project/{projectId}
```

**Access:** ADMIN

**Purpose:** Returns all tasks belonging to a project.

---

## 17. Create Task

**POST**

```text
/tasks?projectId={projectId}&userId={userId}
```

**Access:** ADMIN

**Purpose:** Creates a task, assigns it to a member, and associates it with a project.

### Request Body

```json
{
  "title": "Build Login Page",
  "description": "Create the login page",
  "status": "TODO",
  "priority": "HIGH",
  "deadline": "2026-09-05T18:00:00"
}
```

### Supported Status

```text
TODO
IN_PROGRESS
COMPLETED
```

### Supported Priority

```text
LOW
MEDIUM
HIGH
URGENT
```

---

## 18. Update Task

**PUT**

```text
/tasks/{taskId}?userId={userId}
```

**Access:** ADMIN

**Purpose:** Updates task details, priority, deadline, or assigned member.

### Request Body

```json
{
  "title": "Updated Login Page",
  "description": "Updated task description",
  "priority": "URGENT",
  "deadline": "2026-09-10T18:00:00"
}
```

---

## 19. Update Task Status

**PUT**

```text
/tasks/{taskId}/status?status={status}
```

**Access:** ADMIN, assigned MEMBER

**Purpose:** Updates the status of a task.

### Example

```text
/tasks/5/status?status=IN_PROGRESS
```

---

## 20. Delete Task

**DELETE**

```text
/tasks/{taskId}
```

**Access:** ADMIN

**Purpose:** Deletes a task.

---

# Progress Updates

## 21. Get Task Progress Updates

**GET**

```text
/tasks/{taskId}/updates
```

**Access:** ADMIN, assigned MEMBER

**Purpose:** Returns progress updates/comments associated with a task.

---

## 22. Add Progress Update

**POST**

```text
/tasks/{taskId}/updates
```

**Access:** ADMIN, assigned MEMBER

**Purpose:** Adds a comment or progress update to a task.

### Request Body

```json
{
  "message": "Login page UI completed."
}
```

---

# Dashboard

## 23. Get Dashboard

**GET**

```text
/dashboard
```

**Access:** ADMIN

**Purpose:** Returns workspace project and task statistics.

### Response Example

```json
{
  "totalProjects": 4,
  "totalTasks": 10,
  "todoTasks": 3,
  "inProgressTasks": 4,
  "doneTasks": 3
}
```

---

# History

## 24. Get Admin History

**GET**

```text
/history/all
```

**Access:** ADMIN

**Purpose:** Returns task activity history for the Admin's workspace.

---

## 25. Get Member History

**GET**

```text
/history/my-history
```

**Access:** MEMBER

**Purpose:** Returns task history associated with the logged-in member.

---

# Profile

## 26. Get My Profile

**GET**

```text
/profile/me
```

**Access:** ADMIN, MEMBER

**Purpose:** Returns the logged-in user's profile.

---

## 27. Update My Profile

**PUT**

```text
/profile/me
```

**Access:** ADMIN, MEMBER

**Purpose:** Updates the logged-in user's profile name.

### Request Body

```json
{
  "name": "Updated Name"
}
```

---

# Authentication Header

Protected endpoints require:

```text
Authorization: Bearer <JWT_TOKEN>
```

---

# Common HTTP Status Codes

```text
200 OK
201 Created
400 Bad Request
401 Unauthorized
403 Forbidden
404 Not Found
409 Conflict
500 Internal Server Error
```

---

# Main API Workflow

```text
Admin Registration
       ↓
Email Verification
       ↓
Login
       ↓
Create Project
       ↓
Invite Member
       ↓
Create and Assign Task
       ↓
Member Login
       ↓
View Assigned Task
       ↓
Update Status
       ↓
Add Progress Update
       ↓
Admin Views History and Progress
```

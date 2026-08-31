package com.taskflow.taskflowbackend.service;

import com.taskflow.taskflowbackend.entity.Project;
import com.taskflow.taskflowbackend.entity.Role;
import com.taskflow.taskflowbackend.entity.Task;
import com.taskflow.taskflowbackend.entity.TaskHistory;
import com.taskflow.taskflowbackend.entity.User;
import com.taskflow.taskflowbackend.entity.Workspace;
import com.taskflow.taskflowbackend.enums.TaskPriority;
import com.taskflow.taskflowbackend.enums.TaskStatus;
import com.taskflow.taskflowbackend.repository.ProjectRepository;
import com.taskflow.taskflowbackend.repository.TaskHistoryRepository;
import com.taskflow.taskflowbackend.repository.TaskRepository;
import com.taskflow.taskflowbackend.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TaskHistoryRepository taskHistoryRepository;
    private final EmailService emailService;

    public TaskService(
            TaskRepository taskRepository,
            ProjectRepository projectRepository,
            UserRepository userRepository,
            TaskHistoryRepository taskHistoryRepository,
            EmailService emailService) {

        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.taskHistoryRepository = taskHistoryRepository;
        this.emailService = emailService;
    }

    // =========================================================
    // CREATE TASK
    // =========================================================

    @Transactional
    public Task createTask(
            Task task,
            Long projectId,
            Long userId,
            String adminEmail) {

        if (task == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Task data is required"
            );
        }

        if (task.getTitle() == null ||
                task.getTitle().trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Task title is required"
            );
        }

        User admin = getAdmin(adminEmail);

        Workspace workspace =
                getWorkspace(admin);

        Project project =
                projectRepository.findById(projectId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Project not found"
                                )
                        );

        validateProjectWorkspace(
                project,
                workspace
        );

        User assignedUser =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Member not found"
                                )
                        );

        validateMemberWorkspace(
                assignedUser,
                workspace
        );

        task.setTitle(
                task.getTitle().trim()
        );

        task.setProject(project);
        task.setAssignedUser(assignedUser);
        task.setAssignedBy(admin);
        task.setWorkspace(workspace);

        if (task.getStatus() == null) {
            task.setStatus(TaskStatus.TODO);
        }

        if (task.getPriority() == null) {
            task.setPriority(TaskPriority.MEDIUM);
        }

        Task savedTask =
                taskRepository.save(task);

        saveHistory(
                savedTask,
                "TASK_CREATED",
                null,
                savedTask.getStatus().name(),
                null,
                savedTask.getDeadline(),
                adminEmail
        );

        try {

            emailService.sendTaskAssignedEmail(
                    assignedUser.getEmail(),
                    assignedUser.getName(),
                    admin.getName(),
                    savedTask.getTitle(),
                    savedTask.getDescription()
            );

        } catch (Exception e) {

            System.err.println(
                    "Task was created, but assignment email could not be sent."
            );

            e.printStackTrace();
        }

        return savedTask;
    }

    // =========================================================
    // GET ALL TASKS
    // =========================================================

    public List<Task> getAllTasks(
            String adminEmail) {

        User admin = getAdmin(adminEmail);

        Workspace workspace =
                getWorkspace(admin);

        return taskRepository.findByWorkspaceId(
                workspace.getId()
        );
    }

    // =========================================================
    // GET TASKS BY USER
    // =========================================================

    public List<Task> getTasksByUserId(
            Long userId) {

        return taskRepository.findByAssignedUserId(
                userId
        );
    }

    // =========================================================
    // GET CURRENT USER TASKS
    // =========================================================

    public List<Task> getTasksByEmail(
            String email) {

        return taskRepository.findByAssignedUserEmail(
                email
        );
    }

    // =========================================================
    // GET TASKS BY PROJECT
    // =========================================================

    public List<Task> getTasksByProjectId(
            Long projectId,
            String adminEmail) {

        User admin = getAdmin(adminEmail);

        Workspace workspace =
                getWorkspace(admin);

        Project project =
                projectRepository.findById(projectId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Project not found"
                                )
                        );

        validateProjectWorkspace(
                project,
                workspace
        );

        return taskRepository.findByProjectId(
                projectId
        );
    }

    // =========================================================
    // UPDATE TASK
    // =========================================================

    @Transactional
    public Task updateTask(
            Long taskId,
            Task updatedTask,
            Long userId,
            String adminEmail) {

        if (updatedTask == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Task data is required"
            );
        }

        User admin =
                getAdmin(adminEmail);

        Workspace workspace =
                getWorkspace(admin);

        Task existingTask =
                taskRepository.findById(taskId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Task not found"
                                )
                        );

        validateTaskWorkspace(
                existingTask,
                workspace
        );

        User assignedUser =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Member not found"
                                )
                        );

        validateMemberWorkspace(
                assignedUser,
                workspace
        );

        String previousAssignee =
                existingTask.getAssignedUser() != null
                        ? existingTask.getAssignedUser().getEmail()
                        : null;

        String previousTitle =
                existingTask.getTitle();

        String previousDescription =
                existingTask.getDescription();

        TaskPriority previousPriority =
                existingTask.getPriority();

        LocalDateTime previousDeadline =
                existingTask.getDeadline();

        boolean assigneeChanged =
                !safeEquals(
                        previousAssignee,
                        assignedUser.getEmail()
                );

        boolean titleChanged =
                updatedTask.getTitle() != null &&
                        !updatedTask.getTitle()
                                .trim()
                                .equals(previousTitle);

        boolean descriptionChanged =
                !safeEquals(
                        previousDescription,
                        updatedTask.getDescription()
                );

        boolean priorityChanged =
                updatedTask.getPriority() != null &&
                        updatedTask.getPriority()
                                != previousPriority;

        boolean deadlineChanged =
                !safeEquals(
                        previousDeadline,
                        updatedTask.getDeadline()
                );

        if (updatedTask.getTitle() == null ||
                updatedTask.getTitle()
                        .trim()
                        .isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Task title is required"
            );
        }

        existingTask.setTitle(
                updatedTask.getTitle().trim()
        );

        existingTask.setDescription(
                updatedTask.getDescription()
        );

        existingTask.setAssignedUser(
                assignedUser
        );

        if (updatedTask.getPriority() != null) {
            existingTask.setPriority(
                    updatedTask.getPriority()
            );
        }

        existingTask.setDeadline(
                updatedTask.getDeadline()
        );

        Task savedTask =
                taskRepository.save(existingTask);

        if (titleChanged ||
                descriptionChanged ||
                priorityChanged) {

            saveHistory(
                    savedTask,
                    "TASK_UPDATED",
                    null,
                    null,
                    null,
                    null,
                    adminEmail
            );
        }

        if (deadlineChanged) {

            saveHistory(
                    savedTask,
                    "DEADLINE_CHANGED",
                    null,
                    null,
                    previousDeadline,
                    savedTask.getDeadline(),
                    adminEmail
            );
        }

        if (assigneeChanged) {

            saveHistory(
                    savedTask,
                    "TASK_REASSIGNED",
                    previousAssignee,
                    assignedUser.getEmail(),
                    null,
                    null,
                    adminEmail
            );

            try {

                emailService.sendTaskAssignedEmail(
                        assignedUser.getEmail(),
                        assignedUser.getName(),
                        admin.getName(),
                        savedTask.getTitle(),
                        savedTask.getDescription()
                );

            } catch (Exception e) {

                System.err.println(
                        "Task was reassigned, but notification email could not be sent."
                );

                e.printStackTrace();
            }
        }

        return savedTask;
    }

    // =========================================================
    // UPDATE STATUS
    // =========================================================

    @Transactional
    public Task updateTaskStatus(
            Long taskId,
            TaskStatus status,
            String loggedInUserEmail) {

        if (status == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Task status is required"
            );
        }

        User loggedInUser =
                userRepository.findByEmail(
                        loggedInUserEmail
                ).orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "User not found"
                        )
                );

        Task task =
                taskRepository.findById(taskId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Task not found"
                                )
                        );

        Workspace workspace =
                getWorkspace(loggedInUser);

        validateTaskWorkspace(
                task,
                workspace
        );

        boolean isAdmin =
                loggedInUser.getRole() == Role.ADMIN;

        boolean isAssignedMember =
                task.getAssignedUser() != null &&
                        task.getAssignedUser()
                                .getEmail()
                                .equals(loggedInUserEmail);

        if (!isAdmin && !isAssignedMember) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to update this task"
            );
        }

        String oldStatus =
                task.getStatus() != null
                        ? task.getStatus().name()
                        : null;

        if (task.getStatus() == status) {
            return task;
        }

        task.setStatus(status);

        Task savedTask =
                taskRepository.save(task);

        saveHistory(
                savedTask,
                "STATUS_CHANGED",
                oldStatus,
                status.name(),
                null,
                null,
                loggedInUserEmail
        );

        return savedTask;
    }

    // =========================================================
    // DELETE TASK
    // =========================================================

    @Transactional
    public void deleteTask(
            Long taskId,
            String adminEmail) {

        User admin =
                getAdmin(adminEmail);

        Workspace workspace =
                getWorkspace(admin);

        Task task =
                taskRepository.findById(taskId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Task not found"
                                )
                        );

        validateTaskWorkspace(
                task,
                workspace
        );

        User assignedUser =
                task.getAssignedUser();

        String taskTitle =
                task.getTitle();

        String currentStatus =
                task.getStatus() != null
                        ? task.getStatus().name()
                        : null;

        saveHistory(
                task,
                "TASK_DELETED",
                currentStatus,
                null,
                null,
                null,
                adminEmail
        );

        taskRepository.delete(task);

        if (assignedUser != null) {

            try {

                emailService.sendTaskDeletedEmail(
                        assignedUser.getEmail(),
                        assignedUser.getName(),
                        admin.getName(),
                        taskTitle
                );

            } catch (Exception e) {

                System.err.println(
                        "Task was deleted, but deletion email could not be sent."
                );

                e.printStackTrace();
            }
        }
    }

    // =========================================================
    // GET ADMIN
    // =========================================================

    private User getAdmin(
            String email) {

        User user =
                userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED,
                                        "User not found"
                                )
                        );

        if (user.getRole() != Role.ADMIN) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only ADMIN can perform this action"
            );
        }

        return user;
    }

    // =========================================================
    // GET WORKSPACE
    // =========================================================

    private Workspace getWorkspace(
            User user) {

        if (user.getWorkspace() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User is not associated with a workspace"
            );
        }

        return user.getWorkspace();
    }

    // =========================================================
    // VALIDATE PROJECT WORKSPACE
    // =========================================================

    private void validateProjectWorkspace(
            Project project,
            Workspace workspace) {

        if (project.getWorkspace() == null ||
                !project.getWorkspace().getId()
                        .equals(workspace.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Project does not belong to your workspace"
            );
        }
    }

    // =========================================================
    // VALIDATE MEMBER WORKSPACE
    // =========================================================

    private void validateMemberWorkspace(
            User member,
            Workspace workspace) {

        if (member.getRole() != Role.MEMBER) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tasks can only be assigned to MEMBERS"
            );
        }

        if (member.getWorkspace() == null ||
                !member.getWorkspace().getId()
                        .equals(workspace.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Member does not belong to your workspace"
            );
        }
    }

    // =========================================================
    // VALIDATE TASK WORKSPACE
    // =========================================================

    private void validateTaskWorkspace(
            Task task,
            Workspace workspace) {

        if (task.getWorkspace() == null ||
                !task.getWorkspace().getId()
                        .equals(workspace.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Task does not belong to your workspace"
            );
        }
    }

    // =========================================================
    // SAVE HISTORY
    // =========================================================

    private void saveHistory(
            Task task,
            String action,
            String oldStatus,
            String newStatus,
            LocalDateTime oldDeadline,
            LocalDateTime newDeadline,
            String performedBy) {

        TaskHistory history =
                new TaskHistory();

        history.setTaskId(
                task.getId()
        );

        history.setTaskTitle(
                task.getTitle()
        );

        history.setAction(
                action
        );

        history.setOldStatus(
                oldStatus
        );

        history.setNewStatus(
                newStatus
        );

        history.setOldDeadline(
                oldDeadline
        );

        history.setNewDeadline(
                newDeadline
        );

        history.setPerformedBy(
                performedBy
        );

        history.setChangedAt(
                LocalDateTime.now()
        );

        // Important: store the workspace for this history entry
        history.setWorkspace(
                task.getWorkspace()
        );

        taskHistoryRepository.save(
                history
        );
    }

    // =========================================================
    // SAFE EQUALS
    // =========================================================

    private boolean safeEquals(
            Object first,
            Object second) {

        if (first == null && second == null) {
            return true;
        }

        if (first == null || second == null) {
            return false;
        }

        return first.equals(second);
    }
}
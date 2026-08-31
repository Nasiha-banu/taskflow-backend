package com.taskflow.taskflowbackend.service;

import com.taskflow.taskflowbackend.dto.ProgressUpdateRequest;
import com.taskflow.taskflowbackend.entity.ProgressUpdate;
import com.taskflow.taskflowbackend.entity.Role;
import com.taskflow.taskflowbackend.entity.Task;
import com.taskflow.taskflowbackend.entity.User;
import com.taskflow.taskflowbackend.entity.Workspace;
import com.taskflow.taskflowbackend.repository.ProgressUpdateRepository;
import com.taskflow.taskflowbackend.repository.TaskRepository;
import com.taskflow.taskflowbackend.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProgressUpdateService {

    private final ProgressUpdateRepository progressUpdateRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public ProgressUpdateService(
            ProgressUpdateRepository progressUpdateRepository,
            TaskRepository taskRepository,
            UserRepository userRepository) {

        this.progressUpdateRepository =
                progressUpdateRepository;

        this.taskRepository =
                taskRepository;

        this.userRepository =
                userRepository;
    }

    // =========================================================
    // ADD PROGRESS UPDATE
    // =========================================================

    @Transactional
    public ProgressUpdate addProgressUpdate(
            Long taskId,
            ProgressUpdateRequest request,
            String loggedInEmail) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Progress update data is required"
            );
        }

        if (request.getMessage() == null ||
                request.getMessage().trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Progress update is required"
            );
        }

        User user =
                userRepository.findByEmail(
                        loggedInEmail.trim().toLowerCase()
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

        // User must belong to a workspace
        Workspace workspace = user.getWorkspace();

        if (workspace == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User is not associated with a workspace"
            );
        }

        // Task must belong to the same workspace
        if (task.getWorkspace() == null ||
                !task.getWorkspace().getId()
                        .equals(workspace.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Task does not belong to your workspace"
            );
        }

        // Only Admin or assigned Member can add updates
        boolean isAdmin =
                user.getRole() == Role.ADMIN;

        boolean isAssignedMember =
                task.getAssignedUser() != null &&
                        task.getAssignedUser()
                                .getEmail()
                                .equalsIgnoreCase(
                                        loggedInEmail
                                );

        if (!isAdmin && !isAssignedMember) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to add an update to this task"
            );
        }

        ProgressUpdate update =
                new ProgressUpdate();

        update.setTask(task);
        update.setUser(user);
        update.setMessage(
                request.getMessage().trim()
        );
        update.setCreatedAt(
                LocalDateTime.now()
        );

        return progressUpdateRepository.save(
                update
        );
    }

    // =========================================================
    // GET TASK UPDATES
    // =========================================================

    public List<ProgressUpdate> getTaskUpdates(
            Long taskId,
            String loggedInEmail) {

        User user =
                getUser(loggedInEmail);

        Task task =
                taskRepository.findById(taskId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Task not found"
                                )
                        );

        validateWorkspace(task, user);

        boolean isAdmin =
                user.getRole() == Role.ADMIN;

        boolean isAssignedMember =
                task.getAssignedUser() != null &&
                        task.getAssignedUser()
                                .getEmail()
                                .equalsIgnoreCase(
                                        loggedInEmail
                                );

        if (!isAdmin && !isAssignedMember) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to view these progress updates"
            );
        }

        return progressUpdateRepository
                .findByTaskIdOrderByCreatedAtDesc(
                        taskId
                );
    }

    // =========================================================
    // ENTITY -> USER ACCESS
    // =========================================================

    private User getUser(
            String email) {

        return userRepository.findByEmail(
                email.trim().toLowerCase()
        ).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User not found"
                )
        );
    }

    // =========================================================
    // WORKSPACE VALIDATION
    // =========================================================

    private void validateWorkspace(
            Task task,
            User user) {

        Workspace workspace =
                user.getWorkspace();

        if (workspace == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User is not associated with a workspace"
            );
        }

        if (task.getWorkspace() == null ||
                !task.getWorkspace()
                        .getId()
                        .equals(workspace.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Task does not belong to your workspace"
            );
        }
    }
}
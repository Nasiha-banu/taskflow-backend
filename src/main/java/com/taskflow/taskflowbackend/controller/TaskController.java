package com.taskflow.taskflowbackend.controller;

import com.taskflow.taskflowbackend.dto.ProjectSummaryResponse;
import com.taskflow.taskflowbackend.dto.TaskResponse;
import com.taskflow.taskflowbackend.dto.UserSummaryResponse;
import com.taskflow.taskflowbackend.entity.Task;
import com.taskflow.taskflowbackend.enums.TaskStatus;
import com.taskflow.taskflowbackend.service.TaskService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // =========================================================
    // CREATE TASK
    // =========================================================

    @PostMapping
    public TaskResponse createTask(
            @RequestBody Task task,
            @RequestParam Long projectId,
            @RequestParam Long userId,
            Authentication authentication) {

        Task savedTask =
                taskService.createTask(
                        task,
                        projectId,
                        userId,
                        authentication.getName()
                );

        return toResponse(savedTask);
    }

    // =========================================================
    // GET ALL TASKS
    // =========================================================

    @GetMapping
    public List<TaskResponse> getAllTasks(
            Authentication authentication) {

        return taskService
                .getAllTasks(
                        authentication.getName()
                )
                .stream()
                .map(TaskController::toResponse)
                .toList();
    }

    // =========================================================
    // GET TASKS BY PROJECT
    // =========================================================

    @GetMapping("/project/{projectId}")
    public List<TaskResponse> getProjectTasks(
            @PathVariable Long projectId,
            Authentication authentication) {

        return taskService
                .getTasksByProjectId(
                        projectId,
                        authentication.getName()
                )
                .stream()
                .map(TaskController::toResponse)
                .toList();
    }

    // =========================================================
    // GET TASKS BY USER
    // =========================================================

    @GetMapping("/user/{userId}")
    public List<TaskResponse> getTasksByUserId(
            @PathVariable Long userId) {

        return taskService
                .getTasksByUserId(userId)
                .stream()
                .map(TaskController::toResponse)
                .toList();
    }

    // =========================================================
    // GET MY TASKS
    // =========================================================

    @GetMapping("/my-tasks")
    public List<TaskResponse> getMyTasks(
            Authentication authentication) {

        return taskService
                .getTasksByEmail(
                        authentication.getName()
                )
                .stream()
                .map(TaskController::toResponse)
                .toList();
    }

    // =========================================================
    // UPDATE TASK
    // =========================================================

    @PutMapping("/{taskId}")
    public TaskResponse updateTask(
            @PathVariable Long taskId,
            @RequestBody Task task,
            @RequestParam Long userId,
            Authentication authentication) {

        Task updatedTask =
                taskService.updateTask(
                        taskId,
                        task,
                        userId,
                        authentication.getName()
                );

        return toResponse(updatedTask);
    }

    // =========================================================
    // UPDATE STATUS
    // =========================================================

    @PutMapping("/{taskId}/status")
    public TaskResponse updateTaskStatus(
            @PathVariable Long taskId,
            @RequestParam TaskStatus status,
            Authentication authentication) {

        Task updatedTask =
                taskService.updateTaskStatus(
                        taskId,
                        status,
                        authentication.getName()
                );

        return toResponse(updatedTask);
    }

    // =========================================================
    // DELETE TASK
    // =========================================================

    @DeleteMapping("/{taskId}")
    public void deleteTask(
            @PathVariable Long taskId,
            Authentication authentication) {

        taskService.deleteTask(
                taskId,
                authentication.getName()
        );
    }

    // =========================================================
    // ENTITY -> DTO
    // =========================================================

    private static TaskResponse toResponse(
            Task task) {

        ProjectSummaryResponse project = null;

        if (task.getProject() != null) {

            project =
                    new ProjectSummaryResponse(
                            task.getProject().getId(),
                            task.getProject().getName()
                    );
        }

        UserSummaryResponse assignedUser = null;

        if (task.getAssignedUser() != null) {

            assignedUser =
                    new UserSummaryResponse(
                            task.getAssignedUser().getId(),
                            task.getAssignedUser().getName(),
                            task.getAssignedUser().getEmail()
                    );
        }

        UserSummaryResponse assignedBy = null;

        if (task.getAssignedBy() != null) {

            assignedBy =
                    new UserSummaryResponse(
                            task.getAssignedBy().getId(),
                            task.getAssignedBy().getName(),
                            task.getAssignedBy().getEmail()
                    );
        }

        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDeadline(),
                project,
                assignedUser,
                assignedBy
        );
    }
}
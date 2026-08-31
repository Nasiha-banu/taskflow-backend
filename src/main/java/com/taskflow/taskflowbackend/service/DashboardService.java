package com.taskflow.taskflowbackend.service;

import com.taskflow.taskflowbackend.dto.DashboardResponse;
import com.taskflow.taskflowbackend.entity.Role;
import com.taskflow.taskflowbackend.entity.User;
import com.taskflow.taskflowbackend.entity.Workspace;
import com.taskflow.taskflowbackend.enums.TaskStatus;
import com.taskflow.taskflowbackend.repository.ProjectRepository;
import com.taskflow.taskflowbackend.repository.TaskRepository;
import com.taskflow.taskflowbackend.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DashboardService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public DashboardService(
            ProjectRepository projectRepository,
            TaskRepository taskRepository,
            UserRepository userRepository) {

        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    // =========================================================
    // GET ADMIN DASHBOARD DATA
    // =========================================================

    public DashboardResponse getDashboardData(
            String adminEmail) {

        // Find logged-in user
        User admin = userRepository.findByEmail(
                adminEmail
        ).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Admin not found"
                )
        );

        // Only ADMIN can access Admin Dashboard
        if (admin.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only ADMIN can access the dashboard"
            );
        }

        // Get Admin workspace
        Workspace workspace =
                admin.getWorkspace();

        if (workspace == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Admin is not associated with a workspace"
            );
        }

        Long workspaceId =
                workspace.getId();

        // Workspace-specific project count
        long totalProjects =
                projectRepository.countByWorkspaceId(
                        workspaceId
                );

        // Workspace-specific task count
        long totalTasks =
                taskRepository.countByWorkspaceId(
                        workspaceId
                );

        // Workspace-specific status counts
        long todoTasks =
                taskRepository.countByWorkspaceIdAndStatus(
                        workspaceId,
                        TaskStatus.TODO
                );

        long inProgressTasks =
                taskRepository.countByWorkspaceIdAndStatus(
                        workspaceId,
                        TaskStatus.IN_PROGRESS
                );

        long doneTasks =
                taskRepository.countByWorkspaceIdAndStatus(
                        workspaceId,
                        TaskStatus.COMPLETED
                );

        return new DashboardResponse(
                totalProjects,
                totalTasks,
                todoTasks,
                inProgressTasks,
                doneTasks
        );
    }
}
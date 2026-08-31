package com.taskflow.taskflowbackend.controller;

import com.taskflow.taskflowbackend.dto.ProjectResponse;
import com.taskflow.taskflowbackend.dto.UserSummaryResponse;
import com.taskflow.taskflowbackend.entity.Project;
import com.taskflow.taskflowbackend.service.ProjectService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(
            ProjectService projectService) {

        this.projectService = projectService;
    }

    // =========================================================
    // CREATE PROJECT
    // =========================================================

    @PostMapping
    public ProjectResponse createProject(
            @RequestBody Project project,
            Authentication authentication) {

        Project savedProject =
                projectService.createProject(
                        project,
                        authentication.getName()
                );

        return toResponse(savedProject);
    }

    // =========================================================
    // GET WORKSPACE PROJECTS
    // =========================================================

    @GetMapping
    public List<ProjectResponse> getAllProjects(
            Authentication authentication) {

        return projectService
                .getAllProjects(authentication.getName())
                .stream()
                .map(ProjectController::toResponse)
                .toList();
    }

    // =========================================================
    // ENTITY -> DTO
    // =========================================================

    private static ProjectResponse toResponse(
            Project project) {

        UserSummaryResponse admin = null;

        if (project.getAdmin() != null) {
            admin = new UserSummaryResponse(
                    project.getAdmin().getId(),
                    project.getAdmin().getName(),
                    project.getAdmin().getEmail()
            );
        }

        Long workspaceId = null;
        String workspaceName = null;

        if (project.getWorkspace() != null) {
            workspaceId =
                    project.getWorkspace().getId();

            workspaceName =
                    project.getWorkspace().getName();
        }

        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                admin,
                workspaceId,
                workspaceName
        );
    }
}
package com.taskflow.taskflowbackend.service;

import com.taskflow.taskflowbackend.entity.Project;
import com.taskflow.taskflowbackend.entity.Role;
import com.taskflow.taskflowbackend.entity.User;
import com.taskflow.taskflowbackend.entity.Workspace;
import com.taskflow.taskflowbackend.repository.ProjectRepository;
import com.taskflow.taskflowbackend.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectService(
            ProjectRepository projectRepository,
            UserRepository userRepository) {

        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    // =========================================================
    // CREATE PROJECT
    // =========================================================

    public Project createProject(
            Project project,
            String adminEmail) {

        if (project == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Project data is required"
            );
        }

        if (project.getName() == null ||
                project.getName().trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Project name is required"
            );
        }

        // Find logged-in user
        User admin = userRepository.findByEmail(
                adminEmail
        ).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Admin not found"
                )
        );

        // Only ADMIN can create projects
        if (admin.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only ADMIN can create projects"
            );
        }

        // Admin must belong to a workspace
        Workspace workspace =
                admin.getWorkspace();

        if (workspace == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Admin is not associated with a workspace"
            );
        }

        // Set project owner
        project.setAdmin(admin);

        // Set project workspace
        project.setWorkspace(workspace);

        // Save project
        return projectRepository.save(project);
    }

    // =========================================================
    // GET ALL PROJECTS FOR ADMIN'S WORKSPACE
    // =========================================================

    public List<Project> getAllProjects(
            String adminEmail) {

        User admin = userRepository.findByEmail(
                adminEmail
        ).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Admin not found"
                )
        );

        if (admin.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only ADMIN can view projects"
            );
        }

        Workspace workspace =
                admin.getWorkspace();

        if (workspace == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Admin is not associated with a workspace"
            );
        }

        return projectRepository
                .findByWorkspaceId(workspace.getId());
    }
}
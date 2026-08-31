package com.taskflow.taskflowbackend.repository;

import com.taskflow.taskflowbackend.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectRepository
        extends JpaRepository<Project, Long> {

    // Get projects belonging to a workspace
    List<Project> findByWorkspaceId(Long workspaceId);

    // Count projects belonging to a workspace
    long countByWorkspaceId(Long workspaceId);
}
package com.taskflow.taskflowbackend.repository;

import com.taskflow.taskflowbackend.entity.Task;
import com.taskflow.taskflowbackend.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository
        extends JpaRepository<Task, Long> {

    List<Task> findByWorkspaceId(Long workspaceId);

    List<Task> findByAssignedUserId(Long userId);

    List<Task> findByAssignedUserEmail(String email);

    List<Task> findByProjectId(Long projectId);

    long countByStatus(TaskStatus status);

    long countByWorkspaceId(Long workspaceId);

    long countByWorkspaceIdAndStatus(
            Long workspaceId,
            TaskStatus status
    );

    long countByProjectId(Long projectId);

    long countByProjectIdAndStatus(
            Long projectId,
            TaskStatus status
    );
}
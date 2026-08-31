package com.taskflow.taskflowbackend.repository;

import com.taskflow.taskflowbackend.entity.TaskHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskHistoryRepository
        extends JpaRepository<TaskHistory, Long> {

    // History performed by a specific user
    List<TaskHistory> findByPerformedByOrderByChangedAtDesc(
            String performedBy
    );

    // All history for a specific workspace
    List<TaskHistory> findByWorkspaceIdOrderByChangedAtDesc(
            Long workspaceId
    );

    // History for a specific workspace and user
    List<TaskHistory> findByWorkspaceIdAndPerformedByOrderByChangedAtDesc(
            Long workspaceId,
            String performedBy
    );

    // All history - mainly useful for development/admin maintenance
    List<TaskHistory> findAllByOrderByChangedAtDesc();
}
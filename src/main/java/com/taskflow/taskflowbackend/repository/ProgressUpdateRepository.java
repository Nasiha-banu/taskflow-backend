package com.taskflow.taskflowbackend.repository;

import com.taskflow.taskflowbackend.entity.ProgressUpdate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProgressUpdateRepository
        extends JpaRepository<ProgressUpdate, Long> {

    List<ProgressUpdate> findByTaskIdOrderByCreatedAtDesc(
            Long taskId
    );

    List<ProgressUpdate> findByUserIdOrderByCreatedAtDesc(
            Long userId
    );
}
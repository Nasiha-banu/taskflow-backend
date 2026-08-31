package com.taskflow.taskflowbackend.repository;

import com.taskflow.taskflowbackend.entity.Role;
import com.taskflow.taskflowbackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    List<User> findByWorkspaceId(Long workspaceId);

    List<User> findByWorkspaceIdAndRole(
            Long workspaceId,
            Role role
    );
}
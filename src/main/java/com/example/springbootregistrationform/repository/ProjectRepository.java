package com.example.springbootregistrationform.repository;

import com.example.springbootregistrationform.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Find all projects assigned to a specific user
    List<Project> findByAssignedTo(String username);

    // Find projects with a specific status assigned to a user
    List<Project> findByStatusAndAssignedTo(String status, String username);

    // Optional: Already used in search
    List<Project> findByNameContainingIgnoreCase(String keyword);

    // Optional: Already used in dashboard metrics
    long countByStatus(String status);
}

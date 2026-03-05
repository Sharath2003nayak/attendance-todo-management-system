package com.example.springbootregistrationform.repository;

import com.example.springbootregistrationform.entity.Leave;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeaveRepository extends JpaRepository<Leave, Long> {
    long countByStatus(String status);

    List<Leave> findByStatus(String status);
    List<Leave> findByUsernameOrderByAppliedDateDesc(String username);
}

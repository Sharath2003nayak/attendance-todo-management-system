package com.example.springbootregistrationform.repository;

import com.example.springbootregistrationform.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    // Count how many users marked present on a specific date
    long countByDateAndPresent(LocalDate date, boolean present);

    // Get all attendance records for a specific date
    List<Attendance> findByDate(LocalDate date);

    // Check if a user has already marked attendance for the current date
    boolean existsByUsernameAndDate(String username, LocalDate date);

    // Get all attendance records for a specific date and marked present
    List<Attendance> findByDateAndPresent(LocalDate date, boolean present);

}

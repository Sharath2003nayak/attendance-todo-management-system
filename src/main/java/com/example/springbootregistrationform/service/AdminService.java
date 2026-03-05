package com.example.springbootregistrationform.service;

import com.example.springbootregistrationform.entity.Attendance;
import com.example.springbootregistrationform.entity.Leave;
import com.example.springbootregistrationform.entity.Project;
import com.example.springbootregistrationform.entity.User;
import com.example.springbootregistrationform.repository.AttendanceRepository;
import com.example.springbootregistrationform.repository.LeaveRepository;
import com.example.springbootregistrationform.repository.ProjectRepository;
import com.example.springbootregistrationform.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminService {

    @Autowired
    private AttendanceRepository attendanceRepo;

    @Autowired
    private LeaveRepository leaveRepo;

    @Autowired
    private ProjectRepository projectRepo;

    @Autowired
    private UserRepo userRepo;

    // ==================== Attendance ====================

    public long getTodayPresentCount() {
        return attendanceRepo.countByDateAndPresent(LocalDate.now(), true);
    }

    public long getTodayAbsentCount() {
        return getTodayAbsentEmployees().size();
    }

    public List<Attendance> getTodayAttendance() {
        return attendanceRepo.findByDate(LocalDate.now());
    }

    public List<Attendance> getTodayPresentEmployees() {
        return attendanceRepo.findByDateAndPresent(LocalDate.now(), true);
    }

    public List<Attendance> getTodayAbsentEmployees() {
        LocalDate today = LocalDate.now();

        // Get all employee usernames (excluding admins and admin123)
        List<String> allUsernames = userRepo.findAll().stream()
                .filter(u -> !"admin".equalsIgnoreCase(u.getRole()))
                .filter(u -> !"admin123".equalsIgnoreCase(u.getUsername()))
                .map(User::getUsername)
                .collect(Collectors.toList());

        // Get usernames who marked attendance today
        List<String> presentUsernames = attendanceRepo.findByDateAndPresent(today, true).stream()
                .map(Attendance::getUsername)
                .collect(Collectors.toList());

        // Create Attendance objects for users who did not mark attendance (i.e., absent)
        return allUsernames.stream()
                .filter(username -> !presentUsernames.contains(username))
                .map(username -> {
                    Attendance absent = new Attendance();
                    absent.setUsername(username);
                    absent.setDate(today);
                    absent.setPresent(false);
                    return absent;
                })
                .collect(Collectors.toList());
    }

    // ==================== Leave ====================

    public long getPendingLeaveCount() {
        return leaveRepo.countByStatus("PENDING");
    }

    public long getApprovedLeaveCount() {
        return leaveRepo.countByStatus("APPROVED");
    }

    public long getRejectedLeaveCount() {
        return leaveRepo.countByStatus("REJECTED");
    }

    public List<Leave> getAllPendingLeaves() {
        return leaveRepo.findByStatus("PENDING");
    }

    public List<Leave> getLeavesByUser(String username) {
        return leaveRepo.findByUsernameOrderByAppliedDateDesc(username);
    }

    // ==================== Projects ====================

    public long getProjectCount() {
        return projectRepo.count();
    }

    public long getPendingProjectCount() {
        return projectRepo.countByStatus("PENDING");
    }

    public long getSubmittedProjectCount() {
        return projectRepo.countByStatus("SUBMITTED");
    }

    public List<Project> getProjectsByAssignedUser(String username) {
        return projectRepo.findByAssignedTo(username);
    }

    public List<Project> getProjectsByStatusAndUser(String status, String username) {
        return projectRepo.findByStatusAndAssignedTo(status, username);
    }

    public List<Project> getAllProjects() {
        return projectRepo.findAll();
    }

    public Project getProjectById(Long id) {
        return projectRepo.findById(id).orElse(null);
    }

    public List<Project> searchProjects(String keyword) {
        return projectRepo.findByNameContainingIgnoreCase(keyword);
    }

    public void saveProject(Project project) {
        projectRepo.save(project);
    }

    public void updateProject(Project project) {
        projectRepo.save(project);
    }

    public void deleteProject(Long id) {
        projectRepo.deleteById(id);
    }

    public void uploadProjectFile(Long projectId, MultipartFile file) throws Exception {
        Project project = projectRepo.findById(projectId).orElse(null);
        if (project != null && file != null && !file.isEmpty()) {
            String fileName = file.getOriginalFilename();

            File uploadDir = new File("uploads");
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            Path filePath = Paths.get("uploads", fileName);
            Files.copy(file.getInputStream(), filePath);

            project.setFileName(fileName);
            project.setStatus("SUBMITTED");
            projectRepo.save(project);
        }
    }
}

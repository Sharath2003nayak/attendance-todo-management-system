package com.example.springbootregistrationform.controller;

import com.example.springbootregistrationform.entity.Attendance;
import com.example.springbootregistrationform.entity.Leave;
import com.example.springbootregistrationform.entity.Project;
import com.example.springbootregistrationform.entity.User;
import com.example.springbootregistrationform.repository.AttendanceRepository;
import com.example.springbootregistrationform.repository.LeaveRepository;
import com.example.springbootregistrationform.repository.ProjectRepository;
import com.example.springbootregistrationform.repository.UserRepo;
import com.example.springbootregistrationform.service.AdminService;
import com.example.springbootregistrationform.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
public class UserController {

    @Autowired
    private UserRepo repo;

    @Autowired
    private UserService userService;

    @Autowired
    private AdminService adminService;

    @Autowired
    private ProjectRepository projectRepo;

    @Autowired
    private LeaveRepository leaveRepo;

    @Autowired
    private AttendanceRepository attendanceRepo;

    @GetMapping("/userlogin")
    public String login(Model model, @RequestParam(value = "error", required = false) String error) {
        model.addAttribute("user", new User());
        if (error != null) {
            model.addAttribute("errorMessage", "Invalid username or password");
        }
        return "login";
    }

    @PostMapping("/userlogin")
    public String loginUser(@ModelAttribute("user") User user, RedirectAttributes redirectAttributes, HttpSession session) {
        Optional<User> userdata = repo.findById(user.getUsername());
        if (userdata.isPresent() && user.getPassword().equals(userdata.get().getPassword())) {
            User loggedUser = userdata.get();
            session.setAttribute("loggedUser", loggedUser);

            if ("admin".equalsIgnoreCase(loggedUser.getRole())) {
                return "redirect:/dashboard";
            } else {
                return "redirect:/home";
            }
        } else {
            redirectAttributes.addAttribute("error", "true");
            return "redirect:/userlogin";
        }
    }

    @GetMapping("/home")
    public String userHome(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) {
            return "redirect:/userlogin";
        }

        model.addAttribute("user", user);
        model.addAttribute("pendingProjects", adminService.getProjectsByStatusAndUser("PENDING", user.getUsername()));
        model.addAttribute("submittedProjects", adminService.getProjectsByStatusAndUser("SUBMITTED", user.getUsername()));
        model.addAttribute("leaveList", adminService.getLeavesByUser(user.getUsername()));

        return "home";
    }

    @PostMapping("/attendance/mark")
    public String markAttendance(HttpSession session, RedirectAttributes ra) {
        User user = (User) session.getAttribute("loggedUser");
        LocalDate today = LocalDate.now();

        if (!attendanceRepo.existsByUsernameAndDate(user.getUsername(), today)) {
            Attendance attendance = new Attendance();
            attendance.setUsername(user.getUsername());
            attendance.setDate(today);
            attendance.setPresent(true);
            attendanceRepo.save(attendance);
            ra.addFlashAttribute("success", "Attendance marked successfully.");
        } else {
            ra.addFlashAttribute("error", "Attendance already marked today.");
        }

        return "redirect:/home";
    }

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        try {
            model.addAttribute("presentCount", adminService.getTodayPresentCount());
            model.addAttribute("absentCount", adminService.getTodayAbsentCount());
            model.addAttribute("projectCount", adminService.getProjectCount());
            model.addAttribute("leaveRequested", adminService.getPendingLeaveCount());
            model.addAttribute("approvedLeaves", adminService.getApprovedLeaveCount());
            model.addAttribute("rejectedLeaves", adminService.getRejectedLeaveCount());
            model.addAttribute("attendanceList", adminService.getTodayAttendance());
            model.addAttribute("pendingLeaves", adminService.getAllPendingLeaves());
            return "dashboard";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error loading dashboard");
            return "dashboard";
        }
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/registerUser")
    public String registerUser(@ModelAttribute("user") User user, Model model) {
        if (user.getUsername().equalsIgnoreCase("admin")) {
            model.addAttribute("errorMessage", "Admin registration is not allowed");
            return "register";
        }

        if (!user.getPassword().equals(user.getCpassword())) {
            model.addAttribute("errorMessage", "Passwords do not match");
            return "register";
        }

        try {
            user.setRole("employee");
            userService.registerUser(user);
            return "redirect:/userlogin";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Registration failed. Try again.");
            return "register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/userlogin";
    }

    @GetMapping("/projects")
    public String viewProjects(Model model) {
        model.addAttribute("projects", adminService.getAllProjects());
        model.addAttribute("project", new Project());

        List<User> users = repo.findAll().stream()
                .filter(u -> !"admin".equalsIgnoreCase(u.getUsername()))
                .collect(Collectors.toList());
        model.addAttribute("users", users);
        return "projects";
    }

    @PostMapping("/projects/add")
    public String addProject(@ModelAttribute Project project) {
        adminService.saveProject(project);
        return "redirect:/projects";
    }

    @PostMapping("/projects/delete/{id}")
    public String deleteProject(@PathVariable Long id) {
        adminService.deleteProject(id);
        return "redirect:/projects";
    }

    @PostMapping("/projects/update")
    public String updateProject(@ModelAttribute Project project) {
        adminService.updateProject(project);
        return "redirect:/projects";
    }

    @GetMapping("/projects/search")
    public String searchProjects(@RequestParam("keyword") String keyword, Model model) {
        List<Project> projectList = adminService.searchProjects(keyword);
        model.addAttribute("projects", projectList);
        model.addAttribute("project", new Project());

        List<User> users = repo.findAll().stream()
                .filter(u -> !"admin".equalsIgnoreCase(u.getUsername()))
                .collect(Collectors.toList());
        model.addAttribute("users", users);

        return "projects";
    }

    @GetMapping("/projects/download/{fileName}")
    public void downloadFile(@PathVariable String fileName, HttpServletResponse response) {
        try {
            File file = new File("uploads/" + fileName);
            if (file.exists()) {
                response.setContentType("application/octet-stream");
                response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
                Files.copy(file.toPath(), response.getOutputStream());
                response.getOutputStream().flush();
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "File not found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @PostMapping("/projects/upload")
    public String uploadProjectFile(@RequestParam("projectId") Long projectId,
                                    @RequestParam("file") MultipartFile file,
                                    RedirectAttributes redirectAttributes) {
        try {
            Project project = adminService.getProjectById(projectId);
            if (project == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Project not found");
                return "redirect:/home";
            }

            if (!file.isEmpty()) {
                String fileName = file.getOriginalFilename();
                Path uploadDir = Paths.get("uploads");

                if (!Files.exists(uploadDir)) {
                    Files.createDirectories(uploadDir);
                }

                Path filePath = uploadDir.resolve(fileName);
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                project.setFileName(fileName);
                project.setStatus("SUBMITTED");
                project.setSubmittedDate(LocalDate.now());
                adminService.saveProject(project);
            }

            redirectAttributes.addFlashAttribute("message", "File uploaded successfully");
            return "redirect:/home?username=" + project.getAssignedTo();

        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMessage", "Upload failed");
            return "redirect:/home";
        }
    }

    @PostMapping("/leave/request")
    public String requestLeave(@RequestParam String reason,
                               @RequestParam("fromDate") String fromDate,
                               @RequestParam("toDate") String toDate,
                               HttpSession session,
                               Model model) {
        try {
            User user = (User) session.getAttribute("loggedUser");
            if (user == null) {
                model.addAttribute("errorMessage", "Session expired. Please login.");
                return "login";
            }

            Leave leave = new Leave();
            leave.setUsername(user.getUsername());
            leave.setReason(reason);
            leave.setStartDate(LocalDate.parse(fromDate));
            leave.setEndDate(LocalDate.parse(toDate));
            leave.setStatus("PENDING");
            leave.setAppliedDate(LocalDate.now());
            leaveRepo.save(leave);

            model.addAttribute("user", user);
            model.addAttribute("pendingProjects", adminService.getProjectsByStatusAndUser("PENDING", user.getUsername()));
            model.addAttribute("submittedProjects", adminService.getProjectsByStatusAndUser("SUBMITTED", user.getUsername()));
            model.addAttribute("leaveList", adminService.getLeavesByUser(user.getUsername()));
            model.addAttribute("message", "Leave request submitted.");
            return "home";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Leave request failed.");
            return "home";
        }
    }

    @PostMapping("/leave/approve")
    public String approveLeave(@RequestParam Long leaveId) {
        leaveRepo.findById(leaveId).ifPresent(leave -> {
            leave.setStatus("APPROVED");
            leaveRepo.save(leave);
        });
        return "redirect:/dashboard";
    }

    @PostMapping("/leave/reject")
    public String rejectLeave(@RequestParam Long leaveId) {
        leaveRepo.findById(leaveId).ifPresent(leave -> {
            leave.setStatus("REJECTED");
            leaveRepo.save(leave);
        });
        return "redirect:/dashboard";
    }

    @GetMapping("/attendance/present")
    public String viewPresentEmployees(Model model) {
        List<Attendance> presentList = adminService.getTodayPresentEmployees();
        model.addAttribute("title", "Present Employees Today");
        model.addAttribute("attendanceList", presentList);
        return "attendance-list";
    }

    @GetMapping("/attendance/absent")
    public String viewAbsentEmployees(Model model) {
        List<Attendance> absentList = adminService.getTodayAbsentEmployees();
        model.addAttribute("title", "Absent Employees Today");
        model.addAttribute("attendanceList", absentList);
        return "attendance-list";
    }

    @GetMapping("/leaves/approved")
    public String viewApprovedLeaves(Model model) {
        List<Leave> approvedLeaves = leaveRepo.findByStatus("APPROVED");
        model.addAttribute("title", "Approved Leave Requests");
        model.addAttribute("leaveList", approvedLeaves);
        return "leave-list";
    }

    @GetMapping("/leaves/rejected")
    public String viewRejectedLeaves(Model model) {
        List<Leave> rejectedLeaves = leaveRepo.findByStatus("REJECTED");
        model.addAttribute("title", "Rejected Leave Requests");
        model.addAttribute("leaveList", rejectedLeaves);
        return "leave-list";
    }

    @GetMapping("/leaves/pending")
    public String viewPendingLeaves(Model model) {
        List<Leave> pendingLeaves = leaveRepo.findByStatus("PENDING");
        model.addAttribute("title", "Pending Leave Requests");
        model.addAttribute("leaveList", pendingLeaves);
        return "leave-list";
    }

}

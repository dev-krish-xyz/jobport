package com.jobport.controller;

import com.jobport.model.ApplicationStatus;
import com.jobport.service.ApplicationService;
import com.jobport.service.JobService;
import com.jobport.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private UserService userService;

    @Autowired
    private JobService jobService;

    @Autowired
    private ApplicationService applicationService;

    @GetMapping("/student")
    public String studentDashboard(Model model, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        return userService.findById(userId).map(user -> {
            var applications = applicationService.findByStudent(user);
            long pendingCount  = applications.stream().filter(a -> a.getStatus().name().equals("PENDING")).count();
            long acceptedCount = applications.stream().filter(a -> a.getStatus().name().equals("ACCEPTED")).count();
            model.addAttribute("user", user);
            model.addAttribute("applications", applications);
            model.addAttribute("pendingCount", pendingCount);
            model.addAttribute("acceptedCount", acceptedCount);
            return "dashboard/student";
        }).orElse("redirect:/login");
    }

    @GetMapping("/recruiter")
    public String recruiterDashboard(Model model, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        return userService.findById(userId).map(user -> {
            var jobs = jobService.findByRecruiter(user);
            long activeCount = jobs.stream().filter(j -> j.isActive()).count();
            model.addAttribute("user", user);
            model.addAttribute("jobs", jobs);
            model.addAttribute("activeJobCount", activeCount);
            model.addAttribute("applications", applicationService.findByJobRecruiter(user));
            return "dashboard/recruiter";
        }).orElse("redirect:/login");
    }

    // Recruiter: Update application status
    @PostMapping("/applications/{appId}/status")
    public String updateApplicationStatus(@PathVariable Long appId,
                                          @RequestParam String status,
                                          HttpSession session,
                                          RedirectAttributes redirectAttributes) {
        try {
            ApplicationStatus appStatus = ApplicationStatus.valueOf(status);
            applicationService.updateStatus(appId, appStatus);
            redirectAttributes.addFlashAttribute("success", "Status updated.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", "Invalid status.");
        }
        return "redirect:/dashboard/recruiter";
    }
}

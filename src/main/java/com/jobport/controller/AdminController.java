package com.jobport.controller;

import com.jobport.model.Role;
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
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private JobService jobService;

    @Autowired
    private ApplicationService applicationService;

    private boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("userRole"));
    }

    @GetMapping({"", "/"})
    public String adminPanel(Model model, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";

        model.addAttribute("users", userService.findAll());
        model.addAttribute("jobs", jobService.findAll());
        model.addAttribute("totalStudents", userService.countByRole(Role.STUDENT));
        model.addAttribute("totalRecruiters", userService.countByRole(Role.RECRUITER));
        model.addAttribute("totalJobs", jobService.countAll());
        model.addAttribute("activeJobs", jobService.countActive());
        model.addAttribute("totalApplications", applicationService.countAll());
        return "admin/panel";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) return "redirect:/login";
        userService.deleteUser(id);
        redirectAttributes.addFlashAttribute("success", "User deleted.");
        return "redirect:/admin";
    }

    @PostMapping("/jobs/{id}/toggle")
    public String toggleJob(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) return "redirect:/login";
        jobService.toggleActive(id);
        redirectAttributes.addFlashAttribute("success", "Job status updated.");
        return "redirect:/admin";
    }

    @PostMapping("/jobs/{id}/delete")
    public String deleteJob(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) return "redirect:/login";
        jobService.deleteJob(id);
        redirectAttributes.addFlashAttribute("success", "Job deleted.");
        return "redirect:/admin";
    }
}

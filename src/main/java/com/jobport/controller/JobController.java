package com.jobport.controller;

import com.jobport.model.*;
import com.jobport.service.ApplicationService;
import com.jobport.service.JobService;
import com.jobport.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
public class JobController {

    @Autowired
    private JobService jobService;

    @Autowired
    private UserService userService;

    @Autowired
    private ApplicationService applicationService;

    // Public: List/search jobs
    @GetMapping("/jobs")
    public String listJobs(@RequestParam(required = false) String keyword,
                           @RequestParam(required = false) String jobType,
                           Model model, HttpSession session) {
        List<Job> jobs = jobService.searchJobsWithFilter(keyword, jobType);
        model.addAttribute("jobs", jobs);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedType", jobType);
        model.addAttribute("jobTypes", JobType.values());

        Long userId = (Long) session.getAttribute("userId");
        model.addAttribute("loggedIn", userId != null);
        model.addAttribute("userRole", session.getAttribute("userRole"));
        return "jobs/list";
    }

    // Public: Job detail
    @GetMapping("/jobs/{id}")
    public String jobDetail(@PathVariable Long id, Model model, HttpSession session) {
        return jobService.findById(id).map(job -> {
            model.addAttribute("job", job);
            Long userId = (Long) session.getAttribute("userId");
            if (userId != null) {
                userService.findById(userId).ifPresent(user -> {
                    boolean applied = applicationService.hasApplied(job, user);
                    model.addAttribute("hasApplied", applied);
                });
            }
            model.addAttribute("loggedIn", userId != null);
            model.addAttribute("userRole", session.getAttribute("userRole"));
            model.addAttribute("applicationCount", applicationService.findByJob(job).size());
            return "jobs/detail";
        }).orElse("redirect:/jobs");
    }

    // Recruiter: Show post job form
    @GetMapping("/jobs/post")
    public String postJobForm(Model model, HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        if (!"RECRUITER".equals(role) && !"ADMIN".equals(role)) {
            return "redirect:/dashboard/student";
        }
        model.addAttribute("job", new Job());
        model.addAttribute("jobTypes", JobType.values());
        return "jobs/post";
    }

    // Recruiter: Submit post job form
    @PostMapping("/jobs/post")
    public String postJob(@Valid @ModelAttribute("job") Job job,
                          BindingResult result,
                          HttpSession session,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("jobTypes", JobType.values());
            return "jobs/post";
        }

        Long userId = (Long) session.getAttribute("userId");
        userService.findById(userId).ifPresent(user -> {
            job.setRecruiter(user);
            jobService.save(job);
        });

        redirectAttributes.addFlashAttribute("success", "Job posted successfully!");
        return "redirect:/dashboard/recruiter";
    }

    // Recruiter: Edit job form
    @GetMapping("/jobs/{id}/edit")
    public String editJobForm(@PathVariable Long id, Model model, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        return jobService.findById(id).map(job -> {
            if (!job.getRecruiter().getId().equals(userId) && !"ADMIN".equals(session.getAttribute("userRole"))) {
                return "redirect:/dashboard/recruiter";
            }
            model.addAttribute("job", job);
            model.addAttribute("jobTypes", JobType.values());
            return "jobs/edit";
        }).orElse("redirect:/dashboard/recruiter");
    }

    // Recruiter: Submit edit job
    @PostMapping("/jobs/{id}/edit")
    public String updateJob(@PathVariable Long id,
                            @Valid @ModelAttribute("job") Job updatedJob,
                            BindingResult result,
                            HttpSession session,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("jobTypes", JobType.values());
            return "jobs/edit";
        }

        Long userId = (Long) session.getAttribute("userId");
        jobService.findById(id).ifPresent(existing -> {
            if (existing.getRecruiter().getId().equals(userId) || "ADMIN".equals(session.getAttribute("userRole"))) {
                existing.setTitle(updatedJob.getTitle());
                existing.setCompany(updatedJob.getCompany());
                existing.setLocation(updatedJob.getLocation());
                existing.setDescription(updatedJob.getDescription());
                existing.setRequirements(updatedJob.getRequirements());
                existing.setSalary(updatedJob.getSalary());
                existing.setJobType(updatedJob.getJobType());
                existing.setActive(updatedJob.isActive());
                jobService.save(existing);
            }
        });

        redirectAttributes.addFlashAttribute("success", "Job updated successfully!");
        return "redirect:/dashboard/recruiter";
    }

    // Recruiter: Delete job
    @PostMapping("/jobs/{id}/delete")
    public String deleteJob(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        Long userId = (Long) session.getAttribute("userId");
        jobService.findById(id).ifPresent(job -> {
            if (job.getRecruiter().getId().equals(userId) || "ADMIN".equals(session.getAttribute("userRole"))) {
                jobService.deleteJob(id);
            }
        });
        redirectAttributes.addFlashAttribute("success", "Job deleted.");
        return "redirect:/dashboard/recruiter";
    }

    // Student: Apply for job
    @PostMapping("/jobs/{id}/apply")
    public String applyJob(@PathVariable Long id,
                           @RequestParam(required = false) MultipartFile resume,
                           @RequestParam(required = false) String coverLetter,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        String role = (String) session.getAttribute("userRole");
        if (!"STUDENT".equals(role)) {
            redirectAttributes.addFlashAttribute("error", "Only students can apply for jobs.");
            return "redirect:/jobs/" + id;
        }

        Long userId = (Long) session.getAttribute("userId");
        jobService.findById(id).ifPresent(job -> {
            userService.findById(userId).ifPresent(student -> {
                if (!applicationService.hasApplied(job, student)) {
                    try {
                        applicationService.apply(job, student, resume, coverLetter);
                    } catch (IOException e) {
                        // log error; application still saved without resume
                    }
                }
            });
        });

        redirectAttributes.addFlashAttribute("success", "Application submitted successfully!");
        return "redirect:/dashboard/student";
    }
}

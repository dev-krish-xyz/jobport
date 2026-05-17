package com.jobport.controller;

import com.jobport.service.JobService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @Autowired
    private JobService jobService;

    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        model.addAttribute("featuredJobs", jobService.findAllActive().stream().limit(6).toList());
        model.addAttribute("totalJobs", jobService.countActive());
        model.addAttribute("loggedIn", session.getAttribute("userId") != null);
        model.addAttribute("userRole", session.getAttribute("userRole"));
        return "index";
    }
}

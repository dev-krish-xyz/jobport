package com.jobport.controller;

import com.jobport.model.Role;
import com.jobport.model.User;
import com.jobport.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error, Model model) {
        model.addAttribute("error", error);
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {
        return userService.login(email, password).map(user -> {
            session.setAttribute("userId", user.getId());
            session.setAttribute("userName", user.getName());
            session.setAttribute("userRole", user.getRole().name());

            if (user.getRole() == Role.ADMIN) return "redirect:/admin";
            if (user.getRole() == Role.RECRUITER) return "redirect:/dashboard/recruiter";
            return "redirect:/dashboard/student";
        }).orElseGet(() -> {
            redirectAttributes.addFlashAttribute("error", "Invalid email or password");
            return "redirect:/login";
        });
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("roles", new Role[]{Role.STUDENT, Role.RECRUITER});
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") User user,
                           BindingResult result,
                           @RequestParam String confirmPassword,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        model.addAttribute("roles", new Role[]{Role.STUDENT, Role.RECRUITER});

        if (result.hasErrors()) return "auth/register";

        if (!user.getPassword().equals(confirmPassword)) {
            model.addAttribute("passwordError", "Passwords do not match");
            return "auth/register";
        }

        if (userService.emailExists(user.getEmail())) {
            model.addAttribute("emailError", "Email already registered");
            return "auth/register";
        }

        // Prevent self-registration as ADMIN
        if (user.getRole() == Role.ADMIN) user.setRole(Role.STUDENT);

        userService.register(user);
        redirectAttributes.addFlashAttribute("success", "Account created! Please login.");
        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}

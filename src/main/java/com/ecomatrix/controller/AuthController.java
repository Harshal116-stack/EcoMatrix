package com.ecomatrix.controller;
import com.ecomatrix.dto.RegisterForm;
import com.ecomatrix.entity.Role;
import com.ecomatrix.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {
    private final UserService userService;
    public AuthController(UserService userService) { this.userService = userService; }

    @GetMapping("/register")
    public String showForm(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String submit(@Valid @ModelAttribute("registerForm") RegisterForm form, BindingResult result, Model model) {
        if (form.getEmail() != null && userService.emailTaken(form.getEmail())) {
            result.rejectValue("email", "duplicate", "An account with this email already exists");
        }
        if (form.getRole() != null && form.getRole().trim().equalsIgnoreCase("ADMIN")) {
            result.rejectValue("role", "forbidden", "Administrative registration is strictly prohibited.");
        }
        if (result.hasErrors()) { return "register"; }
        Role role;
        try {
            role = Role.valueOf(form.getRole().toUpperCase());
        } catch (Exception e) {
            result.rejectValue("role", "invalid", "Invalid role selected.");
            return "register";
        }
        if (role == Role.ADMIN) {
            result.rejectValue("role", "forbidden", "Administrative registration is strictly prohibited.");
            return "register";
        }
        userService.register(form.getFullName(), form.getEmail(), form.getPassword(), form.getPhone(), role);
        return "redirect:/login?registered=true";
    }
}

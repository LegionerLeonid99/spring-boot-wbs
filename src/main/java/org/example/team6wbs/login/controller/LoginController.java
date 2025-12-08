package org.example.team6wbs.login.controller;

import jakarta.servlet.http.HttpSession;
import org.example.team6wbs.login.entity.Role;
import org.example.team6wbs.login.entity.User;
import org.example.team6wbs.login.repository.LoginRepository;
import org.example.team6wbs.login.service.LoginService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;


@Controller
@RequestMapping("/login")
public class LoginController {


    private final LoginService loginService;
    private final LoginRepository loginRepository;

    public LoginController(LoginService loginService, LoginRepository loginRepository) {
        this.loginService = loginService;
        this.loginRepository = loginRepository;
    }

    @GetMapping
    public String LoginPage() {
        return "login";
    }

    @PostMapping
    public String login(@RequestParam String username, @RequestParam String password, HttpSession session) {
        // Add null/empty validation
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return "redirect:/login?error=true";
        }

        boolean authenticated = loginService.login(username.trim(), password);
        if (!authenticated) {
            return "redirect:/login?error=true";
        }

        // Fetch the user after successful authentication
        User user = loginRepository.findByUsername(username.trim());
        if (user == null) {
            return "redirect:/login?error=true";
        }

        // Store user and role in session
        session.setAttribute("loggedInUser", user);
        String roleName = user.getRole() != null ? user.getRole().name() : "USER";
        session.setAttribute("userRole", roleName);

        // Decide redirect based on actual user role
        if (Role.ADMIN.name().equalsIgnoreCase(roleName)) {
            return "redirect:/adminDashboard";
        }
        else if (Role.SENIOR_STAFF.name().equalsIgnoreCase(roleName)) {
            return "redirect:/seniorStaffDashboard";
        }

        return "redirect:/staffDashboard";
    }


    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

}
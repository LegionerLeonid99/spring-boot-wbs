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
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return "redirect:/login?error=true";
        }

        boolean authenticated = loginService.login(username.trim(), password);
        if (!authenticated) {
            return "redirect:/login?error=true";
        }

        User user = loginRepository.findByUsername(username.trim());
        if (user == null) {
            return "redirect:/login?error=true";
        }

        session.setAttribute("loggedInUser", user);
        Role role = user.getRole() != null ? user.getRole() : Role.STAFF;
        session.setAttribute("userRole", role.name());

        String target;
        if (role == Role.ADMIN) {
            target = "/admin/dashboard";
        } else if (role == Role.SENIOR_STAFF) {
            target = "/seniorStaffDashboard";
        } else {
            target = "/staffDashboard";
        }

        return "redirect:/staffDashboard";
    }


    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

}
package org.example.team6wbs.login.controller;

import org.example.team6wbs.login.service.LoginService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
@RequestMapping("/login")
public class LoginController {

    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    @GetMapping
    public String LoginPage() {
        return "login";
    }

    @PostMapping
    public String Login(@RequestParam String username, @RequestParam String password) {
        if (loginService.login(username, password)) {

            if (username.equals("admin")) {
                return "AdminDashboard";
            }

            return "redirect:/forms/1";
        }

        return "login";
    }

}
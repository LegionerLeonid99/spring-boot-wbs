package org.example.team6wbs.login.controller;

import org.example.team6wbs.login.service.LoginService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/register")
public class RegisterController {

    private final LoginService loginService;

    public RegisterController(LoginService loginService) {
        this.loginService = loginService;
    }

    @GetMapping
    public String RegisterPage() {
        return "register";
    }
    @PostMapping
    public String RegisterProcess(@RequestParam String username,
                                  @RequestParam String password,
                                  @RequestParam String role) {

        loginService.registerUser(username, password, role);
        return "redirect:/login";

    }}

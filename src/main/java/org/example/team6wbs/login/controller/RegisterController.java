package org.example.team6wbs.login.controller;

import org.example.team6wbs.hospitals.service.HospitalService;
import org.example.team6wbs.login.service.LoginService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/register")
public class RegisterController {

    private final LoginService loginService;
    private final HospitalService hospitalService;

    public RegisterController(LoginService loginService, HospitalService hospitalService) {
        this.loginService = loginService;
        this.hospitalService = hospitalService;
    }

    @GetMapping
    public String RegisterPage(Model model) {
        model.addAttribute("hospitals", hospitalService.getAllHospitals());
        return "register";
    }
    @PostMapping
    public String RegisterProcess(@RequestParam String username,
                                  @RequestParam String password,
                                  @RequestParam String role,
                                  @RequestParam(required = false) Long hospitalId) {

        loginService.registerUser(username, password, role, hospitalId);
        return "redirect:/login";

    }}

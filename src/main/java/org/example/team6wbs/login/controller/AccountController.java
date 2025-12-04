package org.example.team6wbs.login.controller;

import org.example.team6wbs.login.entity.Role;
import org.example.team6wbs.login.entity.User;
import org.example.team6wbs.login.repository.LoginRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


@Controller
@RequestMapping("/accounts")

public class AccountController {

    private final LoginRepository loginRepository;

    public AccountController(LoginRepository loginRepository) {
        this.loginRepository = loginRepository;
    }


    @GetMapping
    public String AccountsPage(Model model) {
        model.addAttribute("logins", loginRepository.findAll());
        return "accounts";
    }

    @PostMapping("/edit")
    public String editUser(@RequestParam Long id,
                           @RequestParam String username,
                           @RequestParam String password,
                           @RequestParam String role) {
        User user = loginRepository.findById(id).orElse(null);

        if (user != null) {
            user.setUsername(username);
            user.setPassword(password);
            user.setRole(Role.valueOf(role));
            loginRepository.save(user);
        }

        return "redirect:/accounts";
    }

    @PostMapping("/delete")
    public String deleteUser(@RequestParam Long id) {
        loginRepository.deleteById(id);
        return "redirect:/accounts";
    }


}



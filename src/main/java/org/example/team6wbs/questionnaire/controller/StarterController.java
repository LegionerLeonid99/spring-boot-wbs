package org.example.team6wbs.questionnaire.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class StarterController {

    @GetMapping("/")
    public String home() {return "redirect:/questionnaire/start";}
}

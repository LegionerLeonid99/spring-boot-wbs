package org.example.team6wbs;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping({"/", "/homepage"})
    public String home() {
        // This corresponds to src/main/resources/templates/homepage.html
        return "homepage";
    }
}
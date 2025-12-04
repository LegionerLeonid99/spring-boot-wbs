package org.example.team6wbs.dashboard;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SeniorStaffController {
    @GetMapping("/seniorStaffDashboard")
    public String adminDashboard(){
        return "dashboards/seniorStaffDashboard";
    }
}
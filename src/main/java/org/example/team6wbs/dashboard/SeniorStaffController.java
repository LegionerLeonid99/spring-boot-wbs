package org.example.team6wbs.dashboard;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SeniorStaffController {
    @GetMapping("/seniorStaffDashboard")

    public String seniorStaffDashboard(HttpSession session) {

        String role = (String) session.getAttribute("userRole");

        if (role == null || (!role.equals("SENIOR_STAFF") && !role.equals("ADMIN"))) {
            return "redirect:/login";
        }

        return "dashboards/seniorStaffDashboard";

    }
}


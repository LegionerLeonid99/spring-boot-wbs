package org.example.team6wbs.dashboard;

import jakarta.servlet.http.HttpSession;
import org.example.team6wbs.login.entity.User;
import org.example.team6wbs.questionnaire.service.QuestionnaireService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class StaffDashboardController {

    private final QuestionnaireService questionnaireService;

    public StaffDashboardController(QuestionnaireService questionnaireService) {
        this.questionnaireService = questionnaireService;
    }

    @GetMapping("/staffDashboard")
    public String staffDashboard(HttpSession session, Model model){
        User loggedInUser = (User) session.getAttribute("loggedInUser");

        // Require login to access dashboard
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        // Get user's session history
        var userSessions = questionnaireService.getSessionsByUser(loggedInUser);
        model.addAttribute("loggedInUser", loggedInUser);
        model.addAttribute("userSessions", userSessions);
        return "dashboards/staffDashboard";
    }

    @GetMapping("/patientCases")
    public String patientCases(){
        return "patientCases";
    }


}


package org.example.team6wbs.dashboard;

import org.example.team6wbs.questionnaire.repository.QuestionnaireSessionRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;


import java.util.List;
import java.util.Map;

@Controller

public class StaffDashboardController {
    private final QuestionnaireSessionRepository repository;
    private final JdbcTemplate jdbc;

    public StaffDashboardController(QuestionnaireSessionRepository repository, JdbcTemplate jdbc) {
        this.repository = repository;
        this.jdbc = jdbc;
    }

    @GetMapping("/staffDashboard")
    public String staffDashboard() {
        return "dashboards/staffDashboard";
    }

    @GetMapping("/patientCases")
    public String viewPatientCases(Model model) {
        List<Map<String, Object>> patientCases = repository.findPatientCase();
        model.addAttribute("patientCases", patientCases);
        return "patientCases";
    }

    @GetMapping("/educationalCases")
    public String viewEducationalCases(Model model) {
        List<Map<String, Object>> educationalCases = repository.findEducationalCase();
        model.addAttribute("educationalCases", educationalCases);
        return "educationalCases";
    }

    @GetMapping("/patientCases/{caseId}")
    public String viewPatientCase(@PathVariable String caseId, Model model) {
        try {
            String sql = "SELECT * FROM questionnaire_sessions WHERE case_id = ?";
            Map<String, Object> session = jdbc.queryForMap(sql, caseId);

            model.addAttribute("session", session);
            //return "patientCases";  FIX THIS
            return "patientCases";

        } catch (Exception e) {
            model.addAttribute("error", "No case found: " + caseId);
            return "error";
        }
    }

}


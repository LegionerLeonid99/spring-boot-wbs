package org.example.team6wbs;

import org.example.team6wbs.questionnaire.repository.QuestionnaireSessionRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Map;

@Controller
public class HomeController {

    private final QuestionnaireSessionRepository questionnaireSessionRepository;

    public HomeController(QuestionnaireSessionRepository questionnaireSessionRepository) {
        this.questionnaireSessionRepository = questionnaireSessionRepository;
    }

    @GetMapping("/")
    public String homepage() {
        return "homepage";
    }

    @GetMapping("/homepage")
    public String homepageAlias() {
        return "homepage";
    }

    @GetMapping("/patientCases")
    public String viewPatientCases(Model model) {
        List<Map<String, Object>> patientCases = questionnaireSessionRepository.findPatientCase();
        model.addAttribute("patientCases", patientCases);
        return "patientCases";
    }

    @GetMapping("/educationalCases")
    public String viewEducationalCases(Model model) {
        List<Map<String, Object>> educationalCases = questionnaireSessionRepository.findEducationalCase();
        model.addAttribute("educationalCases", educationalCases);
        return "educationalCases";
    }
}
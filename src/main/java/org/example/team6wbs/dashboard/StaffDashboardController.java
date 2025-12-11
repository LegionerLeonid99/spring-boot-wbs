package org.example.team6wbs.dashboard;

import jakarta.servlet.http.HttpSession;
import org.example.team6wbs.login.entity.User;
import org.example.team6wbs.login.repository.LoginRepository;
import org.example.team6wbs.questionnaire.entity.Session;
import org.example.team6wbs.questionnaire.repository.QuestionnaireSessionRepository;
import org.example.team6wbs.questionnaire.service.QuestionnaireService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class StaffDashboardController {

    private static final Logger log = LoggerFactory.getLogger(StaffDashboardController.class);
    private final QuestionnaireService questionnaireService;
    private final QuestionnaireSessionRepository questionnaireSessionRepository;
    private final LoginRepository loginRepository;

    public StaffDashboardController(QuestionnaireService questionnaireService,
                                    QuestionnaireSessionRepository questionnaireSessionRepository,
                                    LoginRepository loginRepository) {
        this.questionnaireService = questionnaireService;
        this.questionnaireSessionRepository = questionnaireSessionRepository;
        this.loginRepository = loginRepository;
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

        log.debug("=== Staff Dashboard ===");
        log.debug("Loading dashboard for user: {} ({} sessions)", loggedInUser.getUsername(), userSessions.size());

        // Create a map of session IDs to whether they have quiz results
        java.util.Map<Long, Boolean> sessionHasQuizResult = new java.util.HashMap<>();
        for (var userSession : userSessions) {
            if (userSession.getSessionType() == org.example.team6wbs.questionnaire.entity.Session.SessionType.EDUCATIONAL
                    && "quiz".equals(userSession.getEducationMode())) {
                boolean hasResult = questionnaireService.hasQuizResult(userSession.getId());
                sessionHasQuizResult.put(userSession.getId(), hasResult);

                log.debug("Session {} - Type: EDUCATIONAL, Mode: quiz, HasQuizResult: {}, CurrentProgressUrl: {}",
                        userSession.getId(), hasResult, userSession.getCurrentProgressUrl());
            } else {
                log.debug("Session {} - Type: {}, Mode: {}, CurrentProgressUrl: {}",
                        userSession.getId(),
                        userSession.getSessionType(),
                        userSession.getEducationMode(),
                        userSession.getCurrentProgressUrl());
            }
        }

        log.debug("=== End Staff Dashboard ===");

        model.addAttribute("loggedInUser", loggedInUser);
        model.addAttribute("userSessions", userSessions);
        model.addAttribute("sessionHasQuizResult", sessionHasQuizResult);
        return "dashboards/staffDashboard";
    }

    @PostMapping("/staffDashboard/deleteSession")
    public String deleteSession(HttpSession session, @RequestParam("sessionId") Long sessionId,
                                RedirectAttributes redirectAttributes) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");

        // Require login to access
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        try {
            // Verify the session belongs to the logged-in user
            var userSession = questionnaireService.getSession(sessionId);
            if (!userSession.getUser().getId().equals(loggedInUser.getId())) {
                redirectAttributes.addFlashAttribute("error", "You do not have permission to delete this session.");
                return "redirect:/staffDashboard";
            }

            // Delete the session
            questionnaireService.deleteSession(sessionId);
            redirectAttributes.addFlashAttribute("success", "Session deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting session: " + e.getMessage());
        }

        return "redirect:/staffDashboard";
    }

    @GetMapping("/patientCases")
    public String patientCases(Model model){
        List<Map<String, Object>> patientCases = questionnaireSessionRepository.findPatientCase();
        model.addAttribute("patientCases", patientCases);
        return "patientCases";
    }

    @GetMapping("/educationalCases")
    public String educationalCases(Model model){
        // Get all educational sessions
        List<Session> educationalSessions = questionnaireService.getAllEducationalSessions();

        // Load user information for each session
        for (Session session : educationalSessions) {
            if (session.getUser() != null && session.getUser().getId() != null) {
                User user = loginRepository.findById(session.getUser().getId()).orElse(null);
                if (user != null) {
                    session.getUser().setUsername(user.getUsername());
                }
            }
        }

        // Create a map of session IDs to whether they have quiz results
        Map<Long, Boolean> sessionHasQuizResult = new HashMap<>();
        for (Session session : educationalSessions) {
            if (session.getSessionType() == Session.SessionType.EDUCATIONAL
                    && "quiz".equals(session.getEducationMode())) {
                boolean hasResult = questionnaireService.hasQuizResult(session.getId());
                sessionHasQuizResult.put(session.getId(), hasResult);
            }
        }

        log.debug("Loaded {} educational cases", educationalSessions.size());

        model.addAttribute("educationalSessions", educationalSessions);
        model.addAttribute("sessionHasQuizResult", sessionHasQuizResult);
        return "educationalCases";
    }


}

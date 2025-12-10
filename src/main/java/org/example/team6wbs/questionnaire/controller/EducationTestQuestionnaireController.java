package org.example.team6wbs.questionnaire.controller;

import jakarta.servlet.http.HttpSession;
import org.example.team6wbs.complexity.record.CaseSeverityThresholds;
import org.example.team6wbs.complexity.record.ReferralDecisionResult;
import org.example.team6wbs.complexity.record.ReferralLevel;
import org.example.team6wbs.complexity.service.SeverityScoringService;
import org.example.team6wbs.questionnaire.dto.QuestionDto;
import org.example.team6wbs.questionnaire.entity.Answer;
import org.example.team6wbs.questionnaire.entity.Session;
import org.example.team6wbs.questionnaire.entity.SessionAnswer;
import org.example.team6wbs.questionnaire.repository.QuestionnaireSessionRepository;
import org.example.team6wbs.questionnaire.service.QuestionnaireService;
import org.example.team6wbs.questionnaire.service.QuestionnaireSessionService;
import org.example.team6wbs.viewQuestionnaireResults.QuestionnaireResults;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/education-test")
public class EducationTestQuestionnaireController {

    private final QuestionnaireService questionnaireService;
    private final SeverityScoringService severityScoringService;
    private static final Logger log = LoggerFactory.getLogger(EducationTestQuestionnaireController.class);
    private final QuestionnaireSessionRepository repository;
    private final JdbcTemplate jdbc;

    public EducationTestQuestionnaireController(QuestionnaireService questionnaireService,
                                                SeverityScoringService severityScoringService, QuestionnaireSessionRepository repository, JdbcTemplate jdbc) {
        this.questionnaireService = questionnaireService;
        this.severityScoringService = severityScoringService;
        this.repository = repository;
        this.jdbc = jdbc;
    }

    @GetMapping("/question")
    public String showQuestion(HttpSession session, @RequestParam("sessionId") Long sessionId,
                               @RequestParam(value = "category", required = false) String category,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        // Require login to access questionnaire
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        try {
            // Get session to retrieve initial weight
            Session questionnaireSession = questionnaireService.getSession(sessionId);
            Long initialWeight = questionnaireSession.getInitialWeight();

            QuestionDto question;

            //Check if we have a question to show from going back (flash attribute)
            if (model.containsAttribute("showQuestion")) {
                question = (QuestionDto) model.asMap().get("showQuestion");
            } else {
                //Get the current question normally, filtered by category if provided
                question = questionnaireService.getCurrentQuestionForSession(sessionId, category);
            }

            if (question == null) {
                // Questionnaire completed
                redirectAttributes.addAttribute("sessionId", sessionId);
                return "redirect:/education-test/viewResults";
            }

            model.addAttribute("question", question);
            model.addAttribute("sessionId", sessionId);
            if (category != null) model.addAttribute("category", category);
            if (initialWeight != null) model.addAttribute("initialWeight", initialWeight);
            model.addAttribute("hasPrevious", questionnaireService.hasPreviousQuestion(sessionId));
            model.addAttribute("urlPrefix", "/education-test");
            return "questionnaire/question";
        } catch (Exception e) {
            model.addAttribute("error", "Error loading question: " + e.getMessage());
            return "questionnaire/error";
        }
    }

    @PostMapping("/previous")
    public String goToPreviousQuestion(HttpSession session, @RequestParam("sessionId") Long sessionId,
                                       RedirectAttributes redirectAttributes) {
        // Require login to access questionnaire
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        try{
            //Get the previous question with its saved answer BEFORE removing anything
            QuestionDto previousQuestion = questionnaireService.getPreviousQuestionForSession(sessionId);

            if (previousQuestion == null) {
                //No previous question, go to start
                return "redirect:/questionnaire/start";
            }

            //Remove the last answer (current question's answer) to navigate back
            // The previous question's answer will remain saved and will be shown
            questionnaireService.removeLastAnswer(sessionId);

            // Pass the previous question through flash attribute so it shows with its saved answer
            redirectAttributes.addAttribute("showQuestion", previousQuestion);
            redirectAttributes.addAttribute("sessionId", sessionId);
            return "redirect:/education-test/question";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error going to previous question: " + e.getMessage());
            redirectAttributes.addAttribute("sessionId", sessionId);
            return "redirect:/education-test/question";
        }
    }

    @PostMapping("/answer")
    public String submitAnswer(HttpSession session, @RequestParam("sessionId") Long sessionId,
                               @RequestParam(value = "answerId", required = false) Long answerId,
                               @RequestParam("questionId") Long questionId,
                               @RequestParam(value = "category", required = false) String category,
                               RedirectAttributes redirectAttributes) {
        // Require login to access questionnaire
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        if (answerId == null) {
            redirectAttributes.addFlashAttribute("error", "Please select an answer before proceeding.");
            redirectAttributes.addAttribute("sessionId", sessionId);
            if (category != null) redirectAttributes.addAttribute("category", category);
            return "redirect:/education-test/question";
        }

        try {
            // Save the answer for the current question
            questionnaireService.saveAnswerForQuestion(sessionId, questionId, answerId);

            //Get the next question
            QuestionDto nextQuestion = questionnaireService.getNextQuestion(answerId, sessionId, category);

            if (nextQuestion == null) {
                // Questionnaire completed
                redirectAttributes.addAttribute("sessionId", sessionId);
                return "redirect:/education-test/viewResults";
            }

            redirectAttributes.addAttribute("sessionId", sessionId);
            if (category != null) redirectAttributes.addAttribute("category", category);
            return "redirect:/education-test/question";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error processing answer: " + e.getMessage());
            redirectAttributes.addAttribute("sessionId", sessionId);
            if (category != null) redirectAttributes.addAttribute("category", category);
            return "redirect:/education-test/question";
        }
    }

    @GetMapping("/viewResults")
    public String viewResults(HttpSession session, @RequestParam("sessionId") Long sessionId,
                              Model model) {
        // Require login to access questionnaire
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        try {
            // Get session to retrieve initial weight
            Session questionnaireSession = questionnaireService.getSession(sessionId);
            Long initialWeight = questionnaireSession.getInitialWeight();

            List<SessionAnswer> sessionAnswers = questionnaireService.getSessionAnswers(sessionId);

            if (sessionAnswers.isEmpty()) {
                model.addAttribute("error", "No answers found for this session. Please complete the questionnaire first.");
                return "questionnaire/error";
            }

            // Build map of questionId -> answerId for scoring
            Map<Long, Long> selectedAnswers = sessionAnswers.stream()
                    .collect(Collectors.toMap(
                            sa -> sa.getQuestion().getId(),
                            sa -> sa.getAnswer().getId()
                    ));

            // Calculate complexity score using SeverityScoringService
            ReferralDecisionResult result = severityScoringService.evaluate(selectedAnswers);

            int providedInitial = initialWeight == null ? 0 : initialWeight.intValue();

            if (providedInitial != 0) {
                CaseSeverityThresholds thresholds = severityScoringService.getThresholds();
                int combinedWeight = result.totalWeight() + providedInitial;
                ReferralLevel level;
                String guidance;

                if (combinedWeight >= thresholds.urgentReferral()) {
                    level = ReferralLevel.URGENT_REFERRAL;
                    guidance = "Urgent referral is strongly recommended.";
                } else if (combinedWeight >= thresholds.referral()) {
                    level = ReferralLevel.REFERRAL;
                    guidance = "Referral recommended when convenient.";
                } else {
                    level = ReferralLevel.MONITOR;
                    guidance = "Continue monitoring within current care pathway.";
                }

                // Replace result with combined-weight result for display
                result = new ReferralDecisionResult(combinedWeight, level, guidance);
                model.addAttribute("initialWeight", providedInitial);
            }

            // Build detailed summary with question texts and answer texts
            StringBuilder detailedSummary = new StringBuilder();

            try {
                String checkSql = "SELECT COUNT(*) FROM questionnaire_sessions WHERE session_id = ?";
                Integer count = jdbc.queryForObject(checkSql, Integer.class, sessionId);

                if (count == 0) {
                    repository.saveResults(
                            sessionId,
                            "EDUCATIONAL",
                            "EDU_CASE" + sessionId,
                            result.referralLevel().toString(),
                            result.guidance(),
                            detailedSummary.toString()
                    );
                }
            }
            catch (Exception e) {
                repository.saveResults(
                        sessionId,
                        "EDUCATIONAL",
                        "EDU_CASE" + sessionId,
                        result.referralLevel().toString(),
                        result.guidance(),
                        detailedSummary.toString()
                );
            }



            for (SessionAnswer sa : sessionAnswers) {
                // Load full question and answer details for display
                QuestionDto questionDto = questionnaireService.getQuestionById(sa.getQuestion().getId());
                Answer answer = questionnaireService.getAnswerById(sa.getAnswer().getId());

                // Detailed summary (with texts)
                detailedSummary.append("<strong>Question ").append(sa.getQuestion().getId())
                        .append(":</strong> ").append(questionDto.getText())
                        .append("<br/><strong>Answer:</strong> ")
                        .append(answer.getText())
                        .append("<br/><br/>");
            }

            // Create results object with detailed information
            QuestionnaireResults results = new QuestionnaireResults(
                    result.referralLevel().toString(),
                    "You answered " + sessionAnswers.size() + " question(s). " + result.guidance(),
                    detailedSummary.toString(),
                    "SESSION-" + sessionId
            );

            model.addAttribute("results", results);
            model.addAttribute("result", result);
            model.addAttribute("sessionId", sessionId);

            return "viewResults";
        } catch (Exception e) {
            log.error("Error calculating results for session {}", sessionId, e);
            model.addAttribute("error", "Error calculating results: " + e.getMessage());
            return "questionnaire/error";
        }
    }
}


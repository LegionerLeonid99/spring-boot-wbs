package org.example.team6wbs.questionnaire.controller;

import jakarta.servlet.http.HttpSession;
import org.example.team6wbs.complexity.record.CaseSeverityThresholds;
import org.example.team6wbs.complexity.record.ReferralDecisionResult;
import org.example.team6wbs.complexity.record.ReferralLevel;
import org.example.team6wbs.complexity.service.SeverityScoringService;
import org.example.team6wbs.questionnaire.dto.QuestionDto;
import org.example.team6wbs.questionnaire.dto.QuestionSummaryDto;
import org.example.team6wbs.questionnaire.entity.Answer;
import org.example.team6wbs.questionnaire.entity.Session;
import org.example.team6wbs.questionnaire.entity.SessionAnswer;
import org.example.team6wbs.questionnaire.entity.SessionAnswer;
import org.example.team6wbs.questionnaire.repository.QuestionnaireSessionRepository;
import org.example.team6wbs.questionnaire.service.QuestionnaireService;
import org.example.team6wbs.viewQuestionnaireResults.QuestionnaireResults;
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
import java.util.Optional;
import java.util.stream.Collectors;


// Controller to handle questionnaire flow

@Controller
@RequestMapping("/questionnaire")
public class QuestionnaireController {

    private final QuestionnaireService questionnaireService;
    private final SeverityScoringService severityScoringService;
    private static final Logger log = LoggerFactory.getLogger(QuestionnaireController.class);
    private final QuestionnaireSessionRepository questionnaireSessionRepository;
    private final JdbcTemplate jdbc;


    //andzhelina added
    public QuestionnaireController(QuestionnaireService questionnaireService,
                                   SeverityScoringService severityScoringService,
                                   QuestionnaireSessionRepository questionnaireSessionRepository, JdbcTemplate jdbc) {
        this.questionnaireService = questionnaireService;
        this.severityScoringService = severityScoringService;
        this.questionnaireSessionRepository = questionnaireSessionRepository;
        this.jdbc = jdbc;

    }

    @GetMapping("/start")
    public String startQuestionnaire(HttpSession session, Model model, @RequestParam(value = "initialWeight", required = false) Long initialWeight) {
        // Require login to access questionnaire
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        CaseSeverityThresholds thresholds = severityScoringService.getThresholds();
        model.addAttribute("monitorThreshold", thresholds.monitor());
        model.addAttribute("referralThreshold", thresholds.referral());
        model.addAttribute("urgentThreshold", thresholds.urgentReferral());

        // If the form flow forwarded an initial weight, add it to the model for display on the page
        if (initialWeight != null) {
            model.addAttribute("initialWeight", initialWeight);
        }

        return "questionnaire/start";
    }

    @PostMapping("/start")
    public String createSession(HttpSession session, @RequestParam("sessionType") String sessionType,
                                @RequestParam(value = "initialWeight", required = false) Long initialWeight,
                                RedirectAttributes redirectAttributes) {
        // Require login to access questionnaire
        org.example.team6wbs.login.entity.User loggedInUser = (org.example.team6wbs.login.entity.User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        Session.SessionType type = Session.SessionType.valueOf(sessionType.toUpperCase());

        // Create session with initial weight and user
        Session questionnaireSession;
        if (initialWeight != null) {
            questionnaireSession = questionnaireService.createSession(type, initialWeight, loggedInUser);
        } else {
            questionnaireSession = questionnaireService.createSession(type, loggedInUser);
        }

        redirectAttributes.addAttribute("sessionId", questionnaireSession.getId());

        //Redirect Educational sessions to education options
        if (type == Session.SessionType.EDUCATIONAL) {
            redirectAttributes.addAttribute("sessionId", questionnaireSession.getId());
            return "redirect:/questionnaire/education/options";
        }

        // For Patient Case: redirect to Categories page first
        if (type == Session.SessionType.PATIENT_CASE) {
            return "redirect:/categories?sessionId=" + questionnaireSession.getId();
        }

        return "redirect:/questionnaire/question";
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
                // Questionnaire completed - redirect to summary page
                redirectAttributes.addAttribute("sessionId", sessionId);
                return "redirect:/questionnaire/summary";
            }

            model.addAttribute("question", question);
            model.addAttribute("sessionId", sessionId);
            if (category != null) model.addAttribute("category", category);
            if (initialWeight != null) model.addAttribute("initialWeight", initialWeight);
            model.addAttribute("hasPrevious", questionnaireService.hasPreviousQuestion(sessionId));
            return "questionnaire/question";
        } catch (Exception e) {
            model.addAttribute("error", "Error loading question: " + e.getMessage());
            return "questionnaire/error";
        }
    }

    @PostMapping("/previous")
    public String goToPreviousQuestion(HttpSession session, @RequestParam("sessionId") Long sessionId,
                                       @RequestParam(value = "category", required = false) String category,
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
            redirectAttributes.addFlashAttribute("showQuestion", previousQuestion);
            redirectAttributes.addAttribute("sessionId", sessionId);
            if (category != null) {
                redirectAttributes.addAttribute("category", category);
            }
            return "redirect:/questionnaire/question";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error going to previous question: " + e.getMessage());
            redirectAttributes.addAttribute("sessionId", sessionId);
            if (category != null) {
                redirectAttributes.addAttribute("category", category);
            }
            return "redirect:/questionnaire/question";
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
            return "redirect:/questionnaire/question";
        }

        try {
            // Save the answer for the current question
            questionnaireService.saveAnswerForQuestion(sessionId, questionId, answerId);

            //Get the next question
            QuestionDto nextQuestion = questionnaireService.getNextQuestion(answerId, sessionId, category);

            if (nextQuestion == null) {
                // Questionnaire completed - redirect to summary page
                redirectAttributes.addAttribute("sessionId", sessionId);
                return "redirect:/questionnaire/summary";
            }

            redirectAttributes.addAttribute("sessionId", sessionId);
            if (category != null) redirectAttributes.addAttribute("category", category);
            return "redirect:/questionnaire/question";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error processing answer: " + e.getMessage());
            redirectAttributes.addAttribute("sessionId", sessionId);
            if (category != null) redirectAttributes.addAttribute("category", category);
            return "redirect:/questionnaire/question";
        }
    }

    @GetMapping("/complete")
    public String completeQuestionnaire(HttpSession session, @RequestParam("sessionId") Long sessionId,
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
    public String completeQuestionnaire(HttpSession session, @RequestParam("sessionId") Long sessionId,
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

            // Persist results if not already saved (use repository check instead of raw SQL)
            try {
                boolean exists = questionnaireSessionRepository.existsById(sessionId);
                if (!exists) {
                    questionnaireSessionRepository.saveResults(
                            sessionId,
                            questionnaireSession.getType().toString(),
                            "PAT_CASE" + sessionId,
                            result.referralLevel().toString(),
                            result.guidance(),
                            detailedSummary.toString()
                    );
                }
            } catch (Exception e) {
                // Fallback: attempt to save even if exists check failed
                try {
                    questionnaireSessionRepository.saveResults(
                            sessionId,
                            questionnaireSession.getType().toString(),
                            "PAT_CASE" + sessionId,
                            result.referralLevel().toString(),
                            result.guidance(),
                            detailedSummary.toString()
                    );
                } catch (Exception ex) {
                    log.error("Failed to save results for session {}: {}", sessionId, ex.getMessage(), ex);
                }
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


    //andzhelina added get mapping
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


    @GetMapping("/resume")
    public String resumeQuestionnaire(HttpSession session, @RequestParam("sessionId") Long sessionId,
                                      RedirectAttributes redirectAttributes) {
        // Require login to access questionnaire
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        redirectAttributes.addAttribute("sessionId", sessionId);
        return "redirect:/questionnaire/question";
        // Require login to access questionnaire
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        redirectAttributes.addAttribute("sessionId", sessionId);
        return "redirect:/questionnaire/question";
    }

    @GetMapping("/summary")
    public String showSummary(HttpSession session, @RequestParam("sessionId") Long sessionId,
                              Model model) {
        // Require login to access questionnaire
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        try {
            List<QuestionSummaryDto> summaries = questionnaireService.getQuestionSummary(sessionId);

            if (summaries.isEmpty()) {
                model.addAttribute("error", "No answers found for this session. Please complete the questionnaire first.");
                return "questionnaire/error";
            }

            model.addAttribute("summaries", summaries);
            model.addAttribute("sessionId", sessionId);
            return "questionnaire/summary";
        } catch (Exception e) {
            log.error("Error loading summary for session {}", sessionId, e);
            model.addAttribute("error", "Error loading summary: " + e.getMessage());
            return "questionnaire/error";
        }
    }

    @GetMapping("/summary/edit")
    public String editAnswerFromSummary(HttpSession session, @RequestParam("sessionId") Long sessionId,
                                        @RequestParam("questionId") Long questionId,
                                        @RequestParam(value = "category", required = false) String category,
                                        RedirectAttributes redirectAttributes) {
        // Require login to access questionnaire
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        try {
            // Get all answers sorted by answered_at
            List<SessionAnswer> allAnswers = questionnaireService.getSessionAnswers(sessionId);
            List<SessionAnswer> sortedAnswers = allAnswers.stream()
                    .sorted((sa1, sa2) -> sa1.getAnsweredAt().compareTo(sa2.getAnsweredAt()))
                    .collect(Collectors.toList());

            // Find the position of this question and remove all answers after it
            boolean found = false;
            for (SessionAnswer sa : sortedAnswers) {
                if (sa.getQuestion().getId().equals(questionId)) {
                    found = true;
                    // Continue to find and remove subsequent answers
                    int index = sortedAnswers.indexOf(sa);
                    for (int i = index + 1; i < sortedAnswers.size(); i++) {
                        questionnaireService.removeAnswerForQuestion(sessionId, sortedAnswers.get(i).getQuestion().getId());
                    }
                    break;
                }
            }

            if (!found) {
                redirectAttributes.addFlashAttribute("error", "Question not found in session.");
                redirectAttributes.addAttribute("sessionId", sessionId);
                return "redirect:/questionnaire/summary";
            }

            // Mark session as not completed since we're editing
            Session questionnaireSession = questionnaireService.getSession(sessionId);
            questionnaireSession.setIsCompleted(false);
            questionnaireService.updateSession(questionnaireSession);

            // Get the question DTO to show it with its saved answer
            QuestionDto questionDto = questionnaireService.getQuestionById(questionId);
            // Mark the saved answer if it exists
            Optional<SessionAnswer> existingAnswer = questionnaireService.getSessionAnswerForQuestion(sessionId, questionId);
            if (existingAnswer.isPresent()) {
                questionDto.setSelectedAnswerId(existingAnswer.get().getAnswer().getId());
            }

            String questionCategory = category != null ? category : questionDto.getCategory();

            // Pass the question through flash attribute so it shows with its saved answer
            redirectAttributes.addFlashAttribute("showQuestion", questionDto);
            redirectAttributes.addAttribute("sessionId", sessionId);
            if (questionCategory != null && !questionCategory.isEmpty()) {
                redirectAttributes.addAttribute("category", questionCategory);
            }
            return "redirect:/questionnaire/question";
        } catch (Exception e) {
            log.error("Error editing answer from summary for session {}", sessionId, e);
            redirectAttributes.addFlashAttribute("error", "Error editing answer: " + e.getMessage());
            redirectAttributes.addAttribute("sessionId", sessionId);
            return "redirect:/questionnaire/summary";
        }
    }

    @GetMapping("/summary")
    public String showSummary(HttpSession session, @RequestParam("sessionId") Long sessionId,
                              Model model) {
        // Require login to access questionnaire
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        try {
            List<QuestionSummaryDto> summaries = questionnaireService.getQuestionSummary(sessionId);

            if (summaries.isEmpty()) {
                model.addAttribute("error", "No answers found for this session. Please complete the questionnaire first.");
                return "questionnaire/error";
            }

            model.addAttribute("summaries", summaries);
            model.addAttribute("sessionId", sessionId);
            return "questionnaire/summary";
        } catch (Exception e) {
            log.error("Error loading summary for session {}", sessionId, e);
            model.addAttribute("error", "Error loading summary: " + e.getMessage());
            return "questionnaire/error";
        }
    }

    @GetMapping("/summary/edit")
    public String editAnswerFromSummary(HttpSession session, @RequestParam("sessionId") Long sessionId,
                                        @RequestParam("questionId") Long questionId,
                                        @RequestParam(value = "category", required = false) String category,
                                        RedirectAttributes redirectAttributes) {
        // Require login to access questionnaire
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        try {
            // Get all answers sorted by answered_at
            List<SessionAnswer> allAnswers = questionnaireService.getSessionAnswers(sessionId);
            List<SessionAnswer> sortedAnswers = allAnswers.stream()
                    .sorted((sa1, sa2) -> sa1.getAnsweredAt().compareTo(sa2.getAnsweredAt()))
                    .collect(Collectors.toList());

            // Find the position of this question and remove all answers after it
            boolean found = false;
            for (SessionAnswer sa : sortedAnswers) {
                if (sa.getQuestion().getId().equals(questionId)) {
                    found = true;
                    // Continue to find and remove subsequent answers
                    int index = sortedAnswers.indexOf(sa);
                    for (int i = index + 1; i < sortedAnswers.size(); i++) {
                        questionnaireService.removeAnswerForQuestion(sessionId, sortedAnswers.get(i).getQuestion().getId());
                    }
                    break;
                }
            }

            if (!found) {
                redirectAttributes.addFlashAttribute("error", "Question not found in session.");
                redirectAttributes.addAttribute("sessionId", sessionId);
                return "redirect:/questionnaire/summary";
            }

            // Mark session as not completed since we're editing
            Session questionnaireSession = questionnaireService.getSession(sessionId);
            questionnaireSession.setIsCompleted(false);
            questionnaireService.updateSession(questionnaireSession);

            // Get the question DTO to show it with its saved answer
            QuestionDto questionDto = questionnaireService.getQuestionById(questionId);
            // Mark the saved answer if it exists
            Optional<SessionAnswer> existingAnswer = questionnaireService.getSessionAnswerForQuestion(sessionId, questionId);
            if (existingAnswer.isPresent()) {
                questionDto.setSelectedAnswerId(existingAnswer.get().getAnswer().getId());
            }

    @PostMapping("/summary/confirm")
    public String confirmAndContinue(HttpSession session, @RequestParam("sessionId") Long sessionId,
                                     RedirectAttributes redirectAttributes) {
        // Require login to access questionnaire
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        try {
            // Mark session as completed
            Session questionnaireSession = questionnaireService.getSession(sessionId);
            questionnaireSession.setIsCompleted(true);
            questionnaireService.updateSession(questionnaireSession);

            redirectAttributes.addAttribute("sessionId", sessionId);
            return "redirect:/questionnaire/viewResults";
        } catch (Exception e) {
            log.error("Error confirming summary for session {}", sessionId, e);
            redirectAttributes.addFlashAttribute("error", "Error confirming: " + e.getMessage());
            redirectAttributes.addAttribute("sessionId", sessionId);
            return "redirect:/questionnaire/summary";
        }
    }
}

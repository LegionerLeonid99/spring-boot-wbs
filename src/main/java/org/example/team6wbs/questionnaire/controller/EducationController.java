package org.example.team6wbs.questionnaire.controller;

import jakarta.servlet.http.HttpSession;
import org.example.team6wbs.complexity.record.ReferralDecisionResult;
import org.example.team6wbs.complexity.service.SeverityScoringService;
import org.example.team6wbs.questionnaire.dto.QuestionDto;
import org.example.team6wbs.questionnaire.entity.QuestionCategory;
import org.example.team6wbs.questionnaire.service.AiService;
import org.example.team6wbs.questionnaire.service.QuestionAdminService;
import org.example.team6wbs.questionnaire.service.QuestionnaireService;
import org.example.team6wbs.questionnaire.service.ScenarioAdminService;
import org.example.team6wbs.questionnaire.service.QuizPdfService;
import org.example.team6wbs.login.repository.LoginRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.example.team6wbs.questionnaire.dto.ScenarioDto;
import org.example.team6wbs.questionnaire.entity.QuizResult;
import org.example.team6wbs.questionnaire.repository.QuizResultRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.example.team6wbs.questionnaire.dto.AnswerDto;
import org.example.team6wbs.questionnaire.dto.QuizFeedbackRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.ArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
@RequestMapping("/questionnaire/education")
public class EducationController {

    private static final Logger log = LoggerFactory.getLogger(EducationController.class);

    private final QuestionAdminService questionAdminService;
    private final AiService aiService;
    private final SeverityScoringService severityScoringService;
    private final ScenarioAdminService scenarioAdminService;
    private final QuestionnaireService questionnaireService;
    private final QuizResultRepository quizResultRepository;
    private final ObjectMapper objectMapper;
    private final QuizPdfService quizPdfService;
    private final LoginRepository loginRepository;

    public EducationController(QuestionAdminService questionAdminService,
                               AiService aiService,
                               SeverityScoringService severityScoringService,
                               ScenarioAdminService scenarioAdminService,
                               QuestionnaireService questionnaireService,
                               QuizResultRepository quizResultRepository,
                               QuizPdfService quizPdfService,
                               LoginRepository loginRepository) {
        this.questionAdminService = questionAdminService;
        this.aiService = aiService;
        this.severityScoringService = severityScoringService;
        this.scenarioAdminService = scenarioAdminService;
        this.questionnaireService = questionnaireService;
        this.quizResultRepository = quizResultRepository;
        this.objectMapper = new ObjectMapper();
        this.quizPdfService = quizPdfService;
        this.loginRepository = loginRepository;
    }

    @GetMapping("/options")
    public String educationOptions(HttpSession session, @RequestParam("sessionId") Long sessionId, Model model) {
        // Require login to access questionnaire
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        log.debug("=== Options Endpoint ===");
        log.debug("SessionId: {}", sessionId);

        // Store the current progress URL for resuming (when mode is null, user hasn't selected a mode yet)
        try {
            org.example.team6wbs.questionnaire.entity.Session questionnaireSession = questionnaireService.getSession(sessionId);
            String previousUrl = questionnaireSession.getCurrentProgressUrl();
            log.debug("Previous progress URL: {}", previousUrl);

            // Only set options URL if no more specific URL is already set (e.g., don't overwrite categories/scenarios/quiz URLs)
            if (previousUrl == null || (!previousUrl.contains("/categories") && !previousUrl.contains("/scenarios") && !previousUrl.contains("/quiz"))) {
                String progressUrl = "/questionnaire/education/options?sessionId=" + sessionId;
                questionnaireSession.setCurrentProgressUrl(progressUrl);
                questionnaireService.updateSession(questionnaireSession);
                log.info("Saved options progress URL for session {}: {} (overwrote: {})", sessionId, progressUrl, previousUrl);
            } else {
                log.debug("Skipping options URL update - more specific URL already exists: {}", previousUrl);
            }
        } catch (Exception e) {
            log.error("Error saving options progress URL for sessionId: {}", sessionId, e);
        }

        log.debug("=== End Options Endpoint ===");

        model.addAttribute("sessionId", sessionId);
        return "questionnaire/education/options";
    }

    @GetMapping("/categories")
    public String educationCategories(HttpSession session, @RequestParam("sessionId") Long sessionId,
                                      @RequestParam(value = "mode", required = false) String mode,
                                      Model model) {
        // Require login to access questionnaire
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        log.debug("=== Categories Endpoint ===");
        log.debug("SessionId: {}, Mode: {}", sessionId, mode);

        // Store the education mode in the session entity
        if (mode != null && (mode.equals("generate") || mode.equals("quiz") || mode.equals("test"))) {
            org.example.team6wbs.questionnaire.entity.Session questionnaireSession = questionnaireService.getSession(sessionId);
            questionnaireSession.setEducationMode(mode);

            // Store the current progress URL for resuming (for quiz mode)
            // Only update if no more specific URL is already set (e.g., don't overwrite scenarios/quiz URLs)
            if (mode.equals("quiz")) {
                String currentUrl = questionnaireSession.getCurrentProgressUrl();
                log.debug("Current progress URL before update: {}", currentUrl);

                // Only set categories URL if we don't already have a scenarios or quiz URL
                if (currentUrl == null || (!currentUrl.contains("/scenarios") && !currentUrl.contains("/quiz"))) {
                    String progressUrl = "/questionnaire/education/categories?sessionId=" + sessionId + "&mode=" + mode;
                    questionnaireSession.setCurrentProgressUrl(progressUrl);
                    log.info("Saved categories progress URL for session {}: {}", sessionId, progressUrl);
                } else {
                    log.debug("Skipping categories URL update - more specific URL already exists: {}", currentUrl);
                }
            }

            questionnaireService.updateSession(questionnaireSession);
            log.debug("Session updated. Final progress URL: {}", questionnaireSession.getCurrentProgressUrl());
        }

        log.debug("=== End Categories Endpoint ===");

        model.addAttribute("sessionId", sessionId);
        model.addAttribute("categories", QuestionCategory.values());
        model.addAttribute("mode", mode != null ? mode : "generate");
        return "questionnaire/education/categories";
    }

    @GetMapping("/scenarios")
    public String selectScenario(HttpSession session, @RequestParam("sessionId") Long sessionId,
                                 @RequestParam("category") String category,
                                 @RequestParam(value = "mode", required = false, defaultValue = "generate") String mode,
                                 Model model) {
        // Require login to access questionnaire
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        log.debug("=== Scenarios Endpoint ===");
        log.debug("SessionId: {}, Category: {}, Mode: {}", sessionId, category, mode);

        try {
            // Store category and current progress URL for resuming (for quiz mode)
            // ALWAYS save the scenarios URL when mode is quiz (overwrite any previous URL)
            String modeTrimmed = mode != null ? mode.trim() : null;
            boolean isQuizMode = "quiz".equals(modeTrimmed);

            log.debug("Mode check - Original: '{}', Trimmed: '{}', IsQuizMode: {}", mode, modeTrimmed, isQuizMode);

            if (isQuizMode) {
                org.example.team6wbs.questionnaire.entity.Session questionnaireSession = questionnaireService.getSession(sessionId);
                String previousUrl = questionnaireSession.getCurrentProgressUrl();
                log.debug("Previous progress URL: {}", previousUrl);

                questionnaireSession.setEducationCategory(category);
                String progressUrl = "/questionnaire/education/scenarios?sessionId=" + sessionId + "&category=" + category + "&mode=" + modeTrimmed;
                questionnaireSession.setCurrentProgressUrl(progressUrl);

                // Force update - make sure it's persisted
                questionnaireService.updateSession(questionnaireSession);

                // Verify it was saved
                org.example.team6wbs.questionnaire.entity.Session verifySession = questionnaireService.getSession(sessionId);
                String savedUrl = verifySession.getCurrentProgressUrl();

                log.info("Saved scenarios progress URL for session {}: {} (overwrote: {})", sessionId, progressUrl, previousUrl);
                log.info("Verification - Saved URL in DB: {}", savedUrl);

                if (!progressUrl.equals(savedUrl)) {
                    log.error("ERROR: URL was not saved correctly! Expected: {}, Got: {}", progressUrl, savedUrl);
                }
            } else {
                log.debug("Mode is not 'quiz' (mode: '{}'), skipping progress URL update", modeTrimmed);
            }

            List<ScenarioDto> scenarios = scenarioAdminService.getPublishedScenariosByCategory(category);
            model.addAttribute("sessionId", sessionId);
            model.addAttribute("category", category);
            model.addAttribute("mode", mode);
            model.addAttribute("scenarios", scenarios);

            log.debug("=== End Scenarios Endpoint ===");
            return "questionnaire/education/scenarios";
        } catch (Exception e) {
            log.error("Error in scenarios endpoint for sessionId: {}, category: {}, mode: {}", sessionId, category, mode, e);
            model.addAttribute("error", "Error loading scenarios: " + e.getMessage());
            model.addAttribute("sessionId", sessionId);
            return "questionnaire/education/categories";
        }
    }

    @GetMapping("/generate")
    public String educationGenerate(HttpSession session, @RequestParam("sessionId") Long sessionId,
                                    @RequestParam("category") String category,
                                    @RequestParam(value = "scenarioId", required = false) Long scenarioId,
                                    Model model) {
        // Require login to access questionnaire
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        try {
            // Store category and scenarioId in the session entity
            org.example.team6wbs.questionnaire.entity.Session questionnaireSession = questionnaireService.getSession(sessionId);
            questionnaireSession.setEducationCategory(category);
            if (scenarioId != null) {
                questionnaireSession.setEducationScenarioId(scenarioId);
            }
            questionnaireService.updateSession(questionnaireSession);

            model.addAttribute("sessionId", sessionId);
            model.addAttribute("category", category);

            String scenario = null;
            String complexityResult = null;
            String explanation = null;
            Map<Long, Long> selectedAnswers = new HashMap<>();
            boolean isAdminScenario = false;
            List<QuestionDto> questionsToDisplay = new ArrayList<>();

            // Check if admin scenario is selected
            if (scenarioId != null) {
                ScenarioDto adminScenario = scenarioAdminService.getScenarioById(scenarioId);
                if (adminScenario != null && adminScenario.getIsPublished()) {
                    scenario = adminScenario.getScenarioText();
                    complexityResult = adminScenario.getComplexityResult();
                    explanation = adminScenario.getOverallFeedback();
                    isAdminScenario = true;

                    // Get questions from the scenario (only scenario's questions should be displayed)
                    if (adminScenario.getQuestions() != null && !adminScenario.getQuestions().isEmpty()) {
                        // Sort by order index and extract QuestionDto objects
                        questionsToDisplay = adminScenario.getQuestions().stream()
                                .sorted((sq1, sq2) -> Integer.compare(
                                        sq1.getOrderIndex() != null ? sq1.getOrderIndex() : 0,
                                        sq2.getOrderIndex() != null ? sq2.getOrderIndex() : 0))
                                .filter(sq -> sq.getQuestion() != null)
                                .map(org.example.team6wbs.questionnaire.dto.ScenarioQuestionDto::getQuestion)
                                .collect(Collectors.toList());
                    }

                    // Get selected answers from scenario
                    if (adminScenario.getAnswers() != null) {
                        for (org.example.team6wbs.questionnaire.dto.ScenarioAnswerDto sa : adminScenario.getAnswers()) {
                            selectedAnswers.put(sa.getQuestionId(), sa.getAnswerId());
                        }
                    }
                } else {
                    // Invalid scenario ID, fall back to AI
                    scenarioId = null;
                }
            }

            // If no admin scenario, get all questions for the category
            if (!isAdminScenario) {
                QuestionCategory questionCategory = QuestionCategory.fromString(category);
                questionsToDisplay = questionAdminService.getQuestionsByCategory(questionCategory);
            }

            // Check if no questions are available
            if (questionsToDisplay == null || questionsToDisplay.isEmpty()) {
                model.addAttribute("noQuestions", true);
                if (isAdminScenario) {
                    model.addAttribute("message", "This scenario has no questions assigned. Please contact an administrator.");
                } else {
                    model.addAttribute("message", "No questions are available for the selected category. Please contact an administrator to add questions for this category.");
                }
                return "questionnaire/education/generate";
            }

            // If no admin scenario, use AI
            if (scenarioId == null || scenario == null) {
                // Get statement for the category
                String statement = getStatementForCategory(category);

                // Extract question texts
                List<String> questionTexts = questionsToDisplay.stream()
                        .map(QuestionDto::getText)
                        .collect(Collectors.toList());

                // Generate scenario using Gemini AI
                scenario = aiService.generateScenario(category, statement, questionTexts);
            }

            model.addAttribute("scenario", scenario);
            model.addAttribute("isAdminScenario", isAdminScenario);

            // If not admin scenario, randomly select answers
            if (!isAdminScenario) {
                java.util.Random random = new java.util.Random();
                for (QuestionDto question : questionsToDisplay) {
                    if (question.getAnswers() != null && !question.getAnswers().isEmpty()) {
                        // Randomly select an answer for each question
                        int randomIndex = random.nextInt(question.getAnswers().size());
                        selectedAnswers.put(question.getId(), question.getAnswers().get(randomIndex).getId());
                    }
                }
            }

            // Calculate result
            ReferralDecisionResult result = severityScoringService.evaluate(selectedAnswers);

            // Determine if COMPLEX or NON-COMPLEX (use admin's if available, otherwise calculate)
            if (complexityResult == null) {
                complexityResult = (result.referralLevel().toString().equals("MONITOR"))
                        ? "NON-COMPLEX"
                        : "COMPLEX";
            }

            // Generate explanation using AI if not admin scenario
            if (explanation == null) {
                // Build question-answer pairs for explanation
                List<String> questionAnswerPairs = new java.util.ArrayList<>();
                for (QuestionDto question : questionsToDisplay) {
                    Long selectedAnswerId = selectedAnswers.get(question.getId());
                    if (selectedAnswerId != null) {
                        String answerText = question.getAnswers().stream()
                                .filter(a -> a.getId().equals(selectedAnswerId))
                                .findFirst()
                                .map(a -> a.getText())
                                .orElse("Not selected");
                        questionAnswerPairs.add(String.format("Q: %s\nA: %s", question.getText(), answerText));
                    }
                }

                // Generate explanation using AI
                explanation = aiService.generateExplanation(
                        category, scenario, complexityResult,
                        result.totalWeight(), result.referralLevel().toString(),
                        result.guidance(), questionAnswerPairs
                );
            }

            // Build a map of questionId -> selected answer text for easier template access
            Map<Long, String> selectedAnswerTexts = new HashMap<>();
            for (QuestionDto question : questionsToDisplay) {
                Long selectedAnswerId = selectedAnswers.get(question.getId());
                if (selectedAnswerId != null && question.getAnswers() != null) {
                    String answerText = question.getAnswers().stream()
                            .filter(a -> a.getId().equals(selectedAnswerId))
                            .findFirst()
                            .map(AnswerDto::getText)
                            .orElse("Not selected");
                    selectedAnswerTexts.put(question.getId(), answerText);
                }
            }

            model.addAttribute("questions", questionsToDisplay);
            model.addAttribute("selectedAnswers", selectedAnswers);
            model.addAttribute("selectedAnswerTexts", selectedAnswerTexts);
            model.addAttribute("result", result);
            model.addAttribute("complexityResult", complexityResult);
            model.addAttribute("explanation", explanation);
            model.addAttribute("isAdminScenario", isAdminScenario);

            // If admin scenario, also pass feedback data
            if (isAdminScenario && scenarioId != null) {
                ScenarioDto adminScenario = scenarioAdminService.getScenarioById(scenarioId);
                model.addAttribute("scenarioFeedbacks", adminScenario.getFeedbacks());
            }

            return "questionnaire/education/generate";
        } catch (Exception e) {
            model.addAttribute("error", "Error generating scenario: " + e.getMessage());
            model.addAttribute("sessionId", sessionId);
            return "questionnaire/education/categories";
        }
    }

    @GetMapping("/quiz")
    public String educationQuiz(HttpSession session, @RequestParam("sessionId") Long sessionId,
                                @RequestParam("category") String category,
                                @RequestParam(value = "scenarioId", required = false) Long scenarioId,
                                Model model) {
        // Require login to access questionnaire
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        try {
            log.debug("=== Quiz Endpoint ===");
            log.debug("SessionId: {}, Category: {}, ScenarioId: {}", sessionId, category, scenarioId);

            // Store category and scenarioId in the session entity
            org.example.team6wbs.questionnaire.entity.Session questionnaireSession = questionnaireService.getSession(sessionId);
            String previousUrl = questionnaireSession.getCurrentProgressUrl();
            log.debug("Previous progress URL: {}", previousUrl);

            questionnaireSession.setEducationCategory(category);
            if (scenarioId != null) {
                questionnaireSession.setEducationScenarioId(scenarioId);
            }

            // Store the current progress URL for resuming the quiz
            // ALWAYS save the quiz URL (overwrite any previous URL)
            String progressUrl = "/questionnaire/education/quiz?sessionId=" + sessionId + "&category=" + category;
            if (scenarioId != null) {
                progressUrl += "&scenarioId=" + scenarioId;
            }
            questionnaireSession.setCurrentProgressUrl(progressUrl);
            questionnaireService.updateSession(questionnaireSession);

            log.info("Saved quiz progress URL for session {}: {} (overwrote: {})", sessionId, progressUrl, previousUrl);
            log.debug("Session updated. Final progress URL: {}", questionnaireSession.getCurrentProgressUrl());

            model.addAttribute("sessionId", sessionId);
            model.addAttribute("category", category);

            String scenario = null;
            String correctResult = null;
            Map<Long, Long> selectedAnswers = new HashMap<>();
            boolean isAdminScenario = false;
            List<QuestionDto> questionsToDisplay = new ArrayList<>();

            // Check if admin scenario is selected
            if (scenarioId != null) {
                ScenarioDto adminScenario = scenarioAdminService.getScenarioById(scenarioId);
                if (adminScenario != null && adminScenario.getIsPublished()) {
                    scenario = adminScenario.getScenarioText();
                    correctResult = adminScenario.getComplexityResult();
                    isAdminScenario = true;

                    // Get questions from the scenario (only scenario's questions should be displayed)
                    if (adminScenario.getQuestions() != null && !adminScenario.getQuestions().isEmpty()) {
                        // Sort by order index and extract QuestionDto objects
                        questionsToDisplay = adminScenario.getQuestions().stream()
                                .sorted((sq1, sq2) -> Integer.compare(
                                        sq1.getOrderIndex() != null ? sq1.getOrderIndex() : 0,
                                        sq2.getOrderIndex() != null ? sq2.getOrderIndex() : 0))
                                .filter(sq -> sq.getQuestion() != null)
                                .map(org.example.team6wbs.questionnaire.dto.ScenarioQuestionDto::getQuestion)
                                .collect(Collectors.toList());
                    }

                    // Get selected answers from scenario
                    if (adminScenario.getAnswers() != null) {
                        for (org.example.team6wbs.questionnaire.dto.ScenarioAnswerDto sa : adminScenario.getAnswers()) {
                            selectedAnswers.put(sa.getQuestionId(), sa.getAnswerId());
                        }
                    }
                } else {
                    // Invalid scenario ID, fall back to AI
                    scenarioId = null;
                }
            }

            // If no admin scenario, get all questions for the category
            if (!isAdminScenario) {
                QuestionCategory questionCategory = QuestionCategory.fromString(category);
                questionsToDisplay = questionAdminService.getQuestionsByCategory(questionCategory);
            }

            // Check if no questions are available
            if (questionsToDisplay == null || questionsToDisplay.isEmpty()) {
                model.addAttribute("noQuestions", true);
                if (isAdminScenario) {
                    model.addAttribute("message", "This scenario has no questions assigned. Please contact an administrator.");
                } else {
                    model.addAttribute("message", "No questions are available for the selected category. Please contact an administrator to add questions for this category.");
                }
                return "questionnaire/education/quiz";
            }

            // If no admin scenario, use AI
            if (scenarioId == null || scenario == null) {
                // Get statement for the category
                String statement = getStatementForCategory(category);

                // Extract question texts
                List<String> questionTexts = questionsToDisplay.stream()
                        .map(QuestionDto::getText)
                        .collect(Collectors.toList());

                // Generate scenario using Gemini AI
                scenario = aiService.generateScenario(category, statement, questionTexts);

                // Randomly select answers by default (user can change them)
                java.util.Random random = new java.util.Random();
                for (QuestionDto question : questionsToDisplay) {
                    if (question.getAnswers() != null && !question.getAnswers().isEmpty()) {
                        int randomIndex = random.nextInt(question.getAnswers().size());
                        selectedAnswers.put(question.getId(), question.getAnswers().get(randomIndex).getId());
                    }
                }

                // Calculate correct result
                ReferralDecisionResult result = severityScoringService.evaluate(selectedAnswers);
                correctResult = (result.referralLevel().toString().equals("MONITOR"))
                        ? "NON-COMPLEX"
                        : "COMPLEX";
            }

            model.addAttribute("scenario", scenario);
            model.addAttribute("isAdminScenario", isAdminScenario);
            model.addAttribute("questions", questionsToDisplay);
            model.addAttribute("selectedAnswers", selectedAnswers);
            model.addAttribute("correctResult", correctResult);
            model.addAttribute("scenarioId", scenarioId); // Pass scenarioId to the view

            // If admin scenario, also pass feedback data
            if (isAdminScenario && scenarioId != null) {
                ScenarioDto adminScenario = scenarioAdminService.getScenarioById(scenarioId);
                model.addAttribute("scenarioFeedbacks", adminScenario.getFeedbacks());
                model.addAttribute("scenarioOverallFeedback", adminScenario.getOverallFeedback());
            }

            // Check if quiz result already exists for this session
            java.util.Optional<QuizResult> existingQuizResult = quizResultRepository.findBySessionId(sessionId);
            if (existingQuizResult.isPresent()) {
                QuizResult quizResult = existingQuizResult.get();
                model.addAttribute("hasQuizResult", true);
                model.addAttribute("savedUserResult", quizResult.getUserResult());
                model.addAttribute("savedUserExplanation", quizResult.getUserExplanation());
                model.addAttribute("savedCorrectResult", quizResult.getCorrectResult());
                model.addAttribute("savedFeedback", quizResult.getFeedback());
                model.addAttribute("savedIsCorrect", quizResult.getIsCorrect());
            } else {
                model.addAttribute("hasQuizResult", false);
            }

            log.debug("=== End Quiz Endpoint ===");
            return "questionnaire/education/quiz";
        } catch (Exception e) {
            log.error("Error in quiz endpoint for sessionId: {}, category: {}, scenarioId: {}", sessionId, category, scenarioId, e);
            model.addAttribute("error", "Error generating quiz: " + e.getMessage());
            model.addAttribute("sessionId", sessionId);
            return "questionnaire/education/categories";
        }
    }

    @PostMapping("/quiz/feedback")
    @ResponseBody
    public Map<String, Object> quizFeedback(HttpSession session, @RequestBody QuizFeedbackRequest request) {
        // Require login to access questionnaire
        if (session.getAttribute("loggedInUser") == null) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Authentication required");
            return errorResponse;
        }

        Map<String, Object> response = new HashMap<>();
        try {
            // Extract data from request
            String category = request.getCategory();
            String scenario = request.getScenario();
            Long scenarioId = request.getScenarioId();
            String userResult = request.getUserResult();
            String userExplanation = request.getUserExplanation();
            List<QuizFeedbackRequest.QuestionAnswerData> questionsData = request.getQuestions();

            String correctResult = null;
            String explanation = null;
            boolean isCorrect = false;
            boolean isAdminScenario = false;

            // Check if admin scenario - if yes, use admin's data directly without AI
            System.out.println("=== Quiz Feedback Debug ===");
            System.out.println("Received scenarioId: " + scenarioId);

            if (scenarioId != null) {
                try {
                    ScenarioDto adminScenario = scenarioAdminService.getScenarioById(scenarioId);
                    System.out.println("Admin scenario loaded: " + (adminScenario != null));
                    if (adminScenario != null) {
                        System.out.println("Is published: " + adminScenario.getIsPublished());
                        System.out.println("Complexity result: " + adminScenario.getComplexityResult());
                        System.out.println("Overall feedback: " + (adminScenario.getOverallFeedback() != null ? "exists" : "null"));
                    }

                    if (adminScenario != null && Boolean.TRUE.equals(adminScenario.getIsPublished())) {
                        isAdminScenario = true;
                        correctResult = adminScenario.getComplexityResult();
                        explanation = adminScenario.getOverallFeedback();

                        System.out.println("Using admin scenario - isAdminScenario: " + isAdminScenario);
                        System.out.println("Correct result: " + correctResult);
                        System.out.println("Explanation: " + (explanation != null ? explanation.substring(0, Math.min(50, explanation.length())) + "..." : "null"));

                        // Check if user result matches admin's result (case-insensitive)
                        if (correctResult != null && userResult != null) {
                            isCorrect = correctResult.equalsIgnoreCase(userResult.trim());
                            System.out.println("User result: " + userResult + ", Correct: " + correctResult + ", Match: " + isCorrect);
                        }
                    } else {
                        // Invalid scenario or not published, fall back to AI
                        System.out.println("Scenario not published or invalid, falling back to AI");
                        scenarioId = null;
                    }
                } catch (Exception e) {
                    // Error loading scenario, fall back to AI
                    System.out.println("Exception loading admin scenario: " + e.getMessage());
                    e.printStackTrace();
                    scenarioId = null;
                }
            } else {
                System.out.println("scenarioId is null, using AI");
            }

            System.out.println("Final isAdminScenario: " + isAdminScenario);
            System.out.println("===========================");

            // If not admin scenario, use AI for evaluation
            if (!isAdminScenario) {
                // Build answer map for scoring (only needed for AI scenarios)
                Map<Long, Long> selectedAnswers = new HashMap<>();
                for (QuizFeedbackRequest.QuestionAnswerData questionData : questionsData) {
                    if (questionData.getSelectedAnswerId() != null) {
                        selectedAnswers.put(questionData.getId(), questionData.getSelectedAnswerId());
                    }
                }

                // Calculate correct result based on selected answers
                ReferralDecisionResult result = severityScoringService.evaluate(selectedAnswers);
                correctResult = (result.referralLevel().toString().equals("MONITOR"))
                        ? "NON-COMPLEX"
                        : "COMPLEX";

                // Build question-answer pairs for AI evaluation
                List<String> questionAnswerPairs = new ArrayList<>();
                for (QuizFeedbackRequest.QuestionAnswerData questionData : questionsData) {
                    Long selectedAnswerId = questionData.getSelectedAnswerId();
                    if (selectedAnswerId != null) {
                        String answerText = questionData.getAnswers().stream()
                                .filter(a -> a.getId().equals(selectedAnswerId))
                                .findFirst()
                                .map(QuizFeedbackRequest.AnswerData::getText)
                                .orElse("Not selected");
                        questionAnswerPairs.add(String.format("Q: %s\nA: %s", questionData.getText(), answerText));
                    }
                }

                // Use AI to evaluate the answer (handles misspellings)
                ReferralDecisionResult scoringResult = severityScoringService.evaluate(selectedAnswers);
                Map<String, Object> aiEvaluation = aiService.evaluateQuizAnswer(
                        category, scenario, questionAnswerPairs,
                        userResult, userExplanation, correctResult,
                        scoringResult.totalWeight(), scoringResult.referralLevel().toString(), scoringResult.guidance()
                );

                isCorrect = (Boolean) aiEvaluation.get("isCorrect");
                explanation = (String) aiEvaluation.get("explanation");
            }

            // Save quiz result to database
            try {
                String questionAnswersJson = objectMapper.writeValueAsString(questionsData);

                // Get the session entity
                org.example.team6wbs.questionnaire.entity.Session questionnaireSession = questionnaireService.getSession(request.getSessionId());

                // Check if quiz result already exists for this session
                java.util.Optional<QuizResult> existingResult = quizResultRepository.findBySessionId(request.getSessionId());

                QuizResult quizResult;
                if (existingResult.isPresent()) {
                    // Update existing result
                    quizResult = existingResult.get();
                    quizResult.setUserResult(userResult);
                    quizResult.setUserExplanation(userExplanation);
                    quizResult.setCorrectResult(correctResult);
                    quizResult.setFeedback(explanation);
                    quizResult.setIsCorrect(isCorrect);
                    quizResult.setQuestionAnswersJson(questionAnswersJson);
                } else {
                    // Create new result
                    quizResult = new QuizResult(
                            questionnaireSession,
                            userResult,
                            userExplanation,
                            correctResult,
                            explanation,
                            isCorrect,
                            questionAnswersJson
                    );
                }
                quizResultRepository.save(quizResult);
            } catch (Exception e) {
                System.err.println("Error saving quiz result: " + e.getMessage());
                e.printStackTrace();
                // Continue even if saving fails - don't break the response
            }

            response.put("success", true);
            response.put("isCorrect", isCorrect);
            response.put("correctResult", correctResult);
            response.put("feedback", explanation);
            response.put("userResult", userResult);
            response.put("userExplanation", userExplanation);
            response.put("isAdminScenario", isAdminScenario);

            return response;
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Error processing feedback: " + e.getMessage());
            e.printStackTrace();
            return response;
        }
    }

    @GetMapping("/test")
    public String educationTest(HttpSession session, @RequestParam("sessionId") Long sessionId,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        // Require login to access questionnaire
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        //Test mode works exactly like patient case questionnaire but with different URLs
        redirectAttributes.addAttribute("sessionId", sessionId);
        return "redirect:/education-test/categories?sessionId=" + sessionId;
    }

    @GetMapping("/quiz/download-pdf")
    public ResponseEntity<byte[]> downloadQuizPdf(HttpSession session, @RequestParam("sessionId") Long sessionId) {
        // Require login to access questionnaire
        if (session.getAttribute("loggedInUser") == null) {
            return ResponseEntity.status(401).build();
        }

        try {
            // Get quiz result
            java.util.Optional<QuizResult> quizResultOpt = quizResultRepository.findBySessionId(sessionId);
            if (quizResultOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            QuizResult quizResult = quizResultOpt.get();
            org.example.team6wbs.questionnaire.entity.Session questionnaireSession = quizResult.getSession();

            // Ensure user is loaded (since it's lazy-loaded)
            if (questionnaireSession.getUser() != null && questionnaireSession.getUser().getId() != null) {
                org.example.team6wbs.login.entity.User user = loginRepository.findById(
                        questionnaireSession.getUser().getId()).orElse(null);
                if (user != null) {
                    questionnaireSession.setUser(user);
                }
            }

            // Generate PDF
            byte[] pdfBytes = quizPdfService.generateQuizResultPdf(quizResult, questionnaireSession);

            // Set response headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "quiz-result-" + sessionId + ".pdf");
            headers.setContentLength(pdfBytes.length);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
        } catch (Exception e) {
            log.error("Error generating PDF for sessionId: {}", sessionId, e);
            return ResponseEntity.status(500).build();
        }
    }

    private String getStatementForCategory(String category) {
        return "Review the patients record for the following:\n" +
                "- Transfusion history\n" +
                "- BMT history\n" +
                "- Monoclonal Antibody therapies\n" +
                "- Pregnancies";
    }
}


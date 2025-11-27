package org.example.team6wbs.questionnaire.controller;

import org.example.team6wbs.complexity.record.ReferralDecisionResult;
import org.example.team6wbs.complexity.service.SeverityScoringService;
import org.example.team6wbs.questionnaire.dto.QuestionDto;
import org.example.team6wbs.questionnaire.entity.QuestionCategory;
import org.example.team6wbs.questionnaire.service.AiService;
import org.example.team6wbs.questionnaire.service.QuestionAdminService;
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

@Controller
@RequestMapping("/questionnaire/education")
public class EducationController {

    private final QuestionAdminService questionAdminService;
    private final AiService aiService;
    private final SeverityScoringService severityScoringService;

    public EducationController(QuestionAdminService questionAdminService,
                               AiService aiService,
                               SeverityScoringService severityScoringService) {
        this.questionAdminService = questionAdminService;
        this.aiService = aiService;
        this.severityScoringService = severityScoringService;
    }

    @GetMapping("/options")
    public String educationOptions(@RequestParam("sessionId") Long sessionId, Model model) {
        model.addAttribute("sessionId", sessionId);
        return "questionnaire/education/options";
    }

    @GetMapping("/categories")
    public String educationCategories(@RequestParam("sessionId") Long sessionId,
                                      @RequestParam(value = "mode", required = false) String mode,
                                      Model model) {
        model.addAttribute("sessionId", sessionId);
        model.addAttribute("categories", QuestionCategory.values());
        model.addAttribute("mode", mode != null ? mode : "generate");
        return "questionnaire/education/categories";
    }

    @GetMapping("/generate")
    public String educationGenerate(@RequestParam("sessionId") Long sessionId,
                                    @RequestParam("category") String category,
                                    Model model) {
        try {
            model.addAttribute("sessionId", sessionId);
            model.addAttribute("category", category);

            // Get questions for this category
            QuestionCategory questionCategory = QuestionCategory.fromString(category);
            List<QuestionDto> categoryQuestions = questionAdminService.getQuestionsByCategory(questionCategory);

            // Check if no questions are available
            if (categoryQuestions == null || categoryQuestions.isEmpty()) {
                model.addAttribute("noQuestions", true);
                model.addAttribute("message", "No questions are available for the selected category. Please contact an administrator to add questions for this category.");
                return "questionnaire/education/generate";
            }

            // Get statement for the category
            String statement = getStatementForCategory(category);

            // Extract question texts
            List<String> questionTexts = categoryQuestions.stream()
                    .map(QuestionDto::getText)
                    .collect(Collectors.toList());

            // Generate scenario using Gemini AI
            String scenario = aiService.generateScenario(category, statement, questionTexts);
            model.addAttribute("scenario", scenario);

            // Automatically select answers randomly (for learning)
            Map<Long, Long> selectedAnswers = new HashMap<>();
            java.util.Random random = new java.util.Random();
            for (QuestionDto question : categoryQuestions) {
                if (question.getAnswers() != null && !question.getAnswers().isEmpty()) {
                    // Randomly select an answer for each question
                    int randomIndex = random.nextInt(question.getAnswers().size());
                    selectedAnswers.put(question.getId(), question.getAnswers().get(randomIndex).getId());
                }
            }

            // Calculate result
            ReferralDecisionResult result = severityScoringService.evaluate(selectedAnswers);

            // Determine if COMPLEX or NON-COMPLEX
            String complexityResult = (result.referralLevel().toString().equals("MONITOR"))
                    ? "NON-COMPLEX"
                    : "COMPLEX";

            // Build question-answer pairs for explanation
            List<String> questionAnswerPairs = new java.util.ArrayList<>();
            for (QuestionDto question : categoryQuestions) {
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
            String explanation = aiService.generateExplanation(
                    category, scenario, complexityResult,
                    result.totalWeight(), result.referralLevel().toString(),
                    result.guidance(), questionAnswerPairs
            );

            // Build a map of questionId -> selected answer text for easier template access
            Map<Long, String> selectedAnswerTexts = new HashMap<>();
            for (QuestionDto question : categoryQuestions) {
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

            model.addAttribute("questions", categoryQuestions);
            model.addAttribute("selectedAnswers", selectedAnswers);
            model.addAttribute("selectedAnswerTexts", selectedAnswerTexts);
            model.addAttribute("result", result);
            model.addAttribute("complexityResult", complexityResult);
            model.addAttribute("explanation", explanation);

            return "questionnaire/education/generate";
        } catch (Exception e) {
            model.addAttribute("error", "Error generating scenario: " + e.getMessage());
            model.addAttribute("sessionId", sessionId);
            return "questionnaire/education/categories";
        }
    }

    @GetMapping("/quiz")
    public String educationQuiz(@RequestParam("sessionId") Long sessionId,
                                @RequestParam("category") String category,
                                Model model) {
        try {
            model.addAttribute("sessionId", sessionId);
            model.addAttribute("category", category);

            // Get questions for this category
            QuestionCategory questionCategory = QuestionCategory.fromString(category);
            List<QuestionDto> categoryQuestions = questionAdminService.getQuestionsByCategory(questionCategory);

            // Check if no questions are available
            if (categoryQuestions == null || categoryQuestions.isEmpty()) {
                model.addAttribute("noQuestions", true);
                model.addAttribute("message", "No questions are available for the selected category. Please contact an administrator to add questions for this category.");
                return "questionnaire/education/quiz";
            }

            // Get statement for the category
            String statement = getStatementForCategory(category);

            // Extract question texts
            List<String> questionTexts = categoryQuestions.stream()
                    .map(QuestionDto::getText)
                    .collect(Collectors.toList());

            // Generate scenario using Gemini AI
            String scenario = aiService.generateScenario(category, statement, questionTexts);
            model.addAttribute("scenario", scenario);

            // Randomly select answers by default (user can change them)
            Map<Long, Long> selectedAnswers = new HashMap<>();
            java.util.Random random = new java.util.Random();
            for (QuestionDto question : categoryQuestions) {
                if (question.getAnswers() != null && !question.getAnswers().isEmpty()) {
                    int randomIndex = random.nextInt(question.getAnswers().size());
                    selectedAnswers.put(question.getId(), question.getAnswers().get(randomIndex).getId());
                }
            }

            // Calculate correct result
            ReferralDecisionResult result = severityScoringService.evaluate(selectedAnswers);
            String correctResult = (result.referralLevel().toString().equals("MONITOR"))
                    ? "NON-COMPLEX"
                    : "COMPLEX";

            model.addAttribute("questions", categoryQuestions);
            model.addAttribute("selectedAnswers", selectedAnswers);
            model.addAttribute("correctResult", correctResult);
            model.addAttribute("result", result);

            return "questionnaire/education/quiz";
        } catch (Exception e) {
            model.addAttribute("error", "Error generating quiz: " + e.getMessage());
            model.addAttribute("sessionId", sessionId);
            return "questionnaire/education/categories";
        }
    }

    @PostMapping("/quiz/feedback")
    @ResponseBody
    public Map<String, Object> quizFeedback(@RequestBody QuizFeedbackRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Extract data from request
            String category = request.getCategory();
            String scenario = request.getScenario();
            String userResult = request.getUserResult();
            String userExplanation = request.getUserExplanation();
            List<QuizFeedbackRequest.QuestionAnswerData> questionsData = request.getQuestions();

            // Build answer map for scoring
            Map<Long, Long> selectedAnswers = new HashMap<>();
            for (QuizFeedbackRequest.QuestionAnswerData questionData : questionsData) {
                if (questionData.getSelectedAnswerId() != null) {
                    selectedAnswers.put(questionData.getId(), questionData.getSelectedAnswerId());
                }
            }

            // Calculate correct result based on selected answers
            ReferralDecisionResult result = severityScoringService.evaluate(selectedAnswers);
            String correctResult = (result.referralLevel().toString().equals("MONITOR"))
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
            Map<String, Object> aiEvaluation = aiService.evaluateQuizAnswer(
                    category, scenario, questionAnswerPairs,
                    userResult, userExplanation, correctResult,
                    result.totalWeight(), result.referralLevel().toString(), result.guidance()
            );

            boolean isCorrect = (Boolean) aiEvaluation.get("isCorrect");
            String explanation = (String) aiEvaluation.get("explanation");

            response.put("success", true);
            response.put("isCorrect", isCorrect);
            response.put("correctResult", correctResult);
            response.put("feedback", explanation);
            response.put("userResult", userResult);
            response.put("userExplanation", userExplanation);

            return response;
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Error processing feedback: " + e.getMessage());
            e.printStackTrace();
            return response;
        }
    }

    @GetMapping("/test")
    public String educationTest(@RequestParam("sessionId") Long sessionId,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        //Test mode works exactly like patient case questionnaire but with different URLs
        redirectAttributes.addAttribute("sessionId", sessionId);
        return "redirect:/education-test/categories?sessionId=" + sessionId;
    }

    private String getStatementForCategory(String category) {
        return "Review the patients record for the following:\n" +
                "- Transfusion history\n" +
                "- BMT history\n" +
                "- Monoclonal Antibody therapies\n" +
                "- Pregnancies";
    }
}


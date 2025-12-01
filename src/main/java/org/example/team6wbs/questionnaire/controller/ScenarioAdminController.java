package org.example.team6wbs.questionnaire.controller;

import org.example.team6wbs.questionnaire.dto.*;
import org.example.team6wbs.questionnaire.entity.QuestionCategory;
import org.example.team6wbs.questionnaire.service.QuestionAdminService;
import org.example.team6wbs.questionnaire.service.ScenarioAdminService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Controller
@RequestMapping("/admin/scenarios")
public class ScenarioAdminController {

    private final ScenarioAdminService scenarioAdminService;
    private final QuestionAdminService questionAdminService;

    public ScenarioAdminController(ScenarioAdminService scenarioAdminService,
                                   QuestionAdminService questionAdminService) {
        this.scenarioAdminService = scenarioAdminService;
        this.questionAdminService = questionAdminService;
    }

    @GetMapping
    public String listScenarios(@RequestParam(value = "category", required = false) String categoryFilter,
                                Model model) {
        List<ScenarioDto> scenarios;
        if (categoryFilter != null && !categoryFilter.isEmpty()) {
            scenarios = scenarioAdminService.getScenariosByCategory(categoryFilter);
        } else {
            scenarios = scenarioAdminService.getAllScenarios();
        }

        model.addAttribute("scenarios", scenarios);
        model.addAttribute("categories", QuestionCategory.values());
        model.addAttribute("selectedCategory", categoryFilter);
        return "admin/scenarios/list";
    }

    @GetMapping("/create")
    public String showCreateScenarioForm(Model model) {
        ScenarioDto scenario = new ScenarioDto();
        model.addAttribute("scenario", scenario);
        model.addAttribute("categories", QuestionCategory.values());
        model.addAttribute("allQuestions", questionAdminService.getAllQuestions());
        return "admin/scenarios/create";
    }

    @PostMapping("/create")
    public String createScenario(@ModelAttribute ScenarioDto scenarioDto,
                                 @RequestParam(value = "questionIds", required = false) List<Long> questionIds,
                                 @RequestParam Map<String, String> requestParams,
                                 RedirectAttributes redirectAttributes) {
        try {
            // Extract answerIds[...] params manually because Spring won't bind them directly to a Map
            Map<String, String> answerIds = extractAnswerIds(requestParams);

            // Build scenario questions (remove duplicates while preserving order)
            if (questionIds != null && !questionIds.isEmpty()) {
                // Remove duplicates while preserving order
                Set<Long> seen = new LinkedHashSet<>();
                List<Long> uniqueQuestionIds = new ArrayList<>();
                for (Long questionId : questionIds) {
                    if (questionId != null && seen.add(questionId)) {
                        uniqueQuestionIds.add(questionId);
                    }
                }

                List<ScenarioQuestionDto> questions = new ArrayList<>();
                for (int i = 0; i < uniqueQuestionIds.size(); i++) {
                    ScenarioQuestionDto sq = new ScenarioQuestionDto();
                    sq.setQuestionId(uniqueQuestionIds.get(i));
                    sq.setOrderIndex(i + 1);
                    questions.add(sq);
                }
                scenarioDto.setQuestions(questions);
            }

            // Build scenario answers
            if (answerIds != null && !answerIds.isEmpty()) {
                List<ScenarioAnswerDto> answers = new ArrayList<>();
                for (Map.Entry<String, String> entry : answerIds.entrySet()) {
                    ScenarioAnswerDto sa = new ScenarioAnswerDto();
                    sa.setQuestionId(Long.valueOf(entry.getKey()));
                    sa.setAnswerId(Long.valueOf(entry.getValue()));
                    answers.add(sa);
                }
                scenarioDto.setAnswers(answers);
            }

            ScenarioDto createdScenario = scenarioAdminService.createScenario(scenarioDto);
            redirectAttributes.addFlashAttribute("success", "Scenario created successfully!");
            return "redirect:/admin/scenarios/" + createdScenario.getId() + "/edit";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error creating scenario: " + e.getMessage());
            return "redirect:/admin/scenarios/create";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditScenarioForm(@PathVariable Long id, Model model) {
        ScenarioDto scenario = scenarioAdminService.getScenarioById(id);
        model.addAttribute("scenario", scenario);
        model.addAttribute("categories", QuestionCategory.values());
        model.addAttribute("allQuestions", questionAdminService.getAllQuestions());
        return "admin/scenarios/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateScenario(@PathVariable Long id,
                                 @ModelAttribute ScenarioDto scenarioDto,
                                 @RequestParam(value = "questionIds", required = false) List<Long> questionIds,
                                 @RequestParam Map<String, String> requestParams,
                                 RedirectAttributes redirectAttributes) {
        try {
            scenarioDto.setId(id);

            // Extract answerIds[...] params manually because Spring won't bind them directly to a Map
            Map<String, String> answerIds = extractAnswerIds(requestParams);

            // Build scenario questions (remove duplicates while preserving order)
            if (questionIds != null && !questionIds.isEmpty()) {
                // Remove duplicates while preserving order
                Set<Long> seen = new LinkedHashSet<>();
                List<Long> uniqueQuestionIds = new ArrayList<>();
                for (Long questionId : questionIds) {
                    if (questionId != null && seen.add(questionId)) {
                        uniqueQuestionIds.add(questionId);
                    }
                }

                List<ScenarioQuestionDto> questions = new ArrayList<>();
                for (int i = 0; i < uniqueQuestionIds.size(); i++) {
                    ScenarioQuestionDto sq = new ScenarioQuestionDto();
                    sq.setQuestionId(uniqueQuestionIds.get(i));
                    sq.setOrderIndex(i + 1);
                    questions.add(sq);
                }
                scenarioDto.setQuestions(questions);
            }

            // Build scenario answers
            if (answerIds != null && !answerIds.isEmpty()) {
                List<ScenarioAnswerDto> answers = new ArrayList<>();
                for (Map.Entry<String, String> entry : answerIds.entrySet()) {
                    ScenarioAnswerDto sa = new ScenarioAnswerDto();
                    sa.setQuestionId(Long.valueOf(entry.getKey()));
                    sa.setAnswerId(Long.valueOf(entry.getValue()));
                    answers.add(sa);
                }
                scenarioDto.setAnswers(answers);
            }

            System.out.println("\n\nquestion : " + questionIds);
            System.out.println("\n\nanswer (raw map): " + answerIds);

            scenarioAdminService.updateScenario(id, scenarioDto);
            redirectAttributes.addFlashAttribute("success", "Scenario updated successfully!");
            return "redirect:/admin/scenarios";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating scenario: " + e.getMessage());
            return "redirect:/admin/scenarios/" + id + "/edit";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteScenario(@PathVariable Long id,
                                 RedirectAttributes redirectAttributes) {
        try {
            scenarioAdminService.deleteScenario(id);
            redirectAttributes.addFlashAttribute("success", "Scenario deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting scenario: " + e.getMessage());
        }
        return "redirect:/admin/scenarios";
    }

    @GetMapping("/{id}/preview")
    public String previewScenario(@PathVariable Long id, Model model) {
        ScenarioDto scenario = scenarioAdminService.getScenarioById(id);
        model.addAttribute("scenario", scenario);
        return "admin/scenarios/preview";
    }

    @PostMapping("/{id}/publish")
    public String publishScenario(@PathVariable Long id,
                                  @RequestParam(value = "publish", defaultValue = "false") boolean publish,
                                  RedirectAttributes redirectAttributes) {
        try {
            ScenarioDto scenario = scenarioAdminService.getScenarioById(id);
            scenario.setIsPublished(publish);
            scenarioAdminService.updateScenario(id, scenario);
            redirectAttributes.addFlashAttribute("success", publish ? "Scenario published successfully!" : "Scenario unpublished successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating scenario: " + e.getMessage());
        }
        return "redirect:/admin/scenarios";
    }

    /**
     * Extracts a simple map of questionId -> answerId from raw request parameters
     * where keys look like "answerIds[4]" and values are the selected answer IDs.
     */
    private Map<String, String> extractAnswerIds(Map<String, String> requestParams) {
        Map<String, String> answerIds = new HashMap<>();
        if (requestParams == null || requestParams.isEmpty()) {
            return answerIds;
        }

        String prefix = "answerIds[";
        String suffix = "]";

        for (Map.Entry<String, String> entry : requestParams.entrySet()) {
            String key = entry.getKey();
            if (key.startsWith(prefix) && key.endsWith(suffix)) {
                // Extract the inner questionId between brackets
                String questionId = key.substring(prefix.length(), key.length() - suffix.length());
                answerIds.put(questionId, entry.getValue());
            }
        }

        return answerIds;
    }
}


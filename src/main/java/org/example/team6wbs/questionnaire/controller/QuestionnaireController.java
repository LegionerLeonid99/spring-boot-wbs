package org.example.team6wbs.questionnaire.controller;

import org.example.team6wbs.questionnaire.dto.QuestionDto;
import org.example.team6wbs.questionnaire.entity.Session;
import org.example.team6wbs.questionnaire.service.QuestionnaireService;
import org.example.team6wbs.viewQuestionnaireResults.QuestionnaireResults;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/questionnaire")
public class QuestionnaireController {

    private final QuestionnaireService questionnaireService;

    public QuestionnaireController(QuestionnaireService questionnaireService) {
        this.questionnaireService = questionnaireService;
    }

    @GetMapping("/start")
    public String startQuestionnaire(Model model) {
        return "questionnaire/start";
    }

    @PostMapping("/start")
    public String createSession(@RequestParam("sessionType") String sessionType,
                                RedirectAttributes redirectAttributes) {
        Session.SessionType type = Session.SessionType.valueOf(sessionType.toUpperCase());
        Session session = questionnaireService.createSession(type);
        redirectAttributes.addAttribute("sessionId", session.getId());
        return "redirect:/questionnaire/question";
    }

    @GetMapping("/question")
    public String showQuestion(@RequestParam("sessionId") Long sessionId,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        try {
            QuestionDto question = questionnaireService.getCurrentQuestionForSession(sessionId);

            if (question == null) {
                // Questionnaire completed
                redirectAttributes.addAttribute("sessionId", sessionId);
                return "redirect:/questionnaire/complete";
            }

            model.addAttribute("question", question);
            model.addAttribute("sessionId", sessionId);
            return "questionnaire/question";
        } catch (Exception e) {
            model.addAttribute("error", "Error loading question: " + e.getMessage());
            return "questionnaire/error";
        }
    }

    @PostMapping("/answer")
    public String submitAnswer(@RequestParam("sessionId") Long sessionId,
                               @RequestParam(value = "answerId", required = false) Long answerId,
                               RedirectAttributes redirectAttributes) {
        if (answerId == null) {
            redirectAttributes.addFlashAttribute("error", "Please select an answer before proceeding.");
            redirectAttributes.addAttribute("sessionId", sessionId);
            return "redirect:/questionnaire/question";
        }

        try {
            QuestionDto nextQuestion = questionnaireService.getNextQuestion(answerId, sessionId);

            if (nextQuestion == null) {
                // Questionnaire completed
                redirectAttributes.addAttribute("sessionId", sessionId);
                return "redirect:/questionnaire/complete";
            }

            redirectAttributes.addAttribute("sessionId", sessionId);
            return "redirect:/questionnaire/question";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error processing answer: " + e.getMessage());
            redirectAttributes.addAttribute("sessionId", sessionId);
            return "redirect:/questionnaire/question";
        }
    }
//
//    @GetMapping("/complete")
//    public String completeQuestionnaire(@RequestParam("sessionId") Long sessionId, Model model) {
//        model.addAttribute("sessionId", sessionId);
//        return "questionnaire/complete";
//    }

    @GetMapping("/viewResults")
    public ModelAndView viewResults() {
        ModelAndView mav = new ModelAndView("viewResults");

        QuestionnaireResults results = new QuestionnaireResults("Complex", "detected ...",
                "Q1: yes, Q2: no", "caseID:A001");
        mav.addObject("results", results);
        return mav;
    }

    @GetMapping("/resume")
    public String resumeQuestionnaire(@RequestParam("sessionId") Long sessionId,
                                      RedirectAttributes redirectAttributes) {
        redirectAttributes.addAttribute("sessionId", sessionId);
        return "redirect:/questionnaire/question";
    }
}


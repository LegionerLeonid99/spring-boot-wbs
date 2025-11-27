package org.example.team6wbs.questionnaire.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/education-test")
public class EducationTestCategoriesController {

    @GetMapping("/categories")
    public ModelAndView viewCategories(@RequestParam(value = "sessionId", required = false) Long sessionId) {
        ModelAndView categoriesMav = new ModelAndView("categories");
        if (sessionId != null) {
            categoriesMav.addObject("sessionId", sessionId);
        }
        categoriesMav.addObject("urlPrefix", "/education-test");
        return categoriesMav;
    }

    @GetMapping("/statement")
    public ModelAndView showStatement(@RequestParam(defaultValue = "No Category Selected") String category,
                                      @RequestParam(value = "sessionId", required = false) Long sessionId) {
        ModelAndView statementMav = new ModelAndView("statement");
        statementMav.addObject("selectedCategory", category);
        if (sessionId != null) {
            statementMav.addObject("sessionId", sessionId);
        }
        statementMav.addObject("urlPrefix", "/education-test");
        return statementMav;
    }
}


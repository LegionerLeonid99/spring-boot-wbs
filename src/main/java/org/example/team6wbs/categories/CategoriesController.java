package org.example.team6wbs.categories;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class CategoriesController {
    @GetMapping("/categories")
    public ModelAndView viewResults(@RequestParam(value = "sessionId", required = false) Long sessionId) {
        ModelAndView categoriesMav = new ModelAndView("categories");
        if (sessionId != null) {
            categoriesMav.addObject("sessionId", sessionId);
        }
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
        return statementMav;
    }
    @GetMapping("/categoriesQuestionnaire")
    public ModelAndView categoriesQuestionnaire(@RequestParam String category) {
        ModelAndView questionnaireMav = new ModelAndView("categoriesQuestionnaire");
        questionnaireMav.addObject("selectedCategory", category);
        return questionnaireMav;
    }

}
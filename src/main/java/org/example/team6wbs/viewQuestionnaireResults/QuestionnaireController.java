package org.example.team6wbs.viewQuestionnaireResults;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;


@Controller
public class QuestionnaireController {

    @GetMapping("/viewResults")
    public ModelAndView viewResults() {
        ModelAndView mav = new ModelAndView("viewResults");

        QuestionnaireResults results = new QuestionnaireResults("Complex", "detected ...",
                "Q1: yes, Q2: no", "caseID:A001");
        mav.addObject("results", results);
        return mav;
    }

}

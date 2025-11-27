package org.example.team6wbs.analysis.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.team6wbs.analysis.service.ResultService;
import org.example.team6wbs.analysis.service.AnalysisService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequestMapping("/analysis")
public class AnalysisController {

    private final AnalysisService analysisService;
    private final ResultService resultService;

    public AnalysisController(AnalysisService analysisService, ResultService resultService) {
        this.analysisService = analysisService;
        this.resultService = resultService;
    }

    @GetMapping("/panel")
    public ModelAndView dashboard(HttpServletRequest request, Model model) {
        ModelAndView modelAndView = new ModelAndView("analysis/panel");

        List<Object[]> intensityPoints = this.resultService.getIntensityPoints();

        if(!intensityPoints.isEmpty()) {
            modelAndView.addObject("intensityPoints", intensityPoints);
            modelAndView.addObject("mostIntensity", intensityPoints.getFirst());
            modelAndView.addObject("leastIntensity", intensityPoints.getLast());
        }

        modelAndView.addObject("frequencyByTime", this.resultService.getFrequencyByTime());

        modelAndView.addObject("resultCount", this.resultService.getResultCount());
        modelAndView.addObject("locationCount", this.resultService.getLocationCount());

        return modelAndView;
    }

}

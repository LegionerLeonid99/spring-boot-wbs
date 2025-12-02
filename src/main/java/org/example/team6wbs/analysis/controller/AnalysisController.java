package org.example.team6wbs.analysis.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.team6wbs.analysis.RawLocation;
import org.example.team6wbs.analysis.service.ResultService;
import org.example.team6wbs.analysis.service.AnalysisService;
import org.example.team6wbs.utility.Pair;
import org.springframework.stereotype.Controller;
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
    public ModelAndView dashboard(HttpServletRequest request) {
        ModelAndView modelAndView = new ModelAndView("analysis/panel");

        List<Pair<RawLocation, Integer>> intensityPoints = this.resultService.getIntensityPoints();

        if(intensityPoints != null && !intensityPoints.isEmpty()) {
            modelAndView.addObject("intensityPoints", intensityPoints);
            modelAndView.addObject("mostIntensity", intensityPoints.getFirst());
            modelAndView.addObject("leastIntensity", intensityPoints.getLast());
        }

        return modelAndView;
    }
}

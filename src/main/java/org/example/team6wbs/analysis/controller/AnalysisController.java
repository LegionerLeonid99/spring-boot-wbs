package org.example.team6wbs.analysis.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.team6wbs.analysis.entity.Location;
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

        List<Object[]> intensityPoints = this.resultService.getIntensityPoints();

        modelAndView.addObject("intensityPoints", intensityPoints);
        modelAndView.addObject("mostIntensity", intensityPoints.getFirst());
        modelAndView.addObject("leastIntensity", intensityPoints.getLast());

        return modelAndView;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip) || !ip.contains(",")) {
            return request.getRemoteAddr();
        }
        return ip.split(",")[0];
    }

}

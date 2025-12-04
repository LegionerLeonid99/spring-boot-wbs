package org.example.team6wbs.dashboard;

import org.example.team6wbs.analysis.RawLocation;
import org.example.team6wbs.analysis.service.ResultService;
import org.example.team6wbs.utility.Pair;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
public class AdminDashboardController {

    private final ResultService resultService;

    public AdminDashboardController(ResultService resultService) {
        this.resultService = resultService;
    }

    @GetMapping("/adminDashboard")
    public ModelAndView adminDashboard(){
        ModelAndView modelAndView = new ModelAndView("dashboards/adminDashboard");

        List<Pair<RawLocation, Long>> intensityPoints = this.resultService.getIntensityPoints();

        if(intensityPoints != null && !intensityPoints.isEmpty()) {
            modelAndView.addObject("intensityPoints", intensityPoints);
        }

        modelAndView.addObject("frequencyByTime", this.resultService.getFrequencyByTime());

        return modelAndView;
    }
}

package org.example.team6wbs.dashboard;

import org.example.team6wbs.analytics.RawLocation;
import org.example.team6wbs.analytics.service.ResultService;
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

    @GetMapping("/admin/dashboard")
    public ModelAndView adminDashboard(){
        ModelAndView modelAndView = new ModelAndView("dashboards/admin-dashboard");

        List<Pair<RawLocation, Long>> intensityPoints = this.resultService.getIntensityPoints();
        List<Pair<RawLocation, Long>> referralIntensityPoints = this.resultService.getReferralIntensityPoints();
        if(intensityPoints != null && !intensityPoints.isEmpty()) {
            modelAndView.addObject("intensityPoints", intensityPoints);
        }
        if(referralIntensityPoints != null && !referralIntensityPoints.isEmpty()) {
            modelAndView.addObject("referralIntensityPoints", referralIntensityPoints);
        }

        modelAndView.addObject("frequencyByTime", this.resultService.getFrequencyByTime());

        return modelAndView;
    }
}

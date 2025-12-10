package org.example.team6wbs.dashboard;

import jakarta.servlet.http.HttpSession;
import org.example.team6wbs.analysis.RawLocation;
import org.example.team6wbs.analysis.service.ResultService;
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

    @GetMapping("/adminDashboard")
    public ModelAndView adminDashboard(HttpSession session) {
        ModelAndView modelAndView = new ModelAndView("dashboards/adminDashboard");

        String role = (String) session.getAttribute("userRole");
            if (role == null || !role.equals("ADMIN")) {
                return new ModelAndView("redirect:/login");
            }

        List<Pair<RawLocation, Long>> intensityPoints = this.resultService.getIntensityPoints();

    
        if (isAdmin) {
            List<Pair<org.example.team6wbs.analytics.RawLocation, Long>> intensityPoints = this.resultService.getIntensityPoints();
            List<Pair<org.example.team6wbs.analytics.RawLocation, Long>> referralIntensityPoints = this.resultService.getReferralIntensityPoints();
            if(intensityPoints != null && !intensityPoints.isEmpty()) {
                modelAndView.addObject("intensityPoints", intensityPoints);
            }
            if(referralIntensityPoints != null && !referralIntensityPoints.isEmpty()) {
                modelAndView.addObject("referralIntensityPoints", referralIntensityPoints);
            }

            modelAndView.addObject("frequencyByTime", this.resultService.getFrequencyByTime());
        }

        return modelAndView;
    }
}

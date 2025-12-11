package org.example.team6wbs.dashboard;

import jakarta.servlet.http.HttpSession;
import org.example.team6wbs.analytics.service.ResultService;
import org.example.team6wbs.login.entity.Role;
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
    public ModelAndView adminDashboard(HttpSession session){
        ModelAndView modelAndView = new ModelAndView("dashboards/admin-dashboard");

        // Get user role from session
        String userRole = (String) session.getAttribute("userRole");
        boolean isAdmin = Role.ADMIN.name().equalsIgnoreCase(userRole);
        modelAndView.addObject("isAdmin", isAdmin);

        // Only load analytics data for admin users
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

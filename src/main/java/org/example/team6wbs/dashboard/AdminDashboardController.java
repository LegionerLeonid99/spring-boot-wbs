package org.example.team6wbs.dashboard;

import jakarta.servlet.http.HttpSession;
import org.example.team6wbs.analysis.RawLocation;
import org.example.team6wbs.analysis.service.ResultService;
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

    @GetMapping("/adminDashboard")
    public ModelAndView adminDashboard(HttpSession session){
        ModelAndView modelAndView = new ModelAndView("dashboards/adminDashboard");

        // Get user role from session
        String userRole = (String) session.getAttribute("userRole");
        boolean isAdmin = Role.ADMIN.name().equalsIgnoreCase(userRole);
        modelAndView.addObject("isAdmin", isAdmin);

        // Only load analytics data for admin users
        if (isAdmin) {
            List<Pair<RawLocation, Long>> intensityPoints = this.resultService.getIntensityPoints();

            if(intensityPoints != null && !intensityPoints.isEmpty()) {
                modelAndView.addObject("intensityPoints", intensityPoints);
            }

            modelAndView.addObject("frequencyByTime", this.resultService.getFrequencyByTime());
        }

        return modelAndView;
    }
}

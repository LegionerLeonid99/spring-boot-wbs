package org.example.team6wbs.dashboard;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class StaffDashboardController {
    @GetMapping("/staffDashboard")
        public String staffDashboard(){
            return "dashboards/staffDashboard";
        }

    @GetMapping("/patientCases")
    public String patientCases(){
        return "patientCases";
    }


    }


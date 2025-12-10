package org.example.team6wbs.analytics.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.team6wbs.analytics.RawLocation;
import org.example.team6wbs.analytics.entity.Location;
import org.example.team6wbs.analytics.service.AnalyticsService;
import org.example.team6wbs.analytics.service.ResultService;
import org.example.team6wbs.utility.Pair;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsApiController {

    private final AnalyticsService analyticsService;
    private final ResultService resultService;

    public AnalyticsApiController(AnalyticsService analyticsService, ResultService resultService) {
        this.analyticsService = analyticsService;
        this.resultService = resultService;
    }

    @GetMapping("/intensity-points")
    public List<Pair<RawLocation, Long>> getIntensityPoints() {
        return this.resultService.getIntensityPoints();
    }

    @GetMapping("/most-intense-point")
    public Pair<RawLocation, Long> getMostIntensePoint() {
        return this.resultService.getMostIntensePoint();
    }

    @GetMapping("/least-intense-point")
    public Pair<RawLocation, Long> getLeastIntensePoint() {
        return this.resultService.getLeastIntensePoint();
    }

    @GetMapping("/location")
    public Location getLocation(HttpServletRequest request) {
        return this.analyticsService.getLocation(request);
    }

}

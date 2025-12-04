package org.example.team6wbs.analysis.controller;

import org.example.team6wbs.analysis.RawLocation;
import org.example.team6wbs.analysis.service.AnalysisService;
import org.example.team6wbs.analysis.service.ResultService;
import org.example.team6wbs.utility.Pair;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/analysis")
public class AnalysisApiController {

    private final AnalysisService analysisService;
    private final ResultService resultService;

    public AnalysisApiController(AnalysisService analysisService, ResultService resultService) {
        this.analysisService = analysisService;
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

}

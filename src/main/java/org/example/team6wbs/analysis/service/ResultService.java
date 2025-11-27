package org.example.team6wbs.analysis.service;

import org.example.team6wbs.analysis.entity.Result;
import org.example.team6wbs.analysis.repository.LocationRepository;
import org.example.team6wbs.analysis.repository.ResultRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ResultService {

    private final ResultRepository resultRepository;
    private final LocationRepository locationRepository;

    public ResultService(ResultRepository resultRepository, LocationRepository locationRepository) {
        this.resultRepository = resultRepository;
        this.locationRepository = locationRepository;
    }

    public List<Result> getAllResults() {
        return this.resultRepository.findAll();
    }

    public List<Object[]> getIntensityPoints() {
        return this.locationRepository.getLocationFrequencies();
    }

    public List<Object[]> getFrequencyByTime() {
        return this.resultRepository.getFrequencyByTime();
    }

    public long getResultCount() {
        return this.resultRepository.count();
    }

    public long getLocationCount() {
        return this.locationRepository.count();
    }
}

package org.example.team6wbs.analysis.service;

import org.example.team6wbs.analysis.RawLocation;
import org.example.team6wbs.analysis.entity.Result;
import org.example.team6wbs.analysis.repository.LocationRepository;
import org.example.team6wbs.analysis.repository.ResultRepository;
import org.example.team6wbs.utility.Pair;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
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

    public List<Pair<RawLocation, Integer>> getIntensityPoints() {
        List<Object[]> objectArrays = this.locationRepository.getLocationFrequencies();
        List<Pair<RawLocation, Integer>> pairs = new ArrayList<>();

        objectArrays.forEach(objectArray -> pairs.add(this.toLocationFrequencyPair(objectArray)));

        return pairs;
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

    public Pair<RawLocation, Integer> getMostIntensePoint() {
        return this.toLocationFrequencyPair(this.locationRepository.getMostFrequentLocation());
    }

    public Pair<RawLocation, Integer> getLeastIntensePoint() {
        return this.toLocationFrequencyPair(this.locationRepository.getLeastFrequentLocation());
    }

    private Pair<RawLocation, Integer> toLocationFrequencyPair(Object[] objectArray) {
        if(objectArray == null) return null;
        return new Pair<>(
                new RawLocation((Double) objectArray[1], (Double) objectArray[2], (String) objectArray[3]),
                (Integer) objectArray[4]
        );
    }
}

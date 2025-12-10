package org.example.team6wbs.analytics.service;

import org.example.team6wbs.analytics.RawLocation;
import org.example.team6wbs.analytics.entity.Result;
import org.example.team6wbs.analytics.repository.LocationRepository;
import org.example.team6wbs.analytics.repository.ResultRepository;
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

    public void save(Result result) {
        this.resultRepository.save(result);
    }

    public List<Result> getAllResults() {
        return this.resultRepository.findAll();
    }

    public List<Pair<RawLocation, Long>> getIntensityPoints() {
        List<Object[]> objectArrays = this.locationRepository.getLocationFrequencies();
        List<Pair<RawLocation, Long>> pairs = new ArrayList<>();

        objectArrays.forEach(objectArray -> pairs.add(this.toLocationFrequencyPair(objectArray)));

        return pairs;
    }

    public List<Pair<RawLocation, Long>> getReferralIntensityPoints() {
        List<Object[]> objectArrays = this.locationRepository.getReferralLocationFrequencies();

        List<Pair<RawLocation, Long>> pairs = new ArrayList<>();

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

    public Pair<RawLocation, Long> getMostIntensePoint() {
        return this.toLocationFrequencyPair(this.locationRepository.getMostFrequentLocation().getFirst());
    }

    public Pair<RawLocation, Long> getLeastIntensePoint() {
        return this.toLocationFrequencyPair(this.locationRepository.getLeastFrequentLocation().getFirst());
    }

    private Pair<RawLocation, Long> toLocationFrequencyPair(Object[] objectArray) {
        if(objectArray == null) return null;
        return new Pair<>(
                new RawLocation((Double) objectArray[1], (Double) objectArray[2], (String) objectArray[3]),
                (Long) objectArray[4]
        );
    }
}

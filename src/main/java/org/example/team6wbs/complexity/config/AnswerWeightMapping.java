package org.example.team6wbs.complexity.config;

import java.util.Map;

public class AnswerWeightMapping {
    private Map<Long, Integer> answerWeights;

    public AnswerWeightMapping(Map<Long, Integer> answerWeights) {
        this.answerWeights = answerWeights;
    }

    public Map<Long, Integer> answerWeights() {
        return answerWeights;
    }

    public void updateWeights(Map<Long, Integer> newWeights) {
        this.answerWeights = newWeights;
    }
}

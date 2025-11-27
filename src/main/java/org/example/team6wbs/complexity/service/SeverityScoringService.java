package org.example.team6wbs.complexity.service;

import org.example.team6wbs.complexity.config.AnswerWeightMapping;
import org.example.team6wbs.complexity.record.CaseSeverityThresholds;
import org.example.team6wbs.complexity.record.ReferralDecisionResult;

import java.util.Map;

public interface SeverityScoringService {

    AnswerWeightMapping getMapping();
    CaseSeverityThresholds getThresholds();
    ReferralDecisionResult evaluate(Map<Long, Long> selectedAnswers);
}
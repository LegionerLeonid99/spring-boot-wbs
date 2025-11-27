package org.example.team6wbs.complexity.service;

import org.example.team6wbs.complexity.config.AnswerWeightMapping;
import org.example.team6wbs.complexity.record.CaseSeverityThresholds;
import org.example.team6wbs.complexity.record.ReferralDecisionResult;
import org.example.team6wbs.complexity.record.ReferralLevel;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class SeverityScoringServiceImpl implements SeverityScoringService {

    private final AnswerWeightMapping mapping;
    private final CaseSeverityThresholds thresholds;

    public SeverityScoringServiceImpl(AnswerWeightMapping mapping, CaseSeverityThresholds thresholds) {
        this.mapping = mapping;
        this.thresholds = thresholds;
    }


    @Override
    public AnswerWeightMapping getMapping() {
        return mapping;
    }

    @Override
    public CaseSeverityThresholds getThresholds() {
        return thresholds;
    }

    public ReferralDecisionResult evaluate(Map<Long,Long> selectedAnswers) {
        int totalWeight = 0;

        // Iterate over the answer IDs from the user submission
        for (Long answerId : selectedAnswers.values()) {
            Integer weight = mapping.answerWeights().get(answerId);
            if (weight != null) {
                totalWeight += weight;
            }
        }

        ReferralLevel level;
        String guidance;

        if (totalWeight >= thresholds.urgentReferral()) {
            level = ReferralLevel.URGENT_REFERRAL;
            guidance = "Urgent referral is strongly recommended.";
        } else if (totalWeight >= thresholds.referral()) {
            level = ReferralLevel.REFERRAL;
            guidance = "Referral recommended when convenient.";
        } else {
            level = ReferralLevel.MONITOR;
            guidance = "Continue monitoring within current care pathway.";
        }

        return new ReferralDecisionResult(totalWeight, level, guidance);
    }
}

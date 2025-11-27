package org.example.team6wbs.complexity.record;

public record ReferralDecisionResult(
        int totalWeight,
        ReferralLevel referralLevel,
        String guidance
) {}

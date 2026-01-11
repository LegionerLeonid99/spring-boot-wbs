package org.example.team6wbs.complexity.config;

import org.example.team6wbs.questionnaire.repository.AnswerRepository;
import org.example.team6wbs.questionnaire.entity.Answer;
import org.example.team6wbs.complexity.record.CaseSeverityThresholds;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.Collections;

@Configuration
public class SeverityConfiguration {

    private final AnswerRepository answerRepository;

    public SeverityConfiguration(AnswerRepository answerRepository) {
        this.answerRepository = answerRepository;
    }

    @Bean
    public AnswerWeightMapping answerWeightMapping() {
        return new AnswerWeightMapping(Collections.emptyMap());
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        Map<Long, Integer> weights = answerRepository.findAll().stream()
                .filter(a -> a.getWeight() != null)
                .collect(Collectors.toMap(Answer::getId, a -> a.getWeight().intValue()));
        answerWeightMapping().updateWeights(weights);
    }

    @Bean
    public CaseSeverityThresholds caseSeverityThresholds(
            @Value("${complexity.thresholds.monitor:10}") int monitor,
            @Value("${complexity.thresholds.referral:50}") int referral,
            @Value("${complexity.thresholds.urgent-referral:80}") int urgentReferral) {
        return new CaseSeverityThresholds(monitor, referral, urgentReferral);
    }
}

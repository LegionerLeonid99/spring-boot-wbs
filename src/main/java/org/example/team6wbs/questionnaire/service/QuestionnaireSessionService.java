package org.example.team6wbs.questionnaire.service;

import org.example.team6wbs.questionnaire.repository.QuestionnaireSessionRepository;
import org.springframework.stereotype.Service;

@Service
public class QuestionnaireSessionService {
    private final QuestionnaireSessionRepository repository;

    public QuestionnaireSessionService(QuestionnaireSessionRepository repository) {
        this.repository = repository;
    }

}

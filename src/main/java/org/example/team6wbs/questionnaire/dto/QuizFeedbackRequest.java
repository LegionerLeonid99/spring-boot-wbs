package org.example.team6wbs.questionnaire.dto;

import java.util.List;

public class QuizFeedbackRequest {
    private Long sessionId;
    private String category;
    private String scenario;
    private Long scenarioId; // For admin scenarios
    private List<QuestionAnswerData> questions;
    private String userResult;
    private String userExplanation;

    public QuizFeedbackRequest() {
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getScenario() {
        return scenario;
    }

    public void setScenario(String scenario) {
        this.scenario = scenario;
    }

    public List<QuestionAnswerData> getQuestions() {
        return questions;
    }

    public void setQuestions(List<QuestionAnswerData> questions) {
        this.questions = questions;
    }

    public String getUserResult() {
        return userResult;
    }

    public void setUserResult(String userResult) {
        this.userResult = userResult;
    }

    public String getUserExplanation() {
        return userExplanation;
    }

    public void setUserExplanation(String userExplanation) {
        this.userExplanation = userExplanation;
    }

    public Long getScenarioId() {
        return scenarioId;
    }

    public void setScenarioId(Long scenarioId) {
        this.scenarioId = scenarioId;
    }

    public static class QuestionAnswerData {
        private Long id;
        private String text;
        private List<AnswerData> answers;
        private Long selectedAnswerId;

        public QuestionAnswerData() {
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }

        public List<AnswerData> getAnswers() {
            return answers;
        }

        public void setAnswers(List<AnswerData> answers) {
            this.answers = answers;
        }

        public Long getSelectedAnswerId() {
            return selectedAnswerId;
        }

        public void setSelectedAnswerId(Long selectedAnswerId) {
            this.selectedAnswerId = selectedAnswerId;
        }
    }

    public static class AnswerData {
        private Long id;
        private String text;

        public AnswerData() {
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }
    }
}


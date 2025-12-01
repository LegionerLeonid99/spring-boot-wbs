package org.example.team6wbs.questionnaire.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ScenarioDto {
    private Long id;
    private String title;
    private String category;
    private String scenarioText;
    private Boolean isPublished;
    private String complexityResult; // COMPLEX or NON-COMPLEX
    private String overallFeedback; // Overall explanation/feedback
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<ScenarioQuestionDto> questions = new ArrayList<>();
    private List<ScenarioAnswerDto> answers = new ArrayList<>();
    private List<ScenarioFeedbackDto> feedbacks = new ArrayList<>();

    public ScenarioDto() {
        this.isPublished = false;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getScenarioText() {
        return scenarioText;
    }

    public void setScenarioText(String scenarioText) {
        this.scenarioText = scenarioText;
    }

    public Boolean getIsPublished() {
        return isPublished;
    }

    public void setIsPublished(Boolean isPublished) {
        this.isPublished = isPublished;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getComplexityResult() {
        return complexityResult;
    }

    public void setComplexityResult(String complexityResult) {
        this.complexityResult = complexityResult;
    }

    public String getOverallFeedback() {
        return overallFeedback;
    }

    public void setOverallFeedback(String overallFeedback) {
        this.overallFeedback = overallFeedback;
    }

    public List<ScenarioQuestionDto> getQuestions() {
        return questions;
    }

    public void setQuestions(List<ScenarioQuestionDto> questions) {
        this.questions = questions;
    }

    public List<ScenarioAnswerDto> getAnswers() {
        return answers;
    }

    public void setAnswers(List<ScenarioAnswerDto> answers) {
        this.answers = answers;
    }

    public List<ScenarioFeedbackDto> getFeedbacks() {
        return feedbacks;
    }

    public void setFeedbacks(List<ScenarioFeedbackDto> feedbacks) {
        this.feedbacks = feedbacks;
    }
}


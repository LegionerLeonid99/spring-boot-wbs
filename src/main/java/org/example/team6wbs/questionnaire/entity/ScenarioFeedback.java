package org.example.team6wbs.questionnaire.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "scenario_feedback",
        uniqueConstraints = @UniqueConstraint(name = "unique_scenario_question_answer_feedback", columnNames = {"scenario_id", "question_id", "answer_id"}),
        indexes = {
                @Index(name = "idx_scenario_id", columnList = "scenario_id"),
                @Index(name = "idx_question_id", columnList = "question_id"),
                @Index(name = "idx_answer_id", columnList = "answer_id")
        })
public class ScenarioFeedback {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "scenario_id", nullable = false)
    private Long scenarioId;

    @Column(name = "question_id", nullable = false)
    private Long questionId;

    @Column(name = "answer_id", nullable = false)
    private Long answerId; // Feedback for this specific answer

    @Column(name = "feedback_text", nullable = false, columnDefinition = "TEXT")
    private String feedbackText;

    public ScenarioFeedback() {
    }

    public ScenarioFeedback(Long scenarioId, Long questionId, Long answerId, String feedbackText) {
        this.scenarioId = scenarioId;
        this.questionId = questionId;
        this.answerId = answerId;
        this.feedbackText = feedbackText;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getScenarioId() {
        return scenarioId;
    }

    public void setScenarioId(Long scenarioId) {
        this.scenarioId = scenarioId;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public Long getAnswerId() {
        return answerId;
    }

    public void setAnswerId(Long answerId) {
        this.answerId = answerId;
    }

    public String getFeedbackText() {
        return feedbackText;
    }

    public void setFeedbackText(String feedbackText) {
        this.feedbackText = feedbackText;
    }
}


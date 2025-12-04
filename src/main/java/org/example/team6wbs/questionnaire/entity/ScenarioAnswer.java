package org.example.team6wbs.questionnaire.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "scenario_answers",
        uniqueConstraints = @UniqueConstraint(name = "unique_scenario_question_answer", columnNames = {"scenario_id", "question_id"}),
        indexes = {
                @Index(name = "idx_scenario_id", columnList = "scenario_id"),
                @Index(name = "idx_question_id", columnList = "question_id"),
                @Index(name = "idx_answer_id", columnList = "answer_id")
        })
public class ScenarioAnswer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "scenario_id", nullable = false)
    private Long scenarioId;

    @Column(name = "question_id", nullable = false)
    private Long questionId;

    @Column(name = "answer_id", nullable = false)
    private Long answerId; // The correct/preferred answer for this scenario

    public ScenarioAnswer() {
    }

    public ScenarioAnswer(Long scenarioId, Long questionId, Long answerId) {
        this.scenarioId = scenarioId;
        this.questionId = questionId;
        this.answerId = answerId;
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
}


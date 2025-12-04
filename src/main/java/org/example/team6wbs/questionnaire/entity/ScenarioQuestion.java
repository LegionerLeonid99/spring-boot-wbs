package org.example.team6wbs.questionnaire.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "scenario_questions",
        uniqueConstraints = @UniqueConstraint(name = "unique_scenario_question", columnNames = {"scenario_id", "question_id"}),
        indexes = {
                @Index(name = "idx_scenario_id", columnList = "scenario_id"),
                @Index(name = "idx_question_id", columnList = "question_id")
        })
public class ScenarioQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "scenario_id", nullable = false)
    private Long scenarioId;

    @Column(name = "question_id", nullable = false)
    private Long questionId;

    @Column(name = "order_index", nullable = false)
    private Integer orderIndex;

    public ScenarioQuestion() {
    }

    public ScenarioQuestion(Long scenarioId, Long questionId, Integer orderIndex) {
        this.scenarioId = scenarioId;
        this.questionId = questionId;
        this.orderIndex = orderIndex;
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

    public Integer getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(Integer orderIndex) {
        this.orderIndex = orderIndex;
    }
}


package org.example.team6wbs.questionnaire.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "scenarios", indexes = {
        @Index(name = "idx_category", columnList = "category"),
        @Index(name = "idx_is_published", columnList = "is_published"),
        @Index(name = "idx_created_at", columnList = "created_at")
})
public class Scenario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(nullable = false, length = 50)
    private String category; // ABO, Rh, Antibody ID, Autoantibody ID, Crossmatch

    @Column(name = "scenario_text", nullable = false, columnDefinition = "TEXT")
    private String scenarioText;

    @Column(name = "is_published", nullable = false)
    private Boolean isPublished = false;

    @Column(name = "complexity_result", length = 20)
    private String complexityResult; // COMPLEX or NON-COMPLEX

    @Column(name = "overall_feedback", columnDefinition = "TEXT")
    private String overallFeedback; // Overall explanation/feedback for the scenario

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Scenario() {
        this.isPublished = false;
    }

    public Scenario(String title, String category, String scenarioText) {
        this();
        this.title = title;
        this.category = category;
        this.scenarioText = scenarioText;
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
}


package org.example.team6wbs.questionnaire.entity;

import jakarta.persistence.*;
import org.example.team6wbs.login.entity.User;
import java.time.LocalDateTime;

@Entity
@Table(name = "sessions")
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "session_type", nullable = false, length = 50)
    private SessionType sessionType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "is_completed")
    private Boolean isCompleted = false;

    @Column(name = "initial_weight")
    private Long initialWeight;

    @Column(name = "education_mode", length = 20)
    private String educationMode; // 'generate', 'quiz', or 'test' - only for EDUCATIONAL sessions

    @Column(name = "education_category", length = 50)
    private String educationCategory; // Category for educational sessions (ABO, Rh, etc.)

    @Column(name = "education_scenario_id")
    private Long educationScenarioId; // Scenario ID for educational sessions (if admin scenario selected)

    @Column(name = "current_progress_url", length = 500)
    private String currentProgressUrl; // URL to continue/resume the session (e.g., quiz page URL)

    public enum SessionType {
        PATIENT_CASE,
        EDUCATIONAL
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Session() {}

    public Session(SessionType sessionType) {
        this.sessionType = sessionType;
    }

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public SessionType getSessionType() { return sessionType; }

    public void setSessionType(SessionType sessionType) { this.sessionType = sessionType; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Boolean getIsCompleted() { return isCompleted; }

    public void setIsCompleted(Boolean isCompleted) { this.isCompleted = isCompleted; }

    public Long getInitialWeight() { return initialWeight; }

    public void setInitialWeight(Long initialWeight) { this.initialWeight = initialWeight; }

    public User getUser() { return user; }

    public void setUser(User user) { this.user = user; }

    public String getEducationMode() { return educationMode; }

    public void setEducationMode(String educationMode) { this.educationMode = educationMode; }

    public String getEducationCategory() { return educationCategory; }

    public void setEducationCategory(String educationCategory) { this.educationCategory = educationCategory; }

    public Long getEducationScenarioId() { return educationScenarioId; }

    public void setEducationScenarioId(Long educationScenarioId) { this.educationScenarioId = educationScenarioId; }

    public String getCurrentProgressUrl() { return currentProgressUrl; }

    public void setCurrentProgressUrl(String currentProgressUrl) { this.currentProgressUrl = currentProgressUrl; }
}

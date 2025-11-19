package org.example.team6wbs.questionnaire.entity;


import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sessions")
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "session_type", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private SessionType sessionType;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "is_completed")
    private Boolean isCompleted = false;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SessionAnswer> sessionAnswers = new ArrayList<>();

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

    public Session() {
    }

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

    public List<SessionAnswer> getSessionAnswers() { return sessionAnswers; }

    public void setSessionAnswers(List<SessionAnswer> sessionAnswers) { this.sessionAnswers = sessionAnswers; }

    public void addSessionAnswer(SessionAnswer sessionAnswer) {
        sessionAnswers.add(sessionAnswer);
        sessionAnswer.setSession(this);
    }
}


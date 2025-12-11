package org.example.team6wbs.questionnaire.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "quiz_results",
        uniqueConstraints = @UniqueConstraint(name = "unique_session_quiz_result", columnNames = "session_id"),
        indexes = {
                @Index(name = "idx_session_id", columnList = "session_id"),
                @Index(name = "idx_created_at", columnList = "created_at")
        })
public class QuizResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private Session session;

    @Column(name = "user_result", length = 20)
    private String userResult; // COMPLEX or NON-COMPLEX

    @Column(name = "user_explanation", columnDefinition = "TEXT")
    private String userExplanation;

    @Column(name = "correct_result", length = 20)
    private String correctResult; // COMPLEX or NON-COMPLEX

    @Column(name = "feedback", columnDefinition = "TEXT")
    private String feedback; // Expert or AI feedback

    @Column(name = "is_correct")
    private Boolean isCorrect = false;

    @Column(name = "question_answers_json", columnDefinition = "TEXT")
    private String questionAnswersJson; // JSON string storing question-answer pairs

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public QuizResult() {}

    public QuizResult(Session session, String userResult, String userExplanation,
                      String correctResult, String feedback, Boolean isCorrect,
                      String questionAnswersJson) {
        this.session = session;
        this.userResult = userResult;
        this.userExplanation = userExplanation;
        this.correctResult = correctResult;
        this.feedback = feedback;
        this.isCorrect = isCorrect;
        this.questionAnswersJson = questionAnswersJson;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Session getSession() {
        return session;
    }

    public void setSession(Session session) {
        this.session = session;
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

    public String getCorrectResult() {
        return correctResult;
    }

    public void setCorrectResult(String correctResult) {
        this.correctResult = correctResult;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public Boolean getIsCorrect() {
        return isCorrect;
    }

    public void setIsCorrect(Boolean isCorrect) {
        this.isCorrect = isCorrect;
    }

    public String getQuestionAnswersJson() {
        return questionAnswersJson;
    }

    public void setQuestionAnswersJson(String questionAnswersJson) {
        this.questionAnswersJson = questionAnswersJson;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

package org.example.team6wbs.questionnaire.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "session_answers")
public class SessionAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private Session session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "answer_id", nullable = false)
    private Answer answer;

    @Column(name = "answered_at", nullable = false)
    private LocalDateTime answeredAt;

    @PrePersist
    protected void onCreate() {
        if (answeredAt == null) {
            answeredAt = LocalDateTime.now();
        }
    }

    public SessionAnswer() {}

    public SessionAnswer(Session session, Question question, Answer answer) {
        this.session = session;
        this.question = question;
        this.answer = answer;
    }

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public Session getSession() { return session; }

    public void setSession(Session session) { this.session = session; }

    public Question getQuestion() { return question; }

    public void setQuestion(Question question) { this.question = question; }

    public Answer getAnswer() { return answer; }

    public void setAnswer(Answer answer) { this.answer = answer; }

    public LocalDateTime getAnsweredAt() { return answeredAt; }

    public void setAnsweredAt(LocalDateTime answeredAt) { this.answeredAt = answeredAt; }
}

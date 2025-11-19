package org.example.team6wbs.questionnaire.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "answers")
public class Answer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String text;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "next_question_id")
    private Question nextQuestion;

    public Answer() {}

    public Answer(String text) { this.text = text; }

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getText() { return text; }

    public void setText(String text) { this.text = text; }

    public Question getQuestion() { return question; }

    public void setQuestion(Question question) { this.question = question; }

    public Question getNextQuestion() { return nextQuestion; }

    public void setNextQuestion(Question nextQuestion) { this.nextQuestion = nextQuestion; }
}

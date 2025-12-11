package org.example.team6wbs.form.dto;

import jakarta.validation.constraints.NotNull;

// DTO for submitting an answer to a specific question in a form
public class AnswerRequest {

    @NotNull
    private Long questionId;

    // Allow nullable answerText so optional questions can be left blank
    private String answerText;

    // Constructors, getters, and setters
    public AnswerRequest() {
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getAnswerText() {
        return answerText;
    }

    public void setAnswerText(String answerText) {
        this.answerText = answerText;
    }
}

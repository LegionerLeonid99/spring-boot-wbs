package org.example.team6wbs.questionnaire.dto;

public class QuestionSummaryDto {
    private Long questionId;
    private String questionText;
    private Long answerId;
    private String answerText;
    private Integer questionOrder; // Order in which questions were answered

    public QuestionSummaryDto() {
    }

    public QuestionSummaryDto(Long questionId, String questionText, Long answerId, String answerText, Integer questionOrder) {
        this.questionId = questionId;
        this.questionText = questionText;
        this.answerId = answerId;
        this.answerText = answerText;
        this.questionOrder = questionOrder;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public Long getAnswerId() {
        return answerId;
    }

    public void setAnswerId(Long answerId) {
        this.answerId = answerId;
    }

    public String getAnswerText() {
        return answerText;
    }

    public void setAnswerText(String answerText) {
        this.answerText = answerText;
    }

    public Integer getQuestionOrder() {
        return questionOrder;
    }

    public void setQuestionOrder(Integer questionOrder) {
        this.questionOrder = questionOrder;
    }
}


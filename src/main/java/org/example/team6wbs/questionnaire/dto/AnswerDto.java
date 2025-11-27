package org.example.team6wbs.questionnaire.dto;

import java.io.Serializable;

public class AnswerDto implements Serializable {
    private Long id;
    private String text;
    private Long nextQuestionId;
    private String endMessage;
    private Long weight;
    private Long questionId; // ID of the question this answer belongs to

    public AnswerDto() {}

    public AnswerDto(Long id, String text) {
        this(id, text, null, null, null);
    }

    public AnswerDto(Long id, String text, Long nextQuestionId, String endMessage, Long weight) {
        this.id = id;
        this.text = text;
        this.nextQuestionId = nextQuestionId;
        this.endMessage = endMessage;
        this.weight = weight;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Long getNextQuestionId() {
        return nextQuestionId;
    }

    public void setNextQuestionId(Long nextQuestionId) {
        this.nextQuestionId = nextQuestionId;
    }

    public String getEndMessage() {
        return endMessage;
    }

    public void setEndMessage(String endMessage) {
        this.endMessage = endMessage;
    }

    public Long getWeight() {
        return weight;
    }

    public void setWeight(Long weight) {
        this.weight = weight;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }
}

package org.example.team6wbs.questionnaire.dto;

import java.util.ArrayList;
import java.util.List;

public class QuestionDto {
    private Long id;
    private String text;
    private List<AnswerDto> answers = new ArrayList<>();

    public QuestionDto() {
    }

    public QuestionDto(Long id, String text) {
        this.id = id;
        this.text = text;
    }

    public Long getId() { return id;}

    public void setId(Long id) { this.id = id;}

    public String getText() { return text; }

    public void setText(String text) { this.text = text; }

    public List<AnswerDto> getAnswers() { return answers; }

    public void setAnswers(List<AnswerDto> answers) { this.answers = answers; }
}

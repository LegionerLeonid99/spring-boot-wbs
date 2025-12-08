package org.example.team6wbs.form.dto;

import java.util.List;

public class FormDto {
    private Long id;
    private String name;
    private List<QuestionDto> questions;

    // Constructor, getters, and setters
    public FormDto(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    // Overloaded constructor to include questions
    public FormDto(Long id, String name, List<QuestionDto> questions) {
        this.id = id;
        this.name = name;
        this.questions = questions;
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public List<QuestionDto> getQuestions() {
        return questions;
    }

    public void setQuestions(List<QuestionDto> questions) {
        this.questions = questions;
    }
}

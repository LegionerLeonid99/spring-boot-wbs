package org.example.team6wbs.questionnaire.dto;

import java.util.ArrayList;
import java.util.List;

public class QuestionDto {
    private Long id;
    private String text;
    private List<AnswerDto> answers = new ArrayList<>();
    private Long selectedAnswerId; //For tracking which answer was selected in a session
    private String suggestion; // Guidance/suggestion text for the question
    private String category; // ABO, Rh, Antibody ID, Autoantibody ID, Crossmatch
    private String informationPoint; //Information to display after certain answers
    private Boolean isFirstQuestion; // Whether this is the first question in the questionnaire
    private String imagePath; //Path to uploaded image for the question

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

    public Long getSelectedAnswerId() { return selectedAnswerId;}

    public void setSelectedAnswerId(Long selectedAnswerId) { this.selectedAnswerId = selectedAnswerId; }

    public String getSuggestion() { return suggestion; }

    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }

    public String getCategory() { return category; }

    public void setCategory(String category) { this.category = category; }

    public String getInformationPoint() { return informationPoint; }

    public void setInformationPoint(String informationPoint) { this.informationPoint = informationPoint; }

    public Boolean getIsFirstQuestion() { return isFirstQuestion; }

    public void setIsFirstQuestion(Boolean isFirstQuestion) { this.isFirstQuestion = isFirstQuestion; }

    public String getImagePath() { return imagePath; }

    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}

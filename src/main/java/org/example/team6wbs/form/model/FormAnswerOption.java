package org.example.team6wbs.form.model;

/**
 * Entity representing a predefined answer option for a form question with an associated weight.
 * Used to calculate initial complexity scores based on form responses.
 */
public class FormAnswerOption {
    private Long id;
    private Long questionId;
    private String optionText;
    private Long weight;

    public FormAnswerOption() {
    }

    public FormAnswerOption(Long id, Long questionId, String optionText, Long weight) {
        this.id = id;
        this.questionId = questionId;
        this.optionText = optionText;
        this.weight = weight;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getOptionText() {
        return optionText;
    }

    public void setOptionText(String optionText) {
        this.optionText = optionText;
    }

    public Long getWeight() {
        return weight;
    }

    public void setWeight(Long weight) {
        this.weight = weight;
    }
}


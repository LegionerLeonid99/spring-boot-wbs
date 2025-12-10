package org.example.team6wbs.form.model;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("form_questions")
public class Question {
    @Id private Long id;
    @Column("form_id") private Long formId;
    private String text;
    private int orderIndex; // The order number of the question in the form
    private boolean required; // If false, the question is optional
    private QuestionType type; // Type of question (e.g., TEXT, MULTIPLE_CHOICE)
    private String options; // JSON string of options for MULTIPLE_CHOICE, CHECKBOX, RADIO_BUTTON

    public Question(Long id, Long formId, String text, int orderIndex, boolean required, QuestionType type, String options) {
        this.id = id;
        this.formId = formId;
        this.text = text;
        this.orderIndex = orderIndex;
        this.required = required;
        this.type = type;
        this.options = options;
    }

    public Long getFormId() {
        return formId;
    }

    public enum QuestionType {
        TEXT, TEXTAREA, MULTIPLE_CHOICE, CHECKBOX, RADIO_BUTTON, RADIO, SELECT
    }

    // Getters
    public Long getId() {
        return id;
    }

    public boolean isRequired() {
        return required;
    }

    public QuestionType getType() {
        return type;
    }

    public String getText() {
        return text;
    }

    public int getOrderIndex() {
        return orderIndex;
    }

    public String getOptions() {
        return options;
    }
}


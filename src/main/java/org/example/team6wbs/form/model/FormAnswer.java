package org.example.team6wbs.form.model;
import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table(name = "form_answer")
public class FormAnswer {

    @Id
    private Long id;

    @Column("form_response_id")
    private Long formResponseId;

    @Column("question_id")
    private Long questionId;

    //For text / choice you can start with a single value column
    @Column("value")
    private String value;

    @Column("created_at")
    private LocalDateTime createdAt;


    // Constructors
    public FormAnswer() {
    }

    public FormAnswer(Long formResponseId, Long questionId, String value) {
        this.formResponseId = formResponseId;
        this.questionId = questionId;
        this.value = value;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFormResponseId() {
        return formResponseId;
    }

    public void setFormResponseId(Long formResponseId) {
        this.formResponseId = formResponseId;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

}

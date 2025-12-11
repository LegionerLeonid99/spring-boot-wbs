package org.example.team6wbs.form.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class FormResponseRequest {

    // The ID of the form being responded to
    @NotNull
    private Long formId;
    private Long patientId;


    // The list of answers provided in the form response
    @Valid
    private List<AnswerRequest> answers;

    // Constructors, getters, and setters
    public FormResponseRequest(Long formId, Long patientId, List<AnswerRequest> answers) {
        this.formId = formId;
        this.patientId = patientId;
        this.answers = answers;
    }

    public FormResponseRequest() {

    }

    // Getters and setters

    public Long getFormId() {
        return formId;
    }
    public void setFormId(Long formId) {
        this.formId = formId;
    }

    public Long getPatientId() {
        return patientId;
    }
    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public List<AnswerRequest> getAnswers() {
        return answers;
    }

    public void setAnswers(List<AnswerRequest> answers) {
        this.answers = answers;
    }
}

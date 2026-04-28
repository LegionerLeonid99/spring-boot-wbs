package org.example.team6wbs.form.model;


import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;
import org.springframework.data.domain.Version;

@Table(name = "form_response")
public class FormResponse {

    //Table for form response with optimistic locking via version field

    @Id
    private Long id;

    @Version
    private Integer version;

    @Column("form_id")
    private Long formId;

    @Column("patient_id")
    private Long patientId;

    @Column("status")
    private String status;

    @Column("created_at")
    private LocalDateTime createdAt;

    @Column("updated_at")
    private LocalDateTime updatedAt;

    // one Form Response to many Form Answers
    @MappedCollection(idColumn = "form_response_id")
    private Set<FormAnswer> answers = new LinkedHashSet<>();

    public enum FormStatus {
        DRAFT, SUBMITTED
    }

    //Constructors

    public FormResponse() {
    }

    public FormResponse(Long formId, Long patientId, String status) {
        this.formId = formId;
        this.patientId = patientId;
        this.status = status;
        this.version = 0; // Initial version for optimistic locking
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    //Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Set<FormAnswer> getAnswers() {
        return answers;
    }

}

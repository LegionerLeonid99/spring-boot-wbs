package org.example.team6wbs.form.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Form-bindable DTO for a question. This is a regular class (not a record)
 * so Spring MVC can properly bind form data to it.
 */
public class QuestionFormDto {
    private Long id;
    private Long formId;
    private String text;
    private int orderIndex;
    private boolean required;
    private String type;
    private List<OptionFormDto> options = new ArrayList<>();

    public QuestionFormDto() {
    }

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

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public int getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(int orderIndex) {
        this.orderIndex = orderIndex;
    }

    public boolean isRequired() {
        return required;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<OptionFormDto> getOptions() {
        return options;
    }

    public void setOptions(List<OptionFormDto> options) {
        this.options = options;
    }

    /**
     * Convert to QuestionDto record for service layer.
     */
    public QuestionDto toQuestionDto() {
        List<OptionDto> optionDtos = null;
        if (options != null && !options.isEmpty()) {
            optionDtos = options.stream()
                    .map(o -> new OptionDto(o.getId(), o.getText(), o.getWeight()))
                    .toList();
        }
        return new QuestionDto(id, text, orderIndex, required, type, optionDtos);
    }
}


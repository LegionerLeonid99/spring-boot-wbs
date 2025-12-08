package org.example.team6wbs.form.dto;

/**
 * Form-bindable DTO for an option. This is a regular class (not a record)
 * so Spring MVC can properly bind form data to it.
 */
public class OptionFormDto {
    private Long id;
    private String text;
    private Long weight;

    public OptionFormDto() {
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

    public Long getWeight() {
        return weight;
    }

    public void setWeight(Long weight) {
        this.weight = weight;
    }
}


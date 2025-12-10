package org.example.team6wbs.form.dto;

/**
 * DTO for a question option with its weight value.
 */
public record OptionDto(
        Long id,
        String text,
        Long weight
) {
    public OptionDto(String text, Long weight) {
        this(null, text, weight);
    }

    // Getter methods for Thymeleaf compatibility
    public Long getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public Long getWeight() {
        return weight;
    }
}


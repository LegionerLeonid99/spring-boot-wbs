package org.example.team6wbs.form.dto;

import java.util.List;

// DTO for a question within a form
public record QuestionDto(
        Long id,
        String text,
        int orderIndex,
        boolean required,
        String type,
        List<OptionDto> options
) {}

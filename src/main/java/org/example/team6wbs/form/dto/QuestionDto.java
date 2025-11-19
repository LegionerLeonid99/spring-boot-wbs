package org.example.team6wbs.form.dto;

import java.util.List;

public record QuestionDto(
        Long id,
        String text,
        int orderIndex,
        boolean required,
        String type,
        List<String> options
) {}

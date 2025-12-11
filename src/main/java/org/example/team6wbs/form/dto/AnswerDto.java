package org.example.team6wbs.form.dto;

// DTO for an answer to a specific question in a form
public record AnswerDto(
        Long questionId,
        String value
) {}

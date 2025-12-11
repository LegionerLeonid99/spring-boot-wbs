package org.example.team6wbs.form.dto;

import java.util.List;

// DTO for a form response, including its answers
public record FormResponseDto(
        Long id,
        Long formId,
        String status,
        List<AnswerDto> answers
) {
    public FormResponseDto {
        if (status != null) {
            status = status.toUpperCase();
        }
    }
}

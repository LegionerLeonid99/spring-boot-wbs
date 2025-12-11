package org.example.team6wbs.form.dto;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FormResponseDtoTest {

    @Test
    void status_isUppercased_whenNotNull() {
        List<AnswerDto> answers = List.of(new AnswerDto(1L, "Yes"));
        FormResponseDto dto = new FormResponseDto(1L, 2L, "pending", answers);

        assertEquals("PENDING", dto.status());
        assertEquals(answers, dto.answers());
    }

    @Test
    void status_canBeNull_and_answers_canBeNull() {
        FormResponseDto dto = new FormResponseDto(3L, 4L, null, null);

        assertNull(dto.status());
        assertNull(dto.answers());
    }

    @Test
    void equals_andHashCode_work() {
        List<AnswerDto> answers = List.of(new AnswerDto(2L, "No"));
        FormResponseDto a = new FormResponseDto(5L, 6L, "DONE", answers);
        FormResponseDto b = new FormResponseDto(5L, 6L, "DONE", answers);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}

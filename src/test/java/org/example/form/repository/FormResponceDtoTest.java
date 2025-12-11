package org.example.form.repository;

import org.example.team6wbs.form.dto.AnswerDto;
import org.example.team6wbs.form.dto.FormResponseDto;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FormResponseDtoTest {

    @Test
    void constructor_setsAllFields() {
        List<AnswerDto> answers = List.of(
                new AnswerDto(1L, "Yes"),
                new AnswerDto(2L, "No")
        );

        FormResponseDto dto = new FormResponseDto(1L, 10L, "COMPLETED", answers);

        assertEquals(1L, dto.id());
        assertEquals(10L, dto.formId());
        assertEquals("COMPLETED", dto.status());
        assertEquals(2, dto.answers().size());
    }

    @Test
    void status_isConvertedToUppercase() {
        FormResponseDto dto = new FormResponseDto(1L, 10L, "pending", List.of());

        assertEquals("PENDING", dto.status());
    }

    @Test
    void status_canBeNull() {
        FormResponseDto dto = new FormResponseDto(1L, 10L, null, List.of());

        assertNull(dto.status());
    }

    @Test
    void answers_canBeEmptyList() {
        FormResponseDto dto = new FormResponseDto(1L, 10L, "DRAFT", List.of());

        assertTrue(dto.answers().isEmpty());
    }
}

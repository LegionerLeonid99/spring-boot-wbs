package org.example.team6wbs.form.dto;

import org.example.team6wbs.form.dto.AnswerDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AnswerDtoTest {

    @Test
    void constructor_setsAllFields() {
        AnswerDto dto = new AnswerDto(1L, "Yes");

        assertEquals(1L, dto.questionId());
        assertEquals("Yes", dto.value());
    }

    @Test
    void questionId_canBeNull() {
        AnswerDto dto = new AnswerDto(null, "Answer");

        assertNull(dto.questionId());
    }

    @Test
    void value_canBeNull() {
        AnswerDto dto = new AnswerDto(1L, null);

        assertNull(dto.value());
    }

    @Test
    void value_canBeEmpty() {
        AnswerDto dto = new AnswerDto(1L, "");

        assertEquals("", dto.value());
    }

    @Test
    void equals_returnsTrueForSameValues() {
        AnswerDto dto1 = new AnswerDto(1L, "Answer");
        AnswerDto dto2 = new AnswerDto(1L, "Answer");

        assertEquals(dto1, dto2);
    }

    @Test
    void equals_returnsFalseForDifferentValues() {
        AnswerDto dto1 = new AnswerDto(1L, "Answer1");
        AnswerDto dto2 = new AnswerDto(1L, "Answer2");

        assertNotEquals(dto1, dto2);
    }

    @Test
    void hashCode_isSameForEqualObjects() {
        AnswerDto dto1 = new AnswerDto(5L, "Test");
        AnswerDto dto2 = new AnswerDto(5L, "Test");

        assertEquals(dto1.hashCode(), dto2.hashCode());
    }
}

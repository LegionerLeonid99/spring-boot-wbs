package org.example.team6wbs.form.dto;

import org.example.team6wbs.form.dto.OptionDto;
import org.example.team6wbs.form.dto.QuestionDto;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuestionDtoTest {

    @Test
    void constructor_andGetters() {
        List<OptionDto> options = List.of(new OptionDto(1L, "Yes", 1L));
        QuestionDto dto = new QuestionDto(10L, "Q?", 0, true, "SINGLE", options);

        assertEquals(10L, dto.id());
        assertEquals("Q?", dto.text());
        assertEquals(0, dto.orderIndex());
        assertTrue(dto.required());
        assertEquals("SINGLE", dto.type());
        assertEquals(options, dto.options());
    }

    @Test
    void options_canBeNull() {
        QuestionDto dto = new QuestionDto(11L, "Opt?", 1, false, "TEXT", null);

        assertNull(dto.options());
    }

    @Test
    void equals_andHashCode_work() {
        List<OptionDto> opts = List.of(new OptionDto(3L, "No", 0L));
        QuestionDto a = new QuestionDto(5L, "X", 2, false, "TYPE", opts);
        QuestionDto b = new QuestionDto(5L, "X", 2, false, "TYPE", opts);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}

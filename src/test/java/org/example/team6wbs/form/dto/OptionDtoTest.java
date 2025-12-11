package org.example.team6wbs.form.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OptionDtoTest {

    @Test
    void constructor_withAllFields_setsValues() {
        OptionDto dto = new OptionDto(1L, "Choice A", 10L);

        assertEquals(1L, dto.id());
        assertEquals("Choice A", dto.text());
        assertEquals(10L, dto.weight());
    }

    @Test
    void constructor_withTextAndWeight_setsIdToNull() {
        OptionDto dto = new OptionDto("Choice B", 5L);

        assertNull(dto.id());
        assertEquals("Choice B", dto.text());
        assertEquals(5L, dto.weight());
    }

    @Test
    void equals_andHashCode_work() {
        OptionDto a = new OptionDto(2L, "X", 3L);
        OptionDto b = new OptionDto(2L, "X", 3L);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}


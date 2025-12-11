package org.example.team6wbs.form.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OptionFormDtoTest {

    @Test
    void gettersAndSetters_work() {
        OptionFormDto dto = new OptionFormDto();
        dto.setId(5L);
        dto.setText("Opt text");
        dto.setWeight(2L);

        assertEquals(5L, dto.getId());
        assertEquals("Opt text", dto.getText());
        assertEquals(2L, dto.getWeight());
    }

    @Test
    void defaultConstructor_setsNulls() {
        OptionFormDto dto = new OptionFormDto();
        assertNull(dto.getId());
        assertNull(dto.getText());
        assertNull(dto.getWeight());
    }
}

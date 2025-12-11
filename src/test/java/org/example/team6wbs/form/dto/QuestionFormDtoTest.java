package org.example.team6wbs.form.dto;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuestionFormDtoTest {

    @Test
    void gettersAndSetters_andToQuestionDto_work() {
        QuestionFormDto form = new QuestionFormDto();
        form.setId(7L);
        form.setFormId(100L);
        form.setText("What is your name?");
        form.setOrderIndex(1);
        form.setRequired(true);
        form.setType("TEXT");

        OptionFormDto opt = new OptionFormDto();
        opt.setId(2L);
        opt.setText("A");
        opt.setWeight(10L);
        form.setOptions(List.of(opt));

        assertEquals(7L, form.getId());
        assertEquals(100L, form.getFormId());
        assertEquals("What is your name?", form.getText());
        assertEquals(1, form.getOrderIndex());
        assertTrue(form.isRequired());
        assertEquals("TEXT", form.getType());
        assertNotNull(form.getOptions());
        assertEquals(1, form.getOptions().size());

        QuestionDto dto = form.toQuestionDto();
        assertEquals(7L, dto.id());
        assertEquals("What is your name?", dto.text());
        assertEquals(1, dto.orderIndex());
        assertTrue(dto.required());
        assertEquals("TEXT", dto.type());
        assertNotNull(dto.options());
        assertEquals(1, dto.options().size());

        OptionDto optionDto = dto.options().get(0);
        assertEquals(2L, optionDto.id());
        assertEquals("A", optionDto.text());
        assertEquals(10L, optionDto.weight());
    }

    @Test
    void toQuestionDto_handlesNullOrEmptyOptions() {
        QuestionFormDto form = new QuestionFormDto();
        form.setId(8L);
        form.setText("Q");
        form.setOrderIndex(0);
        form.setRequired(false);
        form.setType("RADIO");

        // when options is empty by default
        QuestionDto dto = form.toQuestionDto();
        assertEquals(8L, dto.id());
        assertEquals("Q", dto.text());
        assertEquals(0, dto.orderIndex());
        assertFalse(dto.required());
        assertEquals("RADIO", dto.type());
        assertNull(dto.options());

        // explicitly set null and convert
        form.setOptions(null);
        dto = form.toQuestionDto();
        assertNull(dto.options());
    }
}


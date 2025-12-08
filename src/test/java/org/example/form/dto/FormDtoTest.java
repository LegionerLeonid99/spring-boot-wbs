package org.example.form.dto;

import org.example.team6wbs.form.dto.FormDto;
import org.example.team6wbs.form.dto.OptionDto;
import org.example.team6wbs.form.dto.QuestionDto;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FormDtoTest {

    @Test
    void constructor_setsIdAndName() {
        FormDto dto = new FormDto(1L, "Test Form");

        assertEquals(1L, dto.getId());
        assertNull(dto.getQuestions());
    }

    @Test
    void constructorWithQuestions_setsAllFields() {
        List<QuestionDto> questions = List.of(
                new QuestionDto(1L, "Question 1", 0, true, "TEXT", List.of()),
                new QuestionDto(2L, "Question 2", 1, false, "CHOICE", List.of(
                        new OptionDto(1L, "Yes", 1L),
                        new OptionDto(2L, "No", 0L)
                ))
        );

        FormDto dto = new FormDto(1L, "Test Form", questions);

        assertEquals(1L, dto.getId());
        assertEquals(2, dto.getQuestions().size());
    }

    @Test
    void setQuestions_updatesQuestionsList() {
        FormDto dto = new FormDto(1L, "Test Form");
        List<QuestionDto> questions = List.of(
                new QuestionDto(1L, "New Question", 0, true, "TEXT", List.of())
        );

        dto.setQuestions(questions);

        assertEquals(1, dto.getQuestions().size());
        assertEquals("New Question", dto.getQuestions().get(0).text());
    }

    @Test
    void getQuestions_returnsNullWhenNotSet() {
        FormDto dto = new FormDto(5L, "Empty Form");

        assertNull(dto.getQuestions());
    }

    @Test
    void questions_canBeEmptyList() {
        FormDto dto = new FormDto(1L, "Form", List.of());

        assertTrue(dto.getQuestions().isEmpty());
    }
}

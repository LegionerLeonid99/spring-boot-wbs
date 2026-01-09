package org.example.team6wbs.form.repository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.example.team6wbs.form.model.FormAnswerOption;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

@ExtendWith(MockitoExtension.class)
class FormAnswerOptionRepositoryTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    private FormAnswerOptionRepository repository;

    @BeforeEach
    void setUp() {
        repository = new FormAnswerOptionRepositoryImpl(jdbcTemplate);
    }

    @Test
    void findByQuestionIdAndText_whenFound_returnsOption() {
        FormAnswerOption option = createOption(1L, 10L, "Yes", 5L);
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), eq(10L), eq("Yes")))
                .thenReturn(List.of(option));

        Optional<FormAnswerOption> result = repository.findByQuestionIdAndText(10L, "Yes");

        assertTrue(result.isPresent());
        assertEquals("Yes", result.get().getOptionText());
        assertEquals(5L, result.get().getWeight());
    }

    @Test
    void findByQuestionIdAndText_whenNotFound_returnsEmpty() {
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), eq(10L), eq("No")))
                .thenReturn(Collections.emptyList());

        Optional<FormAnswerOption> result = repository.findByQuestionIdAndText(10L, "No");

        assertTrue(result.isEmpty());
    }

    @Test
    void findByQuestionId_returnsAllOptionsForQuestion() {
        List<FormAnswerOption> options = List.of(
                createOption(1L, 10L, "Option A", 1L),
                createOption(2L, 10L, "Option B", 2L)
        );
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), eq(10L)))
                .thenReturn(options);

        List<FormAnswerOption> result = repository.findByQuestionId(10L);

        assertEquals(2, result.size());
    }

    @Test
    void findAll_returnsAllOptions() {
        List<FormAnswerOption> options = List.of(
                createOption(1L, 10L, "Option A", 1L),
                createOption(2L, 20L, "Option B", 2L)
        );
        when(jdbcTemplate.query(anyString(), any(RowMapper.class)))
                .thenReturn(options);

        List<FormAnswerOption> result = repository.findAll();

        assertEquals(2, result.size());
    }

    private FormAnswerOption createOption(Long id, Long questionId, String text, Long weight) {
        FormAnswerOption option = new FormAnswerOption();
        option.setId(id);
        option.setQuestionId(questionId);
        option.setOptionText(text);
        option.setWeight(weight);
        return option;
    }
}

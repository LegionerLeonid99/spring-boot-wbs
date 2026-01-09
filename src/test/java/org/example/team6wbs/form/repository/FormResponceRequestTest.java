package org.example.team6wbs.form.repository;

import org.example.team6wbs.form.dto.AnswerRequest;
import org.example.team6wbs.form.dto.FormResponseRequest;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FormResponseRequestTest {

    @Test
    void constructor_setsAllFields() {
        List<AnswerRequest> answers = List.of(createAnswerRequest(1L, "Yes"));

        FormResponseRequest request = new FormResponseRequest(10L, 5L, answers);

        assertEquals(10L, request.getFormId());
        assertEquals(5L, request.getPatientId());
        assertEquals(1, request.getAnswers().size());
    }

    @Test
    void defaultConstructor_createsEmptyRequest() {
        FormResponseRequest request = new FormResponseRequest();

        assertNull(request.getFormId());
        assertNull(request.getPatientId());
        assertNull(request.getAnswers());
    }

    @Test
    void settersAndGetters_workCorrectly() {
        FormResponseRequest request = new FormResponseRequest();

        request.setFormId(20L);
        request.setPatientId(15L);
        request.setAnswers(List.of(createAnswerRequest(1L, "Answer")));

        assertEquals(20L, request.getFormId());
        assertEquals(15L, request.getPatientId());
        assertEquals(1, request.getAnswers().size());
    }

    @Test
    void answers_canBeEmptyList() {
        FormResponseRequest request = new FormResponseRequest(1L, 2L, List.of());

        assertTrue(request.getAnswers().isEmpty());
    }

    private AnswerRequest createAnswerRequest(Long questionId, String text) {
        AnswerRequest answer = new AnswerRequest();
        answer.setQuestionId(questionId);
        answer.setAnswerText(text);
        return answer;
    }
}

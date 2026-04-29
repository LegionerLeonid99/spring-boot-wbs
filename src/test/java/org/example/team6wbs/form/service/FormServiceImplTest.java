package org.example.team6wbs.form.service;

import java.util.List;
import java.util.Optional;

import org.example.team6wbs.form.dto.AnswerRequest;
import org.example.team6wbs.form.dto.FormDto;
import org.example.team6wbs.form.dto.FormResponseDto;
import org.example.team6wbs.form.dto.FormResponseRequest;
import org.example.team6wbs.form.dto.QuestionDto;
import org.example.team6wbs.form.model.FormAnswer;
import org.example.team6wbs.form.model.FormResponse;
import org.example.team6wbs.form.repository.FormAnswerOptionRepository;
import org.example.team6wbs.form.repository.FormAnswerRepository;
import org.example.team6wbs.form.repository.FormRepository;
import org.example.team6wbs.form.repository.QuestionRepository;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class FormServiceImplTest {

    @Mock
    private FormRepository formRepository;

    @Mock
    private FormAnswerRepository formAnswerRepository;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private FormAnswerOptionRepository formAnswerOptionRepository;

    private FormServiceImpl formService;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper();
        formService = new FormServiceImpl(formRepository, formAnswerRepository, questionRepository, objectMapper, formAnswerOptionRepository);
    }

    @Test
    void draftFormResponse_createsNewDraft_whenNoDraftExists() {
        when(formRepository.findFirstByPatientIdAndStatusOrderByUpdatedAtDesc(1L, "DRAFT"))
                .thenReturn(Optional.empty());
        when(formRepository.save(any(FormResponse.class))).thenAnswer(inv -> inv.getArgument(0));

        FormResponseRequest request = new FormResponseRequest(10L, 1L, List.of());
        formService.draftFormResponse(request);

        ArgumentCaptor<FormResponse> captor = ArgumentCaptor.forClass(FormResponse.class);
        verify(formRepository).save(captor.capture());
        assertEquals(10L, captor.getValue().getFormId());
        assertEquals(1L, captor.getValue().getPatientId());
        assertEquals("DRAFT", captor.getValue().getStatus());
    }

    @Test
    void draftFormResponse_updatesExistingDraft_whenDraftExists() {
        FormResponse existingDraft = createFormResponse(1L, 5L, 1L, "DRAFT");
        when(formRepository.findFirstByPatientIdAndStatusOrderByUpdatedAtDesc(1L, "DRAFT"))
                .thenReturn(Optional.of(existingDraft));
        when(formRepository.save(any(FormResponse.class))).thenAnswer(inv -> inv.getArgument(0));

        FormResponseRequest request = new FormResponseRequest(10L, 1L, List.of());
        formService.draftFormResponse(request);

        verify(formRepository).save(existingDraft);
        assertEquals(10L, existingDraft.getFormId());
    }

    @Test
    void loadDraft_returnsDraft_whenFound() {
        FormResponse draft = createFormResponse(1L, 10L, 5L, "DRAFT");
        when(formRepository.findFirstByPatientIdAndStatusOrderByUpdatedAtDesc(5L, "DRAFT"))
                .thenReturn(Optional.of(draft));

        FormResponse result = formService.loadDraft(5L, "DRAFT");

        assertEquals(1L, result.getId());
        assertEquals("DRAFT", result.getStatus());
    }

    @Test
    void loadDraft_throwsException_whenNotFound() {
        when(formRepository.findFirstByPatientIdAndStatusOrderByUpdatedAtDesc(5L, "DRAFT"))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> formService.loadDraft(5L, "DRAFT"));
    }

    @Test
    void loadAnswer_throwsException_whenNotFound() {
        when(formAnswerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> formService.loadAnswer(1L));
    }

    @Test
    void submitFormWithAnswers_savesResponseAndAnswers() {
        FormResponseRequest request = new FormResponseRequest(10L, 5L, List.of(
                createAnswerRequest(1L, "Answer 1"),
                createAnswerRequest(2L, "Answer 2")
        ));
        FormResponse savedResponse = createFormResponse(100L, 10L, 5L, "SUBMITTED");
        when(formRepository.save(any(FormResponse.class))).thenReturn(savedResponse);

        formService.submitFormWithAnswers(request);

        verify(formRepository).save(any(FormResponse.class));
        verify(formAnswerRepository, times(2)).save(any(FormAnswer.class));
    }

    @Test
    void draftFormResponse_withRequest_returnsDto() {
        FormResponseRequest request = new FormResponseRequest(10L, 5L, List.of());
        FormResponse draft = createFormResponse(1L, 10L, 5L, "DRAFT");
        when(formRepository.findFirstByPatientIdAndStatusOrderByUpdatedAtDesc(5L, "DRAFT"))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(draft));
        when(formRepository.save(any(FormResponse.class))).thenAnswer(inv -> inv.getArgument(0));

        FormResponseDto result = formService.draftFormResponse(request);

        assertEquals(1L, result.id());
        assertEquals(10L, result.formId());
        assertEquals("DRAFT", result.status());
    }




    @Test
    void submitFormResponse_throwsException_forInvalidQuestionId() {
        FormResponse response = createFormResponse(1L, 10L, 5L, "DRAFT");

        when(formRepository.findById(1L)).thenReturn(Optional.of(response));
        when(questionRepository.findByFormIdOrderByOrderIndexAsc(10L)).thenReturn(List.of());

        FormResponseRequest request = new FormResponseRequest(10L, 5L, List.of(
                createAnswerRequest(999L, "Answer")
        ));

        assertThrows(RuntimeException.class, () -> formService.submitFormResponse(1L, request));
    }


    @Test
    void getForm_returnsFormDto() {
        FormDto result = formService.getForm(10L);

        assertEquals(10L, result.getId());
        assertNotNull(result);
    }

    @Test
    void saveAnswer_savesFormAnswer() {
        formService.saveAnswer(1L, 10L, "Test Answer");

        verify(formAnswerRepository).save(any(FormAnswer.class));
    }

    @Test
    void getFormResponseById_returnsResponse_whenFound() {
        FormResponse response = createFormResponse(1L, 10L, 5L, "SUBMITTED");
        when(formRepository.findById(1L)).thenReturn(Optional.of(response));

        FormResponse result = formService.getFormResponseById(1L);

        assertEquals(1L, result.getId());
    }

    @Test
    void getFormResponseById_throwsException_whenNotFound() {
        when(formRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> formService.getFormResponseById(1L));
    }

    @Test
    void deleteAnswersForFormResponse_deletesAnswers() {
        formService.deleteAnswersForFormResponse(1L);

        verify(formAnswerRepository).deleteByFormResponseId(1L);
    }

    @Test
    void getQuestionsByFormId_returnsQuestions() {
        List<QuestionDto> questions = formService.getQuestionsByFormId(10L);

        assertNotNull(questions);
    }

    private FormResponse createFormResponse(Long id, Long formId, Long patientId, String status) {
        FormResponse response = new FormResponse(formId, patientId, status);
        response.setId(id);
        return response;
    }


    private AnswerRequest createAnswerRequest(Long questionId, String answerText) {
        AnswerRequest request = new AnswerRequest();
        request.setQuestionId(questionId);
        request.setAnswerText(answerText);
        return request;
    }

}

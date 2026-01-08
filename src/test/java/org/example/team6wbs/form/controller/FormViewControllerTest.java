package org.example.team6wbs.form.controller;

import org.example.team6wbs.form.dto.FormDto;
import org.example.team6wbs.form.dto.FormResponseDto;
import org.example.team6wbs.form.dto.FormResponseRequest;
import org.example.team6wbs.form.dto.QuestionDto;
import org.example.team6wbs.form.model.FormResponse;
import org.example.team6wbs.form.repository.FormAnswerOptionRepository;
import org.example.team6wbs.form.service.FormService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = FormViewController.class)
public class FormViewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FormService formService;

    @MockitoBean
    private FormAnswerOptionRepository formAnswerOptionRepository;

    @Test
    void showForm_ShouldReturnFormView() throws Exception {
        Long formId = 1L;
        FormDto formDto = new FormDto(formId, "Test Form", new ArrayList<>());
        List<QuestionDto> questions = List.of(
                new QuestionDto(1L, "Question 1", 0, false, "TEXT", new ArrayList<>())
        );

        given(formService.getForm(formId)).willReturn(formDto);
        given(formService.getQuestionsByFormId(formId)).willReturn(questions);

        mockMvc.perform(get("/forms/{id}", formId)
                        .with(user("tester").roles("STAFF")))
                .andExpect(status().isOk())
                .andExpect(view().name("form/form-view"))
                .andExpect(model().attributeExists("form"))
                .andExpect(model().attributeExists("formResponseRequest"));
    }

    @Test
    void editDraft_ShouldReturnFormViewWithDraft() throws Exception {
        Long formId = 1L;
        Long draftId = 10L;
        FormDto formDto = new FormDto(formId, "Test Form", new ArrayList<>());
        List<QuestionDto> questions = List.of(
                new QuestionDto(1L, "Question 1", 0, false, "TEXT", new ArrayList<>())
        );
        FormResponse draftResponse = new FormResponse(formId, 100L, "DRAFT");
        draftResponse.setId(draftId);

        given(formService.getForm(formId)).willReturn(formDto);
        given(formService.getQuestionsByFormId(formId)).willReturn(questions);
        given(formService.getFormResponseById(draftId)).willReturn(draftResponse);

        mockMvc.perform(get("/forms/{formId}/edit", formId)
                        .param("draftId", draftId.toString())
                        .with(user("tester").roles("STAFF")))
                .andExpect(status().isOk())
                .andExpect(view().name("form/form-view"))
                .andExpect(model().attributeExists("form"))
                .andExpect(model().attributeExists("formResponseRequest"));
    }

    @Test
    void confirmation_ShouldReturnConfirmationView() throws Exception {
        mockMvc.perform(get("/confirmation")
                        .with(user("tester").roles("STAFF")))
                .andExpect(status().isOk())
                .andExpect(view().name("form/confirmation"));
    }

    @Test
    void submit_ShouldReturnConfirmationView() throws Exception {
        Long formId = 1L;
        FormDto formDto = new FormDto(formId, "Test Form", new ArrayList<>());
        List<QuestionDto> questions = List.of(
                new QuestionDto(1L, "Question 1", 0, false, "TEXT", new ArrayList<>())
        );

        FormResponseDto draftResponse = new FormResponseDto(100L, formId, "DRAFT", new ArrayList<>());

        given(formService.getForm(formId)).willReturn(formDto);
        given(formService.getQuestionsByFormId(formId)).willReturn(questions);
        given(formService.draftFormResponse(any(FormResponseRequest.class))).willReturn(draftResponse);

        mockMvc.perform(post("/forms/{formId}/submit", formId)
                        .with(user("tester").roles("STAFF"))
                        .with(csrf())
                        .param("action", "submit")
                        .param("formId", formId.toString())
                        .param("patientId", "12345")
                        .param("answers[0].questionId", "1")
                        .param("answers[0].answerText", "Sample answer"))
                .andExpect(status().is3xxRedirection());
    }
}
package org.example.team6wbs.form.controller;

import java.util.ArrayList;
import java.util.List;

import org.example.team6wbs.Team6WbsApplication;
import org.example.team6wbs.form.dto.FormResponseDto;
import org.example.team6wbs.form.dto.FormResponseRequest;
import org.example.team6wbs.form.model.FormAnswer;
import org.example.team6wbs.form.model.FormResponse;
import org.example.team6wbs.form.service.FormService;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;


@WebMvcTest(controllers = FormRESTController.class)
@ContextConfiguration(classes = {Team6WbsApplication.class, FormRESTController.class})
public class FormRESTControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FormService formService;

    @Autowired
    private ObjectMapper objectMapper;



    @Test
    void  createDraft_ShouldReturnCreatedAndDto() throws Exception {
        Long formId = 1L;
        FormResponseRequest responseRequest = new FormResponseRequest(formId, 100L, new ArrayList<>());

        FormResponseDto expectedResponse = new FormResponseDto(10L, formId, "DRAFT", List.of());

        given(formService.draftFormResponse(any(FormResponseRequest.class))).willReturn(expectedResponse);

        mockMvc.perform(post("/forms/{formId}/responses/draft", formId)
                        .with(user("tester").roles("STAFF"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(responseRequest)))
                        .andExpect(status().isCreated())
                        .andExpect(content().json(objectMapper.writeValueAsString(expectedResponse)));
    }
    
    @Test
    void submit_ShouldReturnOkAndDto() throws Exception {
        Long responseId = 10L;
        FormResponseRequest updates = new FormResponseRequest(1L, 100L, new ArrayList<>());

        FormResponseDto expectedResponse = new FormResponseDto(responseId, 1L, "SUBMITTED", List.of());

        given(formService.submitFormResponse(any(Long.class), any(FormResponseRequest.class))).willReturn(expectedResponse);

        mockMvc.perform(put("/forms/responses/{id}/submit", responseId)
                        .with(user("tester").roles("STAFF"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updates)))
                        .andExpect(status().isOk())
                        .andExpect(content().json(objectMapper.writeValueAsString(expectedResponse)));
    }
    
    @Test
    void getDraft_ShouldReturnOkAndDraft() throws Exception {
        Long patientId = 100L;
        // service.loadDraft returns a FormResponse (model), so create the model instance
        FormResponse expectedDraftEntity = new FormResponse(1L, patientId, "DRAFT");
        expectedDraftEntity.setId(10L);

        given(formService.loadDraft(patientId, "DRAFT")).willReturn(expectedDraftEntity);

        mockMvc.perform(get("/forms/responses/draft")
                        .with(user("tester").roles("STAFF"))
                        .param("patientId", patientId.toString()))
                        .andExpect(status().isOk())
                        .andExpect(content().json(objectMapper.writeValueAsString(expectedDraftEntity)));
    }

    @Test
    void getAnswer_ShouldReturnOkAndAnswer() throws Exception {
        Long answerId = 5L;
        FormAnswer expectedAnswer = new FormAnswer();
        expectedAnswer.setId(answerId);
        expectedAnswer.setQuestionId(1L);

        given(formService.loadAnswer(answerId)).willReturn(expectedAnswer);

        mockMvc.perform(get("/forms/answers/{answerId}", answerId)
                        .with(user("tester").roles("STAFF")))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(expectedAnswer)));
    }


    @Test
    void handleRuntimeException_ShouldReturnBadRequest() throws Exception {
        Long formId = 1L;
        String errorMessage = "Form not found";

        given(formService.getQuestionsByFormId(formId))
                .willThrow(new RuntimeException(errorMessage));

        mockMvc.perform(get("/forms/{formId}/questions", formId)
                        .with(user("tester").roles("STAFF")))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(errorMessage));
    }



}

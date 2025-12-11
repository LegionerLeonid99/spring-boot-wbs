package org.example.team6wbs.form.controller;

import org.example.team6wbs.Team6WbsApplication;
import org.example.team6wbs.form.controller.FormEditorController;
import org.example.team6wbs.form.dto.QuestionDto;
import org.example.team6wbs.form.service.FormService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.ArrayList;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = FormEditorController.class)
@ContextConfiguration(classes = {Team6WbsApplication.class, FormEditorController.class})
public class FormEditorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FormService formService;

    @Test
    void editForm_ShouldReturnEditorView() throws Exception {
        Long formId = 1L;
        List<QuestionDto> questions = List.of(
                new QuestionDto(1L, "Question 1", 0, false, "TEXT", new ArrayList<>())
        );

        given(formService.getQuestionsByFormId(formId)).willReturn(questions);

        mockMvc.perform(get("/admin/forms/{formId}/edit", formId))
                .andExpect(status().isOk())
                .andExpect(view().name("form/form-editor"))
                .andExpect(model().attributeExists("formId"))
                .andExpect(model().attributeExists("questions"));
    }

    @Test
    void addQuestion_ShouldRedirectBackWithFlash() throws Exception {
        Long formId = 2L;

        mockMvc.perform(get("/admin/forms/{formId}/questions/add", formId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/forms/" + formId + "/edit"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    void deleteQuestion_ShouldRedirectBackWithFlash() throws Exception {
        Long formId = 3L;
        Long questionId = 10L;

        mockMvc.perform(get("/admin/forms/{formId}/questions/{questionId}/delete", formId, questionId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/forms/" + formId + "/edit"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    void preview_ShouldReturnPreviewView() throws Exception {
        Long formId = 4L;
        List<QuestionDto> questions = List.of(
                new QuestionDto(2L, "Q", 0, true, "TEXT", new ArrayList<>())
        );

        given(formService.getQuestionsByFormId(formId)).willReturn(questions);

        mockMvc.perform(get("/admin/forms/{formId}/preview", formId))
                .andExpect(status().isOk())
                .andExpect(view().name("form/form-preview"))
                .andExpect(model().attributeExists("formId"))
                .andExpect(model().attributeExists("questions"));
    }

    @Test
    void addOption_PostShouldRedirectWithFlash() throws Exception {
        Long formId = 5L;
        Long questionId = 20L;

        mockMvc.perform(post("/admin/forms/{formId}/questions/{questionId}/options/add", formId, questionId)
                        .param("optionText", "New Option")
                        .param("weight", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/forms/" + formId + "/edit"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    void deleteOption_PostShouldRedirectWithFlash() throws Exception {
        Long formId = 6L;
        Long optionId = 30L;

        mockMvc.perform(post("/admin/forms/{formId}/questions/{questionId}/options/{optionId}/delete", formId, 0L, optionId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/forms/" + formId + "/edit"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    void updateOptionWeight_PostShouldRedirectWithFlash() throws Exception {
        Long formId = 7L;
        Long optionId = 40L;

        mockMvc.perform(post("/admin/forms/{formId}/questions/{questionId}/options/{optionId}/update-weight", formId, 0L, optionId)
                        .param("weight", "5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/forms/" + formId + "/edit"))
                .andExpect(flash().attributeExists("successMessage"));
    }
}

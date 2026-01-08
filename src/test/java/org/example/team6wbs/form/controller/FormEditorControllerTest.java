package org.example.team6wbs.form.controller;

import org.example.team6wbs.form.dto.QuestionDto;
import org.example.team6wbs.form.service.FormService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.ArrayList;

import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = FormEditorController.class)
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

        mockMvc.perform(get("/admin/forms/{formId}/edit", formId)
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("form/form-editor"))
                .andExpect(model().attributeExists("formId"))
                .andExpect(model().attributeExists("questions"));
    }

    @Test
    void addQuestion_ShouldRedirectBackWithFlash() throws Exception {
        Long formId = 2L;

        mockMvc.perform(get("/admin/forms/{formId}/questions/add", formId)
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/forms/" + formId + "/edit"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    void deleteQuestion_ShouldRedirectBackWithFlash() throws Exception {
        Long formId = 3L;
        Long questionId = 10L;

        mockMvc.perform(get("/admin/forms/{formId}/questions/{questionId}/delete", formId, questionId)
                        .with(user("admin").roles("ADMIN")))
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

        mockMvc.perform(get("/admin/forms/{formId}/preview", formId)
                        .with(user("admin").roles("ADMIN")))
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
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("optionText", "Option 1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/forms/" + formId + "/edit"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    void deleteOption_PostShouldRedirectWithFlash() throws Exception {
        Long formId = 6L;
        Long questionId = 22L;
        Long optionId = 30L;

        mockMvc.perform(post("/admin/forms/{formId}/questions/{questionId}/options/{optionId}/delete", formId, questionId, optionId)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/forms/" + formId + "/edit"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    void updateOptionWeight_PostShouldRedirectWithFlash() throws Exception {
        Long formId = 7L;
        Long questionId = 23L;
        Long optionId = 40L;

        mockMvc.perform(post("/admin/forms/{formId}/questions/{questionId}/options/{optionId}/update-weight", formId, questionId, optionId)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("weight", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/forms/" + formId + "/edit"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    void saveForm_PostShouldRedirectWithFlash() throws Exception {
        Long formId = 8L;

        mockMvc.perform(post("/admin/forms/{formId}/save", formId)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("title", "New Title"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/forms/" + formId + "/edit"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    void deleteForm_PostShouldReturnNotFound() throws Exception {
        Long formId = 9L;

        // This endpoint doesn't exist in the controller
        mockMvc.perform(post("/admin/forms/{formId}/delete", formId)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void createQuestion_PostShouldReturnNotFound() throws Exception {
        Long formId = 10L;

        // This endpoint doesn't exist in the controller - questions are added via GET /{formId}/questions/add
        mockMvc.perform(post("/admin/forms/{formId}/questions", formId)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("text", "New Question")
                        .param("type", "TEXT"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateQuestion_PostShouldReturnNotFound() throws Exception {
        Long formId = 11L;
        Long questionId = 21L;

        // This endpoint doesn't exist in the controller
        mockMvc.perform(post("/admin/forms/{formId}/questions/{questionId}", formId, questionId)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("text", "Updated Question")
                        .param("type", "TEXT"))
                .andExpect(status().isNotFound());
    }
}

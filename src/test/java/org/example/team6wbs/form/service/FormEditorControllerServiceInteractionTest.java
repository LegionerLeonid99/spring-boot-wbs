package org.example.team6wbs.form.service;

import org.example.team6wbs.form.controller.FormEditorController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = FormEditorController.class)
public class FormEditorControllerServiceInteractionTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FormService formService;

    @Test
    void addQuestion_WithType_callsServiceAndRedirects() throws Exception {
        Long formId = 11L;
        mockMvc.perform(get("/admin/forms/{formId}/questions/add", formId)
                        .with(user("admin").roles("ADMIN"))
                        .param("type", "RADIO"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/forms/" + formId + "/edit"))
                .andExpect(flash().attributeExists("successMessage"));

        verify(formService).addQuestion(formId, "RADIO");
    }

    @Test
    void deleteQuestion_callsServiceAndRedirects() throws Exception {
        Long formId = 12L;
        Long questionId = 99L;

        mockMvc.perform(get("/admin/forms/{formId}/questions/{questionId}/delete", formId, questionId)
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/forms/" + formId + "/edit"))
                .andExpect(flash().attributeExists("successMessage"));

        verify(formService).deleteQuestion(questionId);
    }

    @Test
    void addOption_Post_callsServiceAndRedirects() throws Exception {
        Long formId = 13L;
        Long questionId = 21L;

        mockMvc.perform(post("/admin/forms/{formId}/questions/{questionId}/options/add", formId, questionId)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("optionText", "New Option")
                        .param("weight", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/forms/" + formId + "/edit"))
                .andExpect(flash().attributeExists("successMessage"));

        verify(formService).addOptionToQuestion(questionId, "New Option", 1L);
    }

    @Test
    void deleteOption_Post_callsServiceAndRedirects() throws Exception {
        Long formId = 14L;
        Long questionId = 0L; // path contains questionId but controller ignores it
        Long optionId = 31L;

        mockMvc.perform(post("/admin/forms/{formId}/questions/{questionId}/options/{optionId}/delete", formId, questionId, optionId)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/forms/" + formId + "/edit"))
                .andExpect(flash().attributeExists("successMessage"));

        verify(formService).deleteOption(optionId);
    }

    @Test
    void updateOptionWeight_Post_callsServiceAndRedirects() throws Exception {
        Long formId = 15L;
        Long questionId = 0L; // path contains questionId but controller ignores it
        Long optionId = 41L;

        mockMvc.perform(post("/admin/forms/{formId}/questions/{questionId}/options/{optionId}/update-weight", formId, questionId, optionId)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("weight", "5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/forms/" + formId + "/edit"))
                .andExpect(flash().attributeExists("successMessage"));

        verify(formService).updateOptionWeight(optionId, 5L);
    }
}

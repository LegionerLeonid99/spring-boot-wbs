package org.example.team6wbs.form.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Form wrapper DTO for binding form editor data from HTML forms.
 * Spring MVC can properly bind nested lists using this wrapper class.
 */
public class FormEditorForm {
    private List<QuestionFormDto> questions = new ArrayList<>();

    public FormEditorForm() {
    }

    public List<QuestionFormDto> getQuestions() {
        return questions;
    }

    public void setQuestions(List<QuestionFormDto> questions) {
        this.questions = questions;
    }
}


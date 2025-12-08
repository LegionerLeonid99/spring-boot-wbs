package org.example.team6wbs.form.service;

import org.example.team6wbs.form.dto.FormDto;
import org.example.team6wbs.form.dto.FormResponseDto;
import org.example.team6wbs.form.dto.FormResponseRequest; // Assuming this is the DTO class
import org.example.team6wbs.form.dto.QuestionDto;
import org.example.team6wbs.form.model.FormAnswer;
import org.example.team6wbs.form.model.FormAnswerOption;
import org.example.team6wbs.form.model.FormResponse;

import java.util.List;


public interface FormService {

    void draftFormResponse(Long formId, Long patientId);

    public FormResponse loadDraft(Long patientId, String status);

    // Load from view from answerId
    public FormAnswer loadAnswer(Long answerId);

    //method to submit form with answers
    public void submitFormWithAnswers(FormResponseRequest request);

    //DTO Methods for controller
    FormResponseDto draftFormResponse(FormResponseRequest request);

    FormResponseDto submitFormResponse(Long id, FormResponseRequest updates);

    void saveAnswer(Long formResponseId, Long questionId, String answerText);

    List<QuestionDto> getQuestionsByFormId(Long formId);

    FormDto getForm(Long formId);

    // Load a form response (draft or submitted) by id for editing/viewing
    FormResponse getFormResponseById(Long id);

    // New: delete all answers for a specific formResponse
    void deleteAnswersForFormResponse(Long formResponseId);

    // Question management methods
    void updateQuestions(Long formId, List<QuestionDto> questions);
    void addQuestion(Long formId, String type);
    void deleteQuestion(Long questionId);
    void addOptionToQuestion(Long questionId, String optionText, Long weight);
    void deleteOption(Long optionId);
    void updateOptionWeight(Long optionId, Long weight);
}


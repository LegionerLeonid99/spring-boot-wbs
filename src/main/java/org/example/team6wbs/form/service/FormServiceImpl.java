package org.example.team6wbs.form.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.team6wbs.form.dto.*;
import org.example.team6wbs.form.model.Question;
import org.example.team6wbs.form.model.FormAnswer;
import org.example.team6wbs.form.model.FormResponse;
import org.example.team6wbs.form.repository.QuestionRepository;
import org.example.team6wbs.form.repository.FormAnswerRepository;
import org.example.team6wbs.form.repository.FormRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service implementation for handling form responses, including drafting, submitting,
 * and validating form answers against questions.
 */
@Service
public class FormServiceImpl implements FormService {

    private final FormRepository formRepository;
    private final FormAnswerRepository formAnswerRepository;
    private final QuestionRepository questionRepository;
    private final ObjectMapper objectMapper;

    /**
     * Constructor for dependency injection of repositories.
     */
    public FormServiceImpl(FormRepository formRepository, FormAnswerRepository formAnswerRepository,
                          QuestionRepository questionRepository, ObjectMapper objectMapper) {
        this.formRepository = formRepository;
        this.formAnswerRepository = formAnswerRepository;
        this.questionRepository = questionRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Creates or updates a draft form response for a given form and patient.
     */
    @Override
    public void draftFormResponse(Long formId, Long patientId) {
        // If a draft already exists for the patient, update its timestamp and formId instead of inserting a new one
        var existing = formRepository.findFirstByPatientIdAndStatusOrderByUpdatedAtDesc(patientId, FormResponse.FormStatus.DRAFT.name());
        if (existing.isPresent()) {
            FormResponse draft = existing.get();
            draft.setFormId(formId);
            draft.setUpdatedAt(java.time.LocalDateTime.now());
            formRepository.save(draft);
            return;
        }

        FormResponse draft = new FormResponse(formId, patientId, FormResponse.FormStatus.DRAFT.name());
        formRepository.save(draft);
    }

    /**
     * Loads a draft form response for a patient by status.
     */
    @Override
    public FormResponse loadDraft(Long patientId, String status) {
        return formRepository.findFirstByPatientIdAndStatusOrderByUpdatedAtDesc(patientId, status)
                .orElseThrow(() -> new RuntimeException("No draft found for patient: " + patientId));
    }

    /**
     * Loads a form answer by its ID.
     */
    @Override
    public FormAnswer loadAnswer(Long answerId) {
        return formAnswerRepository.findById(answerId)
                .orElseThrow(() -> new RuntimeException("Form answer not found: " + answerId));
    }

    /**
     * Submits a form with answers, creating a new submitted response.
     */
    @Override
    public void submitFormWithAnswers(FormResponseRequest request) {
        FormResponse response = new FormResponse(request.getFormId(), request.getPatientId(), FormResponse.FormStatus.SUBMITTED.name());
        response.setUpdatedAt(java.time.LocalDateTime.now());
        FormResponse savedResponse = formRepository.save(response);
        for (AnswerRequest answerRequest : request.getAnswers()) {
            FormAnswer answer = new FormAnswer(savedResponse.getId(), answerRequest.getQuestionId(), answerRequest.getAnswerText());
            formAnswerRepository.save(answer);
        }
    }

    /**
     * Creates a draft form response and returns it as a DTO.
     */
    @Override
    public FormResponseDto draftFormResponse(FormResponseRequest request) {
        draftFormResponse(request.getFormId(), request.getPatientId());
        FormResponse draft = loadDraft(request.getPatientId(), FormResponse.FormStatus.DRAFT.name());
        return new FormResponseDto(draft.getId(), draft.getFormId(), draft.getStatus(), List.of());
    }

    /**
     * Submits an existing form response by ID, validates answers against questions,
     * updates the status, and returns the response as a DTO.
     */
    @Override
    public FormResponseDto submitFormResponse(Long id, FormResponseRequest updates) {
        FormResponse response = formRepository.findById(id).orElseThrow(() -> new RuntimeException("Form response not found: " + id));

        // Fetch questions for validation
        List<Question> questions = questionRepository.findByFormIdOrderByOrderIndexAsc(response.getFormId());
        Map<Long, Question> questionMap = questions.stream().collect(Collectors.toMap(Question::getId, q -> q));

        // Validate answers: check required fields and basic type matching
        for (AnswerRequest answerRequest : updates.getAnswers()) {
            Question question = questionMap.get(answerRequest.getQuestionId());
            if (question == null) {
                throw new RuntimeException("Invalid question ID: " + answerRequest.getQuestionId());
            }
            // Enforce required fields only when question.required == true
            if (question.isRequired() && (answerRequest.getAnswerText() == null || answerRequest.getAnswerText().trim().isEmpty())) {
                throw new RuntimeException("Required answer missing for question: " + question.getText());
            }

            // Phone number validation for text fields containing "phone" — only validate when a value was provided
            if (question.getType() == Question.QuestionType.TEXT &&
                question.getText().toLowerCase().contains("phone") &&
                answerRequest.getAnswerText() != null &&
                !answerRequest.getAnswerText().trim().isEmpty()) {

                String phoneNumber = answerRequest.getAnswerText().replaceAll("\\s+", "");
                // UK phone number format: 07XXX XXXXXX or +44 7XXX XXXXXX
                if (!phoneNumber.matches("^(\\+44\\(?0?7\\d{3}\\)?|\\(?07\\d{3}\\)?)\\d{6}$")) {
                    throw new RuntimeException("Invalid phone number format for question: " + question.getText() +
                        ". Please use UK format like 07123 456789 or +44 7123 456789");
                }
            }

            // Basic type validation: only enforce presence for non-TEXT types when required
            switch (question.getType()) {
                case TEXT -> {
                    // Any string allowed; empty allowed when optional
                }
                case MULTIPLE_CHOICE, CHECKBOX, RADIO_BUTTON -> {
                    if (question.isRequired() && (answerRequest.getAnswerText() == null || answerRequest.getAnswerText().trim().isEmpty())) {
                        throw new RuntimeException("Answer required for type " + question.getType() + " in question: " + question.getId());
                    }
                    // Add option validation if options are available in future
                }
            }
        }


        // Update response status and save
        response.setStatus(FormResponse.FormStatus.SUBMITTED.name());
        response.setUpdatedAt(java.time.LocalDateTime.now());
        formRepository.save(response);

        // Save answers — skip empty/blank answers for optional questions
        for (AnswerRequest answerRequest : updates.getAnswers()) {
            if (answerRequest.getAnswerText() == null || answerRequest.getAnswerText().trim().isEmpty()) {
                continue; // skip saving empty answers
            }
            FormAnswer answer = new FormAnswer(response.getId(), answerRequest.getQuestionId(), answerRequest.getAnswerText());
            formAnswerRepository.save(answer);
        }

        // Map answers to DTOs (only non-empty answers)
        List<AnswerDto> answers = updates.getAnswers().stream()
                .filter(a -> a.getAnswerText() != null && !a.getAnswerText().trim().isEmpty())
                .map(a -> new AnswerDto(a.getQuestionId(), a.getAnswerText()))
                .toList();
        return new FormResponseDto(response.getId(), response.getFormId(), response.getStatus(), answers);
    }

    /**
     * Retrieves questions for a given form ID as DTOs.
     */
    @Override
    public List<QuestionDto> getQuestionsByFormId(Long formId) {
        List<Question> questions = questionRepository.findByFormIdOrderByOrderIndexAsc(formId);
        return questions.stream()
                .map(q -> {
                    List<String> options = null;
                    if (q.getOptions() != null && !q.getOptions().trim().isEmpty()) {
                        try {
                            // Parse JSON array string to List<String>
                            options = objectMapper.readValue(q.getOptions(), new TypeReference<List<String>>() {});
                        } catch (Exception e) {
                            // Log error and continue with null options
                            System.err.println("Error parsing options for question " + q.getId() + ": " + e.getMessage());
                        }
                    }
                    return new QuestionDto(q.getId(), q.getText(), q.getOrderIndex(), q.isRequired(), q.getType().name(), options);
                })
                .toList();
    }

    /**
     * Retrieves form details by form ID as a DTO.
     */
    @Override
    public FormDto getForm(Long formId) {
        // Example implementation: Fetch form details and map to DTO
        return new FormDto(formId, "Sample Form Name");
    }

    /**
     * Saves a single answer to a form response (used for drafts).
     */
    @Override
    public void saveAnswer(Long formResponseId, Long questionId, String answerText) {
        FormAnswer answer = new FormAnswer(formResponseId, questionId, answerText);
        formAnswerRepository.save(answer);
    }

    @Override
    public FormResponse getFormResponseById(Long id) {
        return formRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Form response not found: " + id));
    }

    /**
     * Deletes all answers associated with a given form response id.
     */
    @Override
    public void deleteAnswersForFormResponse(Long formResponseId) {
        formAnswerRepository.deleteByFormResponseId(formResponseId);
    }

}

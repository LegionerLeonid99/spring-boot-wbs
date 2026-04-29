package org.example.team6wbs.form.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.team6wbs.form.dto.*;
import org.example.team6wbs.form.model.FormAnswerOption;
import org.example.team6wbs.form.model.Question;
import org.example.team6wbs.form.model.FormAnswer;
import org.example.team6wbs.form.model.FormResponse;
import org.example.team6wbs.form.repository.FormAnswerOptionRepository;
import org.example.team6wbs.form.repository.QuestionRepository;
import org.example.team6wbs.form.repository.FormAnswerRepository;
import org.example.team6wbs.form.repository.FormRepository;
import org.springframework.stereotype.Service;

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
    private final FormAnswerOptionRepository formAnswerOptionRepository;

    /**
     * Constructor for dependency injection of repositories.
     */
    public FormServiceImpl(FormRepository formRepository, FormAnswerRepository formAnswerRepository,
                           QuestionRepository questionRepository, ObjectMapper objectMapper,
                           FormAnswerOptionRepository formAnswerOptionRepository) {
        this.formRepository = formRepository;
        this.formAnswerRepository = formAnswerRepository;
        this.questionRepository = questionRepository;
        this.objectMapper = objectMapper;
        this.formAnswerOptionRepository = formAnswerOptionRepository;
    }


    /**
     * Creates or updates a draft form response for a given form and patient.
     * Returns the DTO representation of the created/updated draft.
     */
    @Override
    public FormResponseDto draftFormResponse(FormResponseRequest request) {
        if (request.getPatientId() == null) {
            throw new IllegalArgumentException("Patient ID is required for form response");
        }

        // If a draft already exists for the patient, update its timestamp and formId
        var existing = formRepository.findFirstByPatientIdAndStatusOrderByUpdatedAtDesc(
            request.getPatientId(),
            FormResponse.FormStatus.DRAFT.name()
        );

        if (existing.isPresent()) {
            // Update existing draft
            FormResponse draft = existing.get();
            draft.setFormId(request.getFormId());
            draft.setUpdatedAt(java.time.LocalDateTime.now());
            formRepository.save(draft);
            return new FormResponseDto(
                draft.getId(),
                draft.getFormId(),
                draft.getStatus(),
                List.of()
            );
        } else {
            // Create new draft
            FormResponse draft = new FormResponse(request.getFormId(), request.getPatientId(), FormResponse.FormStatus.DRAFT.name());
            formRepository.save(draft);
            return new FormResponseDto(
                draft.getId(),
                draft.getFormId(),
                draft.getStatus(),
                List.of()
            );
        }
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
                    List<OptionDto> options = null;
                    // First try to get options from FormAnswerOption table (with weights)
                    List<FormAnswerOption> answerOptions = formAnswerOptionRepository.findByQuestionId(q.getId());
                    if (!answerOptions.isEmpty()) {
                        options = answerOptions.stream()
                                .map(opt -> new OptionDto(opt.getId(), opt.getOptionText(), opt.getWeight()))
                                .toList();
                    } else if (q.getOptions() != null && !q.getOptions().trim().isEmpty()) {
                        // Fallback: parse JSON options (without weights)
                        try {
                            List<String> jsonOptions = objectMapper.readValue(q.getOptions(), new TypeReference<List<String>>() {});
                            options = jsonOptions.stream()
                                    .map(text -> new OptionDto(null, text, 0L))
                                    .toList();
                        } catch (Exception e) {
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

    /**
     * Adds an option with weight to a question.
     */
    @Override
    public void addOptionToQuestion(Long questionId, String optionText, Long weight) {
        FormAnswerOption option = new FormAnswerOption();
        option.setQuestionId(questionId);
        option.setOptionText(optionText);
        option.setWeight(weight);
        formAnswerOptionRepository.save(option);
    }

    /**
     * Deletes an answer option by its ID.
     */
    @Override
    public void deleteOption(Long optionId) {
        formAnswerOptionRepository.deleteById(optionId);
    }

    /**
     * Updates the weight of an answer option.
     */
    @Override
    public void updateOptionWeight(Long optionId, Long weight) {
        FormAnswerOption option = formAnswerOptionRepository.findById(optionId)
                .orElseThrow(() -> new RuntimeException("Option not found: " + optionId));
        option.setWeight(weight);
        formAnswerOptionRepository.save(option);
    }

    /**
     * Updates multiple questions for a form.
     */
    @Override
    public void updateQuestions(Long formId, List<QuestionDto> questions) {
        for (QuestionDto dto : questions) {
            Question existing = questionRepository.findById(dto.id())
                    .orElseThrow(() -> new RuntimeException("Question not found: " + dto.id()));

            String optionsJson = null;
            if (dto.options() != null && !dto.options().isEmpty()) {
                try {
                    // Convert OptionDto list to JSON for Question.options field
                    List<String> optionTexts = dto.options().stream()
                            .map(OptionDto::text)
                            .toList();
                    optionsJson = objectMapper.writeValueAsString(optionTexts);

                    // Also update/save options in FormAnswerOption table with weights
                    for (OptionDto optionDto : dto.options()) {
                        if (optionDto.id() != null) {
                            // Update existing option
                            FormAnswerOption option = formAnswerOptionRepository.findById(optionDto.id())
                                    .orElse(null);
                            if (option != null) {
                                option.setOptionText(optionDto.text());
                                option.setWeight(optionDto.weight());
                                formAnswerOptionRepository.save(option);
                            }
                        } else {
                            // Insert new option
                            formAnswerOptionRepository.insertOption(dto.id(), optionDto.text(), optionDto.weight());
                        }
                    }
                } catch (Exception e) {
                    throw new RuntimeException("Error serializing options: " + e.getMessage());
                }
            }

            Question updated = new Question(
                    existing.getId(),
                    existing.getFormId(),
                    dto.text(),
                    dto.orderIndex(),
                    dto.required(),
                    Question.QuestionType.valueOf(dto.type()),
                    optionsJson
            );
            questionRepository.save(updated);
        }
    }

    /**
     * Deletes a question and its associated options.
     */
    @Override
    public void deleteQuestion(Long questionId) {
        // Delete associated options first
        List<FormAnswerOption> options = formAnswerOptionRepository.findByQuestionId(questionId);
        for (FormAnswerOption option : options) {
            formAnswerOptionRepository.deleteById(option.getId());
        }
        // Then delete the question
        questionRepository.deleteById(questionId);
    }

    /**
     * Adds a new question to a form.
     */
    @Override
    public void addQuestion(Long formId, String questionText) {
        int orderIndex = questionRepository.findByFormIdOrderByOrderIndexAsc(formId).size();
        Question question = new Question(
                null,
                formId,
                questionText,
                orderIndex,
                false,
                Question.QuestionType.TEXT,
                null
        );
        questionRepository.save(question);
    }
}

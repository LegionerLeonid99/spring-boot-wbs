package org.example.team6wbs.form.controller;

import org.example.team6wbs.form.dto.FormResponseDto;
import org.example.team6wbs.form.dto.FormResponseRequest;
import org.example.team6wbs.form.dto.QuestionDto;
import org.example.team6wbs.form.model.FormAnswer;
import org.example.team6wbs.form.model.FormResponse;
import org.example.team6wbs.form.service.FormService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for managing forms and their responses.
 */
@RestController
@Controller
@RequestMapping("/forms")
public class FormRESTController {
    private final FormService service;

    /**
     * Constructor for injecting the form service.
     *
     * @param service The service handling form-related operations.
     */
    public FormRESTController(FormService service) {
        this.service = service;
    }

    /**
     * Creates a draft response for a specific form.
     *
     * @param formId The ID of the form.
     * @param request The request body containing the draft response details.
     * @return The created draft response as a DTO.
     */
    @PostMapping("/{formId}/responses/draft")
    public ResponseEntity<FormResponseDto> createDraft(@PathVariable Long formId,
                                                       @Validated @RequestBody FormResponseRequest request) {
        request.setFormId(formId); // ensure matches path
        FormResponseDto dto = service.draftFormResponse(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    /**
     * Submits a form response.
     *
     * @param id The ID of the draft response to submit.
     * @param updates The request body containing the updated response details.
     * @return The submitted form response as a DTO.
     */
    @PutMapping("/responses/{id}/submit")
    public ResponseEntity<FormResponseDto> submit(@PathVariable Long id,
                                                  @Validated @RequestBody FormResponseRequest updates) {
        FormResponseDto dto = service.submitFormResponse(id, updates);
        return ResponseEntity.ok(dto);
    }

    /**
     * Retrieves a specific form response by its ID.
     *
     * @param id The ID of the form response.
     * @return The form response as a DTO.
     */
    @GetMapping("/responses/{id}")
    public ResponseEntity<FormResponseDto> getResponse(@PathVariable Long id) {
        // Note: This assumes a new service method to map formResponse to FormResponseDto with answers
        // For now, placeholder; implement in service if needed
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * Retrieves a draft response for a specific patient.
     *
     * @param patientId The ID of the patient.
     * @return The draft response.
     */
    @GetMapping("/responses/draft")
    public ResponseEntity<FormResponse> getDraft(@RequestParam Long patientId) {
        FormResponse draft = service.loadDraft(patientId, "DRAFT");
        return ResponseEntity.ok(draft);
    }

    /**
     * Retrieves a specific answer by its ID.
     *
     * @param answerId The ID of the answer.
     * @return The answer.
     */
    @GetMapping("/answers/{answerId}")
    public ResponseEntity<FormAnswer> getAnswer(@PathVariable Long answerId) {
        FormAnswer answer = service.loadAnswer(answerId);
        return ResponseEntity.ok(answer);
    }

    /**
     * Retrieves the list of questions for a specific form.
     *
     * @param formId The ID of the form.
     * @return The list of questions.
     */
    @GetMapping("/{formId}/questions")
    public ResponseEntity<List<QuestionDto>> getQuestions(@PathVariable Long formId) {
        List<QuestionDto> questions = service.getQuestionsByFormId(formId);
        return ResponseEntity.ok(questions);
    }

    /**
     * Handles runtime exceptions and returns a bad request response.
     *
     * @param e The runtime exception.
     * @return A response entity with the error message.
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }
}
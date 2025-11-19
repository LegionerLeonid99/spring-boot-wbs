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

@RestController
@Controller
@RequestMapping("/forms")
public class FormRESTController {
    private final FormService service;

    public FormRESTController(FormService service) {
        this.service = service;
    }

    // REST Controller endpoints

    @PostMapping("/{formId}/responses/draft")
    public ResponseEntity<FormResponseDto> createDraft(@PathVariable Long formId,
                                                       @Validated @RequestBody FormResponseRequest request) {
        request.setFormId(formId); // ensure matches path
        FormResponseDto dto = service.draftFormResponse(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @PutMapping("/responses/{id}/submit")
    public ResponseEntity<FormResponseDto> submit(@PathVariable Long id,
                                                  @Validated @RequestBody FormResponseRequest updates) {
        FormResponseDto dto = service.submitFormResponse(id, updates);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/responses/{id}")
    public ResponseEntity<FormResponseDto> getResponse(@PathVariable Long id) {
        // Note: This assumes a new service method to map formResponse to FormResponseDto with answers
        // For now, placeholder; implement in service if needed
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @GetMapping("/responses/draft")
    public ResponseEntity<FormResponse> getDraft(@RequestParam Long patientId) {
        FormResponse draft = service.loadDraft(patientId, "DRAFT");
        return ResponseEntity.ok(draft);
    }

    @GetMapping("/answers/{answerId}")
    public ResponseEntity<FormAnswer> getAnswer(@PathVariable Long answerId) {
        FormAnswer answer = service.loadAnswer(answerId);
        return ResponseEntity.ok(answer);
    }

    @GetMapping("/{formId}/questions")
    public ResponseEntity<List<QuestionDto>> getQuestions(@PathVariable Long formId) {
        List<QuestionDto> questions = service.getQuestionsByFormId(formId);
        return ResponseEntity.ok(questions);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }
}

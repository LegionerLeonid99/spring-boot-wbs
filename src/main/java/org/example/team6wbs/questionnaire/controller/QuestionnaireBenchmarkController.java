package org.example.team6wbs.questionnaire.controller;

import org.example.team6wbs.questionnaire.service.QuestionnaireService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/benchmark/questionnaire")
public class QuestionnaireBenchmarkController {

    private final QuestionnaireService questionnaireService;

    public QuestionnaireBenchmarkController(QuestionnaireService questionnaireService) {
        this.questionnaireService = questionnaireService;
    }

    @PostMapping("/answer")
    public ResponseEntity<Map<String, Object>> submitAnswer(@RequestParam("sessionId") Long sessionId,
                                                             @RequestParam("questionId") Long questionId,
                                                             @RequestParam("answerId") Long answerId) {
        try {
            questionnaireService.saveAnswerForQuestion(sessionId, questionId, answerId);
            return ResponseEntity.ok(buildBody("ok", "Answer saved", sessionId, questionId, answerId));
        } catch (DataIntegrityViolationException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(buildBody("conflict", ex.getMessage(), sessionId, questionId, answerId));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(buildBody("error", ex.getMessage(), sessionId, questionId, answerId));
        }
    }

    private Map<String, Object> buildBody(String status,
                                          String message,
                                          Long sessionId,
                                          Long questionId,
                                          Long answerId) {
        Map<String, Object> body = new HashMap<>();
        body.put("status", status);
        body.put("message", message);
        body.put("sessionId", sessionId);
        body.put("questionId", questionId);
        body.put("answerId", answerId);
        return body;
    }
}


package org.example.team6wbs.form.controller;

import jakarta.validation.Valid;
import org.example.team6wbs.form.dto.AnswerRequest;
import org.example.team6wbs.form.dto.FormDto;
import org.example.team6wbs.form.dto.FormResponseDto;
import org.example.team6wbs.form.dto.FormResponseRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.example.team6wbs.form.service.FormService;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.example.team6wbs.form.model.FormAnswer;
import org.example.team6wbs.form.model.FormResponse;

@Controller
public class FormViewController {

    @Autowired
    private FormService service;

    @GetMapping("/forms/{formId}")
    public String showForm(@PathVariable Long formId, Model model) {
        FormDto form = service.getForm(formId);
        form.setQuestions(service.getQuestionsByFormId(formId));

        FormResponseRequest formResponseRequest = new FormResponseRequest();
        formResponseRequest.setFormId(formId);
        formResponseRequest.setPatientId(12345L);

        List<AnswerRequest> answers = new ArrayList<>();
        for (int i = 0; i < form.getQuestions().size(); i++) {
            AnswerRequest answer = new AnswerRequest();
            answer.setQuestionId(form.getQuestions().get(i).id());
            answers.add(answer);
        }
        formResponseRequest.setAnswers(answers);

        model.addAttribute("form", form);
        model.addAttribute("formResponseRequest", formResponseRequest);
        return "form-view";
    }

    @GetMapping("/forms/{formId}/edit")
    public String editDraft(@PathVariable Long formId,
                            @RequestParam("draftId") Long draftId,
                            Model model) {
        FormDto form = service.getForm(formId);
        form.setQuestions(service.getQuestionsByFormId(formId));

        FormResponse draftResponse = service.getFormResponseById(draftId);

        Map<Long, FormAnswer> answerMap = draftResponse.getAnswers().stream()
                .collect(Collectors.toMap(FormAnswer::getQuestionId, a -> a));

        FormResponseRequest request = new FormResponseRequest();
        request.setFormId(formId);
        request.setPatientId(draftResponse.getPatientId());

        List<AnswerRequest> answers = new ArrayList<>();
        for (int i = 0; i < form.getQuestions().size(); i++) {
            Long qId = form.getQuestions().get(i).id();
            AnswerRequest ar = new AnswerRequest();
            ar.setQuestionId(qId);
            FormAnswer existing = answerMap.get(qId);
            if (existing != null) {
                ar.setAnswerText(existing.getValue());
            }
            answers.add(ar);
        }
        request.setAnswers(answers);

        model.addAttribute("form", form);
        model.addAttribute("formResponseRequest", request);
        model.addAttribute("editingDraftId", draftId);
        return "form-view";
    }

    @PostMapping("/forms/{formId}/submit")
    public String submitForm(@PathVariable Long formId,
                             @Valid @ModelAttribute FormResponseRequest request,
                             BindingResult result,
                             Model model,
                             RedirectAttributes redirectAttrs,
                             @RequestParam("action") String action,
                             HttpServletRequest httpRequest) {

        request.setFormId(formId);

        List<org.example.team6wbs.form.dto.QuestionDto> questions = service.getQuestionsByFormId(formId);

        if (request.getAnswers() != null) {
            ObjectMapper mapper = new ObjectMapper();
            for (int i = 0; i < request.getAnswers().size(); i++) {
                AnswerRequest answer = request.getAnswers().get(i);
                if (answer == null) continue;
                org.example.team6wbs.form.dto.QuestionDto q = questions.stream()
                        .filter(x -> x.id().equals(answer.getQuestionId()))
                        .findFirst().orElse(null);
                if (q != null && "CHECKBOX".equalsIgnoreCase(q.type())) {
                    String paramName = "answers[" + i + "].answerText";
                    String[] values = httpRequest.getParameterValues(paramName);
                    if (values != null && values.length > 0) {
                        try {
                            String json = mapper.writeValueAsString(Arrays.asList(values));
                            answer.setAnswerText(json);
                        } catch (Exception e) {
                            String joined = Arrays.stream(values)
                                    .map(v -> v == null ? "" : v.replace("\\", "\\\\").replace("\"", "\\\""))
                                    .map(v -> '"' + v + '"')
                                    .collect(Collectors.joining(","));
                            answer.setAnswerText("[" + joined + "]");
                        }
                    } else {
                        answer.setAnswerText(null);
                    }
                }
            }
        }

        if ("draft".equals(action)) {
            try {
                String editingDraftIdParam = httpRequest.getParameter("editingDraftId");
                Long usedDraftId = null;
                if (editingDraftIdParam != null && !editingDraftIdParam.isEmpty()) {
                    usedDraftId = Long.valueOf(editingDraftIdParam);
                    FormResponse existingDraft = service.getFormResponseById(usedDraftId);
                    existingDraft.setUpdatedAt(java.time.LocalDateTime.now());
                    existingDraft.setFormId(request.getFormId());
                    service.draftFormResponse(request.getFormId(), existingDraft.getPatientId());
                    service.deleteAnswersForFormResponse(usedDraftId);
                } else {
                    FormResponseDto draft = service.draftFormResponse(request);
                    usedDraftId = draft.id();
                }

                for (int i = 0; i < request.getAnswers().size(); i++) {
                    AnswerRequest answer = request.getAnswers().get(i);
                    if (answer != null && answer.getAnswerText() != null && !answer.getAnswerText().trim().isEmpty()) {
                        service.saveAnswer(usedDraftId, answer.getQuestionId(), answer.getAnswerText());
                    }
                }

                redirectAttrs.addFlashAttribute("message", "Draft saved successfully! You can continue later.");
                redirectAttrs.addFlashAttribute("messageType", "success");
                redirectAttrs.addFlashAttribute("draftId", usedDraftId);
                redirectAttrs.addFlashAttribute("draftFormId", request.getFormId());
                return "redirect:/confirmation";
            } catch (Exception e) {
                FormDto form = service.getForm(formId);
                form.setQuestions(service.getQuestionsByFormId(formId));
                model.addAttribute("form", form);
                model.addAttribute("errorMessage", "System error while saving draft: " + e.getMessage() +
                        ". Your responses have been preserved. Please try again.");
                model.addAttribute("messageType", "error");
                return "form-view";
            }
        }

        if (result.hasErrors()) {
            FormDto form = service.getForm(formId);
            form.setQuestions(service.getQuestionsByFormId(formId));

            if (request.getAnswers() == null || request.getAnswers().isEmpty()) {
                List<AnswerRequest> answers = new ArrayList<>();
                for (int i = 0; i < form.getQuestions().size(); i++) {
                    AnswerRequest answer = new AnswerRequest();
                    answer.setQuestionId(form.getQuestions().get(i).id());
                    answers.add(answer);
                }
                request.setAnswers(answers);
            }

            model.addAttribute("form", form);
            model.addAttribute("errorMessage", "Please correct the errors below before submitting.");
            model.addAttribute("messageType", "error");
            return "form-view";
        }

        try {
            FormResponseDto draft = service.draftFormResponse(request);
            service.submitFormResponse(draft.id(), request);

            // store the template form id so confirmation and homepage JS can persist it
            redirectAttrs.addFlashAttribute("submittedFormId", request.getFormId());

            redirectAttrs.addFlashAttribute("message", "Form submitted successfully!");
            redirectAttrs.addFlashAttribute("messageType", "success");
            return "redirect:/confirmation";
        } catch (Exception e) {
            FormDto form = service.getForm(formId);
            form.setQuestions(service.getQuestionsByFormId(formId));
            model.addAttribute("form", form);
            model.addAttribute("errorMessage", "System error during submission: " + e.getMessage() +
                    ". Your responses have been preserved. Please try again or save as draft.");
            model.addAttribute("messageType", "error");
            return "form-view";
        }
    }

    @GetMapping("/forms")
    public String home() {
        return "redirect:/forms/{id}";
    }

    @GetMapping("/confirmation")
    public String confirmation() {
        return "confirmation";
    }
}
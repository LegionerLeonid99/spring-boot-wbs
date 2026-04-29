package org.example.team6wbs.form.controller;

import jakarta.validation.Valid;
import org.example.team6wbs.form.dto.AnswerRequest;
import org.example.team6wbs.form.dto.FormDto;
import org.example.team6wbs.form.dto.FormResponseDto;
import org.example.team6wbs.form.dto.FormResponseRequest;
import org.example.team6wbs.form.repository.FormAnswerOptionRepository;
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

import java.util.concurrent.atomic.AtomicLong;

/**
 * Controller for handling form-related views and actions.
 */
@Controller
public class FormViewController {

    private final FormService service;
    private final FormAnswerOptionRepository formAnswerOptionRepository;

    /**
     * Constructor for injecting required services.
     *
     * @param service The form service for handling business logic.
     * @param formAnswerOptionRepository Repository for form answer options.
     */
    public FormViewController(FormService service, FormAnswerOptionRepository formAnswerOptionRepository) {
        this.service = service;
        this.formAnswerOptionRepository = formAnswerOptionRepository;
    }

    /**
     * Displays a form based on the given form ID.
     *
     * @param formId The ID of the form to display.
     * @param model The model to pass data to the view.
     * @return The name of the view to render.
     */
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
        return "form/form-view";
    }

    /**
     * Displays a form for editing a draft response.
     *
     * @param formId The ID of the form to edit.
     * @param draftId The ID of the draft response to edit.
     * @param model The model to pass data to the view.
     * @return The name of the view to render.
     */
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
        return "form/form-view";
    }

    /**
     * Handles the submission of a form, including saving drafts and final submission.
     *
     * @param formId The ID of the form being submitted.
     * @param request The form response request containing answers and metadata.
     * @param result Binding result for validation errors.
     * @param model The model to pass data to the view.
     * @param redirectAttrs Redirect attributes for passing messages to the next request.
     * @param action The action to perform ("draft" or "submit").
     * @param httpRequest The HTTP servlet request for accessing raw request parameters.
     * @return The name of the view to render or a redirect URL.
     */
    @PostMapping("/forms/{formId}/submit")
    public String submitForm(@PathVariable Long formId,
                             @Valid @ModelAttribute FormResponseRequest request,
                             BindingResult result,
                             Model model,
                             RedirectAttributes redirectAttrs,
                             @RequestParam("action") String action,
                             HttpServletRequest httpRequest) {

        AtomicLong totalWeight = new AtomicLong(0L);

        // Set the form ID in the request object
        request.setFormId(formId);

        // Retrieve the list of questions for the form
        List<org.example.team6wbs.form.dto.QuestionDto> questions = service.getQuestionsByFormId(formId);

        // Process answers if they exist in the request
        if (request.getAnswers() != null) {
            ObjectMapper mapper = new ObjectMapper();
            for (int i = 0; i < request.getAnswers().size(); i++) {
                AnswerRequest answer = request.getAnswers().get(i);
                if (answer == null) continue;

                // Find the corresponding question for the answer
                org.example.team6wbs.form.dto.QuestionDto q = questions.stream()
                        .filter(x -> x.id().equals(answer.getQuestionId()))
                        .findFirst().orElse(null);

                // Determine answer words to check against DB
                List<String> submittedValues = new ArrayList<>();

                // Handle answers for checkbox-type questions
                if (q != null && "CHECKBOX".equalsIgnoreCase(q.type())) {
                    String paramName = "answers[" + i + "].answerText";
                    String[] values = httpRequest.getParameterValues(paramName);
                    if (values != null && values.length > 0) {
                        try {
                            // Convert checkbox values to JSON
                            String json = mapper.writeValueAsString(Arrays.asList(values));
                            answer.setAnswerText(json);
                        } catch (Exception e) {
                            // Fallback to manually constructing a JSON-like string
                            String joined = Arrays.stream(values)
                                    .map(v -> v == null ? "" : v.replace("\\", "\\\\").replace("\"", "\\\""))
                                    .map(v -> '"' + v + '"')
                                    .collect(Collectors.joining(","));
                            answer.setAnswerText("[" + joined + "]");
                        }
                        submittedValues.addAll(Arrays.asList(values));
                    } else {
                        answer.setAnswerText(null);
                    }
                } else {
                    // Non-checkbox: single text value
                    if (answer.getAnswerText() != null && !answer.getAnswerText().isEmpty()) {
                        submittedValues.add(answer.getAnswerText());
                    }
                }

                // For each submitted value, lookup predefined answer and add weight
                for (String val : submittedValues) {
                    if (val == null) continue;
                    String normalized = val.trim();
                    if (normalized.isEmpty()) continue;

                    formAnswerOptionRepository.findByQuestionIdAndText(answer.getQuestionId(), normalized)
                            .ifPresent(a -> totalWeight.addAndGet(a.getWeight() == null ? 0L : a.getWeight()));
                }
            }
        }

        // Handle saving the form as a draft
        if ("draft".equals(action)) {
            try {
                String editingDraftIdParam = httpRequest.getParameter("editingDraftId");
                Long usedDraftId;

                // Check if an existing draft is being edited
                if (editingDraftIdParam != null && !editingDraftIdParam.isEmpty()) {
                    usedDraftId = Long.valueOf(editingDraftIdParam);
                    FormResponse existingDraft = service.getFormResponseById(usedDraftId);
                    existingDraft.setUpdatedAt(java.time.LocalDateTime.now());
                    existingDraft.setFormId(request.getFormId());
                    request.setPatientId(existingDraft.getPatientId());
                    service.draftFormResponse(request);
                    service.deleteAnswersForFormResponse(usedDraftId);
                } else {
                    // Create a new draft
                    FormResponseDto draft = service.draftFormResponse(request);
                    usedDraftId = draft.id();
                }

                // Save answers for the draft
                for (int i = 0; i < request.getAnswers().size(); i++) {
                    AnswerRequest answer = request.getAnswers().get(i);
                    if (answer != null && answer.getAnswerText() != null && !answer.getAnswerText().trim().isEmpty()) {
                        service.saveAnswer(usedDraftId, answer.getQuestionId(), answer.getAnswerText());
                    }
                }

                // Add success message and redirect to confirmation
                redirectAttrs.addFlashAttribute("message", "Draft saved successfully! You can continue later.");
                redirectAttrs.addFlashAttribute("messageType", "success");
                redirectAttrs.addFlashAttribute("draftId", usedDraftId);
                redirectAttrs.addFlashAttribute("draftFormId", request.getFormId());
                redirectAttrs.addFlashAttribute("initialWeight", totalWeight.get());
                return "redirect:/confirmation";
            } catch (Exception e) {
                // Handle errors during draft saving
                FormDto form = service.getForm(formId);
                form.setQuestions(service.getQuestionsByFormId(formId));
                model.addAttribute("form", form);
                model.addAttribute("errorMessage", "System error while saving draft: " + e.getMessage() +
                        ". Your responses have been preserved. Please try again.");
                model.addAttribute("messageType", "error");
                return "form/form-view";
            }
        }

        // Handle validation errors
        if (result.hasErrors()) {
            FormDto form = service.getForm(formId);
            form.setQuestions(service.getQuestionsByFormId(formId));

            // Reinitialize answers if missing
            if (request.getAnswers() == null || request.getAnswers().isEmpty()) {
                List<AnswerRequest> answers = new ArrayList<>();
                for (int i = 0; i < form.getQuestions().size(); i++) {
                    AnswerRequest answer = new AnswerRequest();
                    answer.setQuestionId(form.getQuestions().get(i).id());
                    answers.add(answer);
                }
                request.setAnswers(answers);
            }

            // Add error message and return to the form view
            model.addAttribute("form", form);
            model.addAttribute("errorMessage", "Please correct the errors below before submitting.");
            model.addAttribute("messageType", "error");
            return "form/form-view";
        }

        // Handle final form submission
        try {
            FormResponseDto draft = service.draftFormResponse(request);
            service.submitFormResponse(draft.id(), request);

            // Add success message and redirect to confirmation
            redirectAttrs.addFlashAttribute("submittedFormId", request.getFormId());
            redirectAttrs.addFlashAttribute("message", "Form submitted successfully!");
            redirectAttrs.addFlashAttribute("messageType", "success");
            // Pass initial computed weight (e.g., from form fields like blood type) to confirmation so it can be forwarded to the questionnaire
            redirectAttrs.addFlashAttribute("initialWeight", totalWeight.get());
            return "redirect:/confirmation";
        } catch (Exception e) {
            // Handle errors during submission
            FormDto form = service.getForm(formId);
            form.setQuestions(service.getQuestionsByFormId(formId));
            model.addAttribute("form", form);
            model.addAttribute("errorMessage", "System error during submission: " + e.getMessage() +
                    ". Your responses have been preserved. Please try again or save as draft.");
            model.addAttribute("messageType", "error");
            return "form/form-view";
        }
    }

    /**
     * Redirects to the default form view.
     *
     * @return The redirect URL.
     */
    @GetMapping("/forms")
    public String home() {
        return "redirect:/forms/{id}";
    }

    /**
     * Displays the confirmation page.
     *
     * @return The name of the confirmation view.
     */
    @GetMapping("/confirmation")
    public String confirmation() {
        return "form/confirmation";
    }

    /**
     * Displays the disclaimer page.
     *
     * @param initialWeight The initial weight to pass to the disclaimer.
     * @param model The model to pass data to the view.
     * @return The name of the disclaimer view.
     */
    @GetMapping("/disclaimer")
    public String showDisclaimer(@RequestParam(required = false) Long initialWeight, Model model) {
        model.addAttribute("initialWeight", initialWeight);
        return "disclaimer";
    }
}
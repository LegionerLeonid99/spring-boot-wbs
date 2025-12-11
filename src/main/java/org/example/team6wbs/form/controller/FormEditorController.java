package org.example.team6wbs.form.controller;

import org.example.team6wbs.form.dto.FormEditorForm;
import org.example.team6wbs.form.dto.QuestionDto;
import org.example.team6wbs.form.service.FormService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/forms")
public class FormEditorController {

    private final FormService formService;

    public FormEditorController(FormService formService) {
        this.formService = formService;
    }

    //Get request handlers

    /**
     * Render the form editor page for a specific form.
     * @param formId the ID of the form to edit
     * @param model the Spring MVC model
     * @return The form editor view
     */
    @GetMapping("/{formId}/edit")
    public String editForm(@PathVariable Long formId, Model model) {
        List<QuestionDto> questions = formService.getQuestionsByFormId(formId);
        model.addAttribute("formId", formId);
        model.addAttribute("questions", questions);
        return "form/form-editor";
    }

    @GetMapping("/{formId}/questions/add")
    public String addQuestion(@PathVariable Long formId,
                              @RequestParam(defaultValue = "TEXT") String type,
                              RedirectAttributes redirectAttributes) {
        formService.addQuestion(formId, type);
        redirectAttributes.addFlashAttribute("successMessage", "Question added!");
        return "redirect:/admin/forms/" + formId + "/edit";
    }

    @GetMapping("/{formId}/questions/{questionId}/delete")
    public String deleteQuestion(@PathVariable Long formId,
                                 @PathVariable Long questionId,
                                 RedirectAttributes redirectAttributes) {
        // This will cascade delete form_answer_options due to ON DELETE CASCADE
        formService.deleteQuestion(questionId);
        redirectAttributes.addFlashAttribute("successMessage", "Question deleted!");
        return "redirect:/admin/forms/" + formId + "/edit";
    }

    @GetMapping("/{formId}/preview")
    public String previewForm(@PathVariable Long formId, Model model) {
        List<QuestionDto> questions = formService.getQuestionsByFormId(formId);
        model.addAttribute("formId", formId);
        model.addAttribute("questions", questions);
        return "form/form-preview";
    }


    //Post request handlers

    @PostMapping("/{formId}/save")
    public String saveForm(@PathVariable Long formId,
                           @ModelAttribute FormEditorForm form,
                           RedirectAttributes redirectAttributes) {
        // Convert FormEditorForm to List<QuestionDto> for service layer
        List<QuestionDto> questionDtos = form.getQuestions().stream()
                .map(q -> q.toQuestionDto())
                .collect(Collectors.toList());
        formService.updateQuestions(formId, questionDtos);
        redirectAttributes.addFlashAttribute("successMessage", "Form saved successfully!");
        return "redirect:/admin/forms/" + formId + "/edit";
    }


    @PostMapping("/{formId}/questions/{questionId}/options/add")
    public String addOption(@PathVariable Long formId,
                            @PathVariable Long questionId,
                            @RequestParam String optionText,
                            @RequestParam(defaultValue = "0") Long weight,
                            RedirectAttributes redirectAttributes) {
        formService.addOptionToQuestion(questionId, optionText, weight);
        redirectAttributes.addFlashAttribute("successMessage", "Option added!");
        return "redirect:/admin/forms/" + formId + "/edit";
    }

    @PostMapping("/{formId}/questions/{questionId}/options/{optionId}/delete")
    public String deleteOption(@PathVariable Long formId,
                               @PathVariable Long optionId,
                               RedirectAttributes redirectAttributes) {
        formService.deleteOption(optionId);
        redirectAttributes.addFlashAttribute("successMessage", "Option deleted!");
        return "redirect:/admin/forms/" + formId + "/edit";
    }

    @PostMapping("/{formId}/questions/{questionId}/options/{optionId}/update-weight")
    public String updateOptionWeight(@PathVariable Long formId,
                                     @PathVariable Long optionId,
                                     @RequestParam Long weight,
                                     RedirectAttributes redirectAttributes) {
        formService.updateOptionWeight(optionId, weight);
        redirectAttributes.addFlashAttribute("successMessage", "Weight updated!");
        return "redirect:/admin/forms/" + formId + "/edit";
    }

}

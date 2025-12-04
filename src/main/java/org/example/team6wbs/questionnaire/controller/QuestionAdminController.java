package org.example.team6wbs.questionnaire.controller;

import org.example.team6wbs.questionnaire.dto.AnswerDto;
import org.example.team6wbs.questionnaire.dto.QuestionDto;
import org.example.team6wbs.questionnaire.entity.QuestionCategory;
import org.example.team6wbs.questionnaire.service.FileStorageService;
import org.example.team6wbs.questionnaire.service.QuestionAdminService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/admin/questions")
public class QuestionAdminController {

    private final QuestionAdminService questionAdminService;
    private final FileStorageService fileStorageService;

    public QuestionAdminController(QuestionAdminService questionAdminService,
                                   FileStorageService fileStorageService) {
        this.questionAdminService = questionAdminService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping
    public String listQuestions(@RequestParam(value = "category", required = false) String categoryFilter,
                                Model model) {
        List<QuestionDto> questions;
        if (categoryFilter != null && !categoryFilter.isEmpty()) {
            QuestionCategory category = QuestionCategory.fromString(categoryFilter);
            questions = questionAdminService.getQuestionsByCategory(category);
        } else {
            questions = questionAdminService.getAllQuestions();
        }

        model.addAttribute("questions", questions);
        model.addAttribute("categories", QuestionCategory.values());
        model.addAttribute("selectedCategory", categoryFilter);
        return "admin/questions/list";
    }

    @GetMapping("/create")
    public String showCreateQuestionForm(Model model) {
        model.addAttribute("question", new QuestionDto());
        model.addAttribute("categories", QuestionCategory.values());
        model.addAttribute("allQuestions", questionAdminService.getAllQuestionsForDropdown());
        return "admin/questions/create";
    }

    @PostMapping("/create")
    public String createQuestion(@ModelAttribute QuestionDto questionDto,
                                 @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                                 RedirectAttributes redirectAttributes) {
        try {
            // Handle image upload
            if (imageFile != null && !imageFile.isEmpty()) {
                String imagePath = fileStorageService.storeFile(imageFile);
                questionDto.setImagePath(imagePath);
            }

            QuestionDto createdQuestion = questionAdminService.createQuestion(questionDto);
            redirectAttributes.addFlashAttribute("success", "Question created successfully! You can now add answers.");
            return "redirect:/admin/questions/" + createdQuestion.getId() + "/edit";
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Error uploading image: " + e.getMessage());
            return "redirect:/admin/questions/create";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error creating question: " + e.getMessage());
            return "redirect:/admin/questions/create";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditQuestionForm(@PathVariable Long id, Model model) {
        QuestionDto question = questionAdminService.getQuestionById(id);
        model.addAttribute("question", question);
        model.addAttribute("categories", QuestionCategory.values());

        // Filter questions by the same category as the current question, excluding the current question
        QuestionCategory questionCategory = null;
        if (question.getCategory() != null && !question.getCategory().isEmpty()) {
            questionCategory = QuestionCategory.fromString(question.getCategory());
        }
        model.addAttribute("allQuestions", questionAdminService.getQuestionsForDropdownByCategoryExcluding(questionCategory, id));

        return "admin/questions/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateQuestion(@PathVariable Long id,
                                 @ModelAttribute QuestionDto questionDto,
                                 @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                                 @RequestParam(value = "deleteImage", required = false) String deleteImage,
                                 RedirectAttributes redirectAttributes) {
        try {
            questionDto.setId(id);

            // Get existing question to preserve image path if not updating
            QuestionDto existingQuestion = questionAdminService.getQuestionById(id);

            // Handle image deletion
            if ("true".equals(deleteImage) && existingQuestion.getImagePath() != null) {
                fileStorageService.deleteFile(existingQuestion.getImagePath());
                questionDto.setImagePath(null);
            }
            // Handle new image upload
            else if (imageFile != null && !imageFile.isEmpty()) {
                // Delete old image if exists
                if (existingQuestion.getImagePath() != null) {
                    fileStorageService.deleteFile(existingQuestion.getImagePath());
                }
                String imagePath = fileStorageService.storeFile(imageFile);
                questionDto.setImagePath(imagePath);
            }
            // Preserve existing image if not updating
            else if (existingQuestion.getImagePath() != null) {
                questionDto.setImagePath(existingQuestion.getImagePath());
            }

            questionAdminService.updateQuestion(id, questionDto);
            redirectAttributes.addFlashAttribute("success", "Question updated successfully!");
            return "redirect:/admin/questions";
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Error uploading image: " + e.getMessage());
            return "redirect:/admin/questions/" + id + "/edit";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating question: " + e.getMessage());
            return "redirect:/admin/questions/" + id + "/edit";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteQuestion(@PathVariable Long id,
                                 RedirectAttributes redirectAttributes) {
        try {
            questionAdminService.deleteQuestion(id);
            redirectAttributes.addFlashAttribute("success", "Question deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting question: " + e.getMessage());
        }
        return "redirect:/admin/questions";
    }

    @PostMapping("/{questionId}/answers/create")
    public String createAnswer(@PathVariable Long questionId,
                               @ModelAttribute AnswerDto answerDto,
                               RedirectAttributes redirectAttributes) {
        try {
            questionAdminService.createAnswer(questionId, answerDto);
            redirectAttributes.addFlashAttribute("success", "Answer created successfully!");
            return "redirect:/admin/questions/" + questionId + "/edit";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error creating answer: " + e.getMessage());
            return "redirect:/admin/questions/" + questionId + "/edit";
        }
    }

    @PostMapping("/answers/{answerId}/edit")
    public String updateAnswer(@PathVariable Long answerId,
                               @ModelAttribute AnswerDto answerDto,
                               RedirectAttributes redirectAttributes) {
        try {
            // Get the original answer to preserve questionId
            AnswerDto originalAnswer = questionAdminService.getAnswerById(answerId);
            if (originalAnswer.getQuestionId() == null) {
                redirectAttributes.addFlashAttribute("error", "Answer question ID not found");
                return "redirect:/admin/questions";
            }

            questionAdminService.updateAnswer(answerId, answerDto);
            redirectAttributes.addFlashAttribute("success", "Answer updated successfully!");
            return "redirect:/admin/questions/" + originalAnswer.getQuestionId() + "/edit";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating answer: " + e.getMessage());
            AnswerDto originalAnswer = questionAdminService.getAnswerById(answerId);
            if (originalAnswer.getQuestionId() != null) {
                return "redirect:/admin/questions/" + originalAnswer.getQuestionId() + "/edit";
            }
            return "redirect:/admin/questions";
        }
    }

    @PostMapping("/answers/{answerId}/delete")
    public String deleteAnswer(@PathVariable Long answerId,
                               RedirectAttributes redirectAttributes) {
        try {
            // Get question ID before deleting
            AnswerDto answer = questionAdminService.getAnswerById(answerId);
            Long questionId = answer.getQuestionId();
            if (questionId == null) {
                redirectAttributes.addFlashAttribute("error", "Answer question ID not found");
                return "redirect:/admin/questions";
            }
            questionAdminService.deleteAnswer(answerId);
            redirectAttributes.addFlashAttribute("success", "Answer deleted successfully!");
            return "redirect:/admin/questions/" + questionId + "/edit";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting answer: " + e.getMessage());
            return "redirect:/admin/questions";
        }
    }
}
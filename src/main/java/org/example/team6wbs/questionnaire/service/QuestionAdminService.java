package org.example.team6wbs.questionnaire.service;

import org.example.team6wbs.questionnaire.dto.AnswerDto;
import org.example.team6wbs.questionnaire.dto.QuestionDto;
import org.example.team6wbs.questionnaire.entity.Answer;
import org.example.team6wbs.questionnaire.entity.Question;
import org.example.team6wbs.questionnaire.entity.QuestionCategory;
import org.example.team6wbs.questionnaire.repository.AnswerRepository;
import org.example.team6wbs.questionnaire.repository.QuestionsRepository;
import org.example.team6wbs.questionnaire.repository.SessionAnswerRepository;
import org.example.team6wbs.questionnaire.service.FileStorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class QuestionAdminService {

    private final QuestionsRepository questionsRepository;
    private final AnswerRepository answerRepository;
    private final SessionAnswerRepository sessionAnswerRepository;
    private final FileStorageService fileStorageService;

    public QuestionAdminService(QuestionsRepository questionsRepository,
                                AnswerRepository answerRepository,
                                SessionAnswerRepository sessionAnswerRepository,
                                FileStorageService fileStorageService) {
        this.questionsRepository = questionsRepository;
        this.answerRepository = answerRepository;
        this.sessionAnswerRepository = sessionAnswerRepository;
        this.fileStorageService = fileStorageService;
    }

    public List<QuestionDto> getAllQuestions() {
        List<Question> questions = questionsRepository.findAll();
        return questions.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<QuestionDto> getQuestionsByCategory(QuestionCategory category) {
        if (category == null) {
            return getAllQuestions();
        }
        List<Question> questions = questionsRepository.findByCategory(category.name());
        return questions.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public QuestionDto getQuestionById(Long id) {
        Question question = questionsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found: " + id));
        return convertToDto(question);
    }

    public QuestionDto createQuestion(QuestionDto questionDto) {
        Question question = new Question();
        question.setText(questionDto.getText());
        question.setIsFirstQuestion(questionDto.getIsFirstQuestion() != null ? questionDto.getIsFirstQuestion() : false);
        question.setSuggestion(questionDto.getSuggestion());
        question.setInformationPoint(questionDto.getInformationPoint());

        // Set category from enum or string
        if (questionDto.getCategory() != null) {
            QuestionCategory category = QuestionCategory.fromString(questionDto.getCategory());
            if (category != null) {
                question.setCategoryEnum(category);
            } else {
                question.setCategory(questionDto.getCategory());
            }
        }

        question = questionsRepository.save(question);
        return convertToDto(question);
    }

    public QuestionDto updateQuestion(Long id, QuestionDto questionDto) {
        Question question = questionsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found: " + id));

        question.setText(questionDto.getText());
        question.setIsFirstQuestion(questionDto.getIsFirstQuestion() != null ? questionDto.getIsFirstQuestion() : false);
        question.setSuggestion(questionDto.getSuggestion());
        question.setInformationPoint(questionDto.getInformationPoint());
        question.setImagePath(questionDto.getImagePath());

        // Set category from enum or string
        if (questionDto.getCategory() != null) {
            QuestionCategory category = QuestionCategory.fromString(questionDto.getCategory());
            if (category != null) {
                question.setCategoryEnum(category);
            } else {
                question.setCategory(questionDto.getCategory());
            }
        } else {
            question.setCategory(null);
        }

        question = questionsRepository.save(question);
        return convertToDto(question);
    }

    public void deleteQuestion(Long id) {
        // Get question to delete associated image
        Question question = questionsRepository.findById(id).orElse(null);
        if (question != null && question.getImagePath() != null) {
            fileStorageService.deleteFile(question.getImagePath());
        }

        // First, unlink all answers that have this question as their next_question_id
        answerRepository.unlinkNextQuestionByNextQuestionId(id);

        // Delete all session_answers that reference answers of this question
        List<Answer> answers = answerRepository.findByQuestionId(id);
        for (Answer answer : answers) {
            // Delete session_answers that reference this answer
            sessionAnswerRepository.deleteByAnswerId(answer.getId());
        }

        // Also delete session_answers that directly reference this question
        sessionAnswerRepository.deleteByQuestionId(id);

        // Now delete all answers for this question
        for (Answer answer : answers) {
            answerRepository.deleteById(answer.getId());
        }

        // Finally, delete the question
        questionsRepository.deleteById(id);
    }

    public AnswerDto createAnswer(Long questionId, AnswerDto answerDto) {
        Question question = questionsRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found: " + questionId));

        Answer answer = new Answer();
        answer.setText(answerDto.getText());
        answer.setQuestion(question);
        answer.setWeight(answerDto.getWeight());
        answer.setEndMessage(answerDto.getEndMessage());

        // Set next question if provided
        if (answerDto.getNextQuestionId() != null) {
            Question nextQuestion = questionsRepository.findById(answerDto.getNextQuestionId())
                    .orElseThrow(() -> new RuntimeException("Next question not found: " + answerDto.getNextQuestionId()));
            answer.setNextQuestion(nextQuestion);
        }

        answer = answerRepository.save(answer);
        return convertAnswerToDto(answer);
    }

    public AnswerDto updateAnswer(Long answerId, AnswerDto answerDto) {
        Answer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new RuntimeException("Answer not found: " + answerId));

        answer.setText(answerDto.getText());
        answer.setWeight(answerDto.getWeight());
        answer.setEndMessage(answerDto.getEndMessage());

        // Set next question if provided
        if (answerDto.getNextQuestionId() != null) {
            Question nextQuestion = questionsRepository.findById(answerDto.getNextQuestionId())
                    .orElseThrow(() -> new RuntimeException("Next question not found: " + answerDto.getNextQuestionId()));
            answer.setNextQuestion(nextQuestion);
        } else {
            answer.setNextQuestion(null);
        }

        answer = answerRepository.save(answer);
        return convertAnswerToDto(answer);
    }

    public void deleteAnswer(Long answerId) {
        // First, delete all session_answers that reference this answer
        sessionAnswerRepository.deleteByAnswerId(answerId);

        // Now delete the answer
        answerRepository.deleteById(answerId);
    }

    public AnswerDto getAnswerById(Long answerId) {
        Answer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new RuntimeException("Answer not found: " + answerId));
        AnswerDto dto = convertAnswerToDto(answer);
        // Set question ID
        if (answer.getQuestion() != null && answer.getQuestion().getId() != null) {
            dto.setQuestionId(answer.getQuestion().getId());
        }
        return dto;
    }

    public List<QuestionDto> getAllQuestionsForDropdown() {
        return getAllQuestions();
    }

    public List<QuestionDto> getQuestionsForDropdownByCategory(QuestionCategory category) {
        if (category == null) {
            return getAllQuestions();
        }
        return getQuestionsByCategory(category);
    }

    public List<QuestionDto> getQuestionsForDropdownByCategoryExcluding(QuestionCategory category, Long excludeQuestionId) {
        List<QuestionDto> questions = getQuestionsForDropdownByCategory(category);
        if (excludeQuestionId != null) {
            questions = questions.stream()
                    .filter(q -> !q.getId().equals(excludeQuestionId))
                    .collect(Collectors.toList());
        }
        return questions;
    }

    private QuestionDto convertToDto(Question question) {
        QuestionDto dto = new QuestionDto(question.getId(), question.getText());
        dto.setIsFirstQuestion(question.getIsFirstQuestion());
        dto.setSuggestion(question.getSuggestion());
        dto.setCategory(question.getCategory());
        dto.setInformationPoint(question.getInformationPoint());
        dto.setImagePath(question.getImagePath());

        // Load answers for this question
        List<Answer> answers = answerRepository.findByQuestionId(question.getId());
        List<AnswerDto> answerDtos = answers.stream()
                .map(this::convertAnswerToDto)
                .collect(Collectors.toList());
        dto.setAnswers(answerDtos);
        return dto;
    }

    private AnswerDto convertAnswerToDto(Answer answer) {
        AnswerDto dto = new AnswerDto(
                answer.getId(),
                answer.getText(),
                answer.getNextQuestion() == null ? null : answer.getNextQuestion().getId(),
                answer.getEndMessage(),
                answer.getWeight()
        );
        // Set question ID
        if (answer.getQuestion() != null && answer.getQuestion().getId() != null) {
            dto.setQuestionId(answer.getQuestion().getId());
        }
        return dto;
    }
}


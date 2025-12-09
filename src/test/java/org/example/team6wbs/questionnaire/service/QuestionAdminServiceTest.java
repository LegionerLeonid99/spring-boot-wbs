package org.example.team6wbs.questionnaire.service;

import org.example.team6wbs.questionnaire.dto.AnswerDto;
import org.example.team6wbs.questionnaire.dto.QuestionDto;
import org.example.team6wbs.questionnaire.entity.Answer;
import org.example.team6wbs.questionnaire.entity.Question;
import org.example.team6wbs.questionnaire.entity.QuestionCategory;
import org.example.team6wbs.questionnaire.repository.AnswerRepository;
import org.example.team6wbs.questionnaire.repository.QuestionsRepository;
import org.example.team6wbs.questionnaire.repository.SessionAnswerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuestionAdminServiceTest {

    @Mock
    private QuestionsRepository questionsRepository;

    @Mock
    private AnswerRepository answerRepository;

    @Mock
    private SessionAnswerRepository sessionAnswerRepository;

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private QuestionAdminService questionAdminService;

    private Question testQuestion;
    private Answer testAnswer;
    private QuestionDto testQuestionDto;

    @BeforeEach
    void setUp() {
        testQuestion = new Question();
        testQuestion.setId(1L);
        testQuestion.setText("Test Question?");
        testQuestion.setIsFirstQuestion(false);
        testQuestion.setCategory("ABO");
        testQuestion.setSuggestion("Test suggestion");
        testQuestion.setInformationPoint("Test info point");
        testQuestion.setImagePath("/images/questions/test.jpg");

        testAnswer = new Answer();
        testAnswer.setId(1L);
        testAnswer.setText("Test Answer");
        testAnswer.setQuestion(testQuestion);
        testAnswer.setWeight(10L);
        testAnswer.setEndMessage("End message");

        testQuestionDto = new QuestionDto(1L, "Test Question?");
        testQuestionDto.setIsFirstQuestion(false);
        testQuestionDto.setCategory("ABO");
        testQuestionDto.setSuggestion("Test suggestion");
        testQuestionDto.setInformationPoint("Test info point");
        testQuestionDto.setImagePath("/images/questions/test.jpg");
    }

    @Test
    void getAllQuestions_ShouldReturnAllQuestions() {
        // Given
        List<Question> questions = List.of(testQuestion);
        when(questionsRepository.findAll()).thenReturn(questions);
        when(answerRepository.findByQuestionId(1L)).thenReturn(new ArrayList<>());

        // When
        List<QuestionDto> result = questionAdminService.getAllQuestions();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testQuestion.getId(), result.get(0).getId());
        assertEquals(testQuestion.getText(), result.get(0).getText());
        verify(questionsRepository).findAll();
    }

    @Test
    void getAllQuestions_ShouldReturnEmptyListWhenNoQuestions() {
        // Given
        when(questionsRepository.findAll()).thenReturn(new ArrayList<>());

        // When
        List<QuestionDto> result = questionAdminService.getAllQuestions();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getQuestionsByCategory_WithValidCategory_ShouldReturnFilteredQuestions() {
        // Given
        QuestionCategory category = QuestionCategory.ABO;
        List<Question> questions = List.of(testQuestion);
        when(questionsRepository.findByCategory("ABO")).thenReturn(questions);
        when(answerRepository.findByQuestionId(1L)).thenReturn(new ArrayList<>());

        // When
        List<QuestionDto> result = questionAdminService.getQuestionsByCategory(category);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("ABO", result.get(0).getCategory());
        verify(questionsRepository).findByCategory("ABO");
    }

    @Test
    void getQuestionsByCategory_WithNullCategory_ShouldReturnAllQuestions() {
        // Given
        List<Question> questions = List.of(testQuestion);
        when(questionsRepository.findAll()).thenReturn(questions);
        when(answerRepository.findByQuestionId(1L)).thenReturn(new ArrayList<>());

        // When
        List<QuestionDto> result = questionAdminService.getQuestionsByCategory(null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(questionsRepository).findAll();
        verify(questionsRepository, never()).findByCategory(anyString());
    }

    @Test
    void getQuestionById_ShouldReturnQuestion() {
        // Given
        Long questionId = 1L;
        when(questionsRepository.findById(questionId)).thenReturn(Optional.of(testQuestion));
        when(answerRepository.findByQuestionId(questionId)).thenReturn(new ArrayList<>());

        // When
        QuestionDto result = questionAdminService.getQuestionById(questionId);

        // Then
        assertNotNull(result);
        assertEquals(questionId, result.getId());
        assertEquals(testQuestion.getText(), result.getText());
        verify(questionsRepository).findById(questionId);
    }

    @Test
    void getQuestionById_ShouldThrowExceptionWhenNotFound() {
        // Given
        Long questionId = 999L;
        when(questionsRepository.findById(questionId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> questionAdminService.getQuestionById(questionId));
    }

    @Test
    void createQuestion_ShouldCreateNewQuestion() {
        // Given
        QuestionDto inputDto = new QuestionDto(null, "New Question?");
        inputDto.setIsFirstQuestion(true);
        inputDto.setCategory("ABO");
        inputDto.setSuggestion("New suggestion");

        Question savedQuestion = new Question();
        savedQuestion.setId(2L);
        savedQuestion.setText("New Question?");
        savedQuestion.setIsFirstQuestion(true);
        savedQuestion.setCategory("ABO");

        when(questionsRepository.save(any(Question.class))).thenReturn(savedQuestion);
        when(answerRepository.findByQuestionId(2L)).thenReturn(new ArrayList<>());

        // When
        QuestionDto result = questionAdminService.createQuestion(inputDto);

        // Then
        assertNotNull(result);
        assertEquals(savedQuestion.getId(), result.getId());
        assertEquals("New Question?", result.getText());
        verify(questionsRepository).save(any(Question.class));
    }

    @Test
    void createQuestion_WithNullIsFirstQuestion_ShouldDefaultToFalse() {
        // Given
        QuestionDto inputDto = new QuestionDto(null, "New Question?");
        inputDto.setIsFirstQuestion(null);

        Question savedQuestion = new Question();
        savedQuestion.setId(2L);
        savedQuestion.setText("New Question?");
        savedQuestion.setIsFirstQuestion(false);

        when(questionsRepository.save(any(Question.class))).thenReturn(savedQuestion);
        when(answerRepository.findByQuestionId(2L)).thenReturn(new ArrayList<>());

        // When
        QuestionDto result = questionAdminService.createQuestion(inputDto);

        // Then
        assertNotNull(result);
        assertFalse(result.getIsFirstQuestion());
    }

    @Test
    void createQuestion_WithInvalidCategory_ShouldSetAsString() {
        // Given
        QuestionDto inputDto = new QuestionDto(null, "New Question?");
        inputDto.setCategory("INVALID_CATEGORY");

        Question savedQuestion = new Question();
        savedQuestion.setId(2L);
        savedQuestion.setText("New Question?");
        savedQuestion.setCategory("INVALID_CATEGORY");

        when(questionsRepository.save(any(Question.class))).thenReturn(savedQuestion);
        when(answerRepository.findByQuestionId(2L)).thenReturn(new ArrayList<>());

        // When
        QuestionDto result = questionAdminService.createQuestion(inputDto);

        // Then
        assertNotNull(result);
        verify(questionsRepository).save(any(Question.class));
    }

    @Test
    void updateQuestion_ShouldUpdateExistingQuestion() {
        // Given
        Long questionId = 1L;
        QuestionDto updateDto = new QuestionDto(questionId, "Updated Question?");
        updateDto.setIsFirstQuestion(true);
        updateDto.setCategory("RH");
        updateDto.setSuggestion("Updated suggestion");
        updateDto.setImagePath("/images/questions/updated.jpg");

        when(questionsRepository.findById(questionId)).thenReturn(Optional.of(testQuestion));
        when(questionsRepository.save(any(Question.class))).thenReturn(testQuestion);
        when(answerRepository.findByQuestionId(questionId)).thenReturn(new ArrayList<>());

        // When
        QuestionDto result = questionAdminService.updateQuestion(questionId, updateDto);

        // Then
        assertNotNull(result);
        verify(questionsRepository).findById(questionId);
        verify(questionsRepository).save(any(Question.class));
    }

    @Test
    void updateQuestion_ShouldThrowExceptionWhenNotFound() {
        // Given
        Long questionId = 999L;
        QuestionDto updateDto = new QuestionDto(questionId, "Updated Question?");
        when(questionsRepository.findById(questionId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> questionAdminService.updateQuestion(questionId, updateDto));
    }

    @Test
    void updateQuestion_WithNullCategory_ShouldSetCategoryToNull() {
        // Given
        Long questionId = 1L;
        QuestionDto updateDto = new QuestionDto(questionId, "Updated Question?");
        updateDto.setCategory(null);

        when(questionsRepository.findById(questionId)).thenReturn(Optional.of(testQuestion));
        when(questionsRepository.save(any(Question.class))).thenReturn(testQuestion);
        when(answerRepository.findByQuestionId(questionId)).thenReturn(new ArrayList<>());

        // When
        questionAdminService.updateQuestion(questionId, updateDto);

        // Then
        verify(questionsRepository).save(any(Question.class));
    }

    @Test
    void deleteQuestion_ShouldDeleteQuestionAndRelatedData() {
        // Given
        Long questionId = 1L;
        List<Answer> answers = List.of(testAnswer);

        when(questionsRepository.findById(questionId)).thenReturn(Optional.of(testQuestion));
        when(answerRepository.findByQuestionId(questionId)).thenReturn(answers);
        when(fileStorageService.deleteFile(anyString())).thenReturn(true);
        doNothing().when(answerRepository).unlinkNextQuestionByNextQuestionId(questionId);
        doNothing().when(sessionAnswerRepository).deleteByAnswerId(anyLong());
        doNothing().when(sessionAnswerRepository).deleteByQuestionId(questionId);
        doNothing().when(answerRepository).deleteById(anyLong());
        doNothing().when(questionsRepository).deleteById(questionId);

        // When
        questionAdminService.deleteQuestion(questionId);

        // Then
        verify(fileStorageService).deleteFile(testQuestion.getImagePath());
        verify(answerRepository).unlinkNextQuestionByNextQuestionId(questionId);
        verify(sessionAnswerRepository).deleteByAnswerId(testAnswer.getId());
        verify(sessionAnswerRepository).deleteByQuestionId(questionId);
        verify(answerRepository).deleteById(testAnswer.getId());
        verify(questionsRepository).deleteById(questionId);
    }

    @Test
    void deleteQuestion_WithoutImage_ShouldNotCallFileStorageService() {
        // Given
        Long questionId = 1L;
        testQuestion.setImagePath(null);
        List<Answer> answers = List.of(testAnswer);

        when(questionsRepository.findById(questionId)).thenReturn(Optional.of(testQuestion));
        when(answerRepository.findByQuestionId(questionId)).thenReturn(answers);
        doNothing().when(answerRepository).unlinkNextQuestionByNextQuestionId(questionId);
        doNothing().when(sessionAnswerRepository).deleteByAnswerId(anyLong());
        doNothing().when(sessionAnswerRepository).deleteByQuestionId(questionId);
        doNothing().when(answerRepository).deleteById(anyLong());
        doNothing().when(questionsRepository).deleteById(questionId);

        // When
        questionAdminService.deleteQuestion(questionId);

        // Then
        verify(fileStorageService, never()).deleteFile(anyString());
        verify(questionsRepository).deleteById(questionId);
    }

    @Test
    void deleteQuestion_WithNoAnswers_ShouldStillDeleteQuestion() {
        // Given
        Long questionId = 1L;
        when(questionsRepository.findById(questionId)).thenReturn(Optional.of(testQuestion));
        when(answerRepository.findByQuestionId(questionId)).thenReturn(new ArrayList<>());
        doNothing().when(answerRepository).unlinkNextQuestionByNextQuestionId(questionId);
        doNothing().when(sessionAnswerRepository).deleteByQuestionId(questionId);
        doNothing().when(questionsRepository).deleteById(questionId);

        // When
        questionAdminService.deleteQuestion(questionId);

        // Then
        verify(questionsRepository).deleteById(questionId);
        verify(answerRepository, never()).deleteById(anyLong());
    }

    @Test
    void createAnswer_ShouldCreateNewAnswer() {
        // Given
        Long questionId = 1L;
        AnswerDto inputDto = new AnswerDto(null, "New Answer", 2L, "End message", 15L);

        Question nextQuestion = new Question();
        nextQuestion.setId(2L);

        Answer savedAnswer = new Answer();
        savedAnswer.setId(2L);
        savedAnswer.setText("New Answer");
        savedAnswer.setQuestion(testQuestion);
        savedAnswer.setNextQuestion(nextQuestion);
        savedAnswer.setWeight(15L);

        when(questionsRepository.findById(questionId)).thenReturn(Optional.of(testQuestion));
        when(questionsRepository.findById(2L)).thenReturn(Optional.of(nextQuestion));
        when(answerRepository.save(any(Answer.class))).thenReturn(savedAnswer);

        // When
        AnswerDto result = questionAdminService.createAnswer(questionId, inputDto);

        // Then
        assertNotNull(result);
        assertEquals(savedAnswer.getId(), result.getId());
        assertEquals("New Answer", result.getText());
        verify(answerRepository).save(any(Answer.class));
    }

    @Test
    void createAnswer_WithoutNextQuestion_ShouldCreateAnswerWithoutNextQuestion() {
        // Given
        Long questionId = 1L;
        AnswerDto inputDto = new AnswerDto(null, "New Answer", null, null, 15L);

        Answer savedAnswer = new Answer();
        savedAnswer.setId(2L);
        savedAnswer.setText("New Answer");
        savedAnswer.setQuestion(testQuestion);
        savedAnswer.setNextQuestion(null);

        when(questionsRepository.findById(questionId)).thenReturn(Optional.of(testQuestion));
        when(answerRepository.save(any(Answer.class))).thenReturn(savedAnswer);

        // When
        AnswerDto result = questionAdminService.createAnswer(questionId, inputDto);

        // Then
        assertNotNull(result);
        assertNull(result.getNextQuestionId());
        verify(questionsRepository, never()).findById(2L);
    }

    @Test
    void createAnswer_ShouldThrowExceptionWhenQuestionNotFound() {
        // Given
        Long questionId = 999L;
        AnswerDto inputDto = new AnswerDto(null, "New Answer", null, null, 15L);
        when(questionsRepository.findById(questionId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> questionAdminService.createAnswer(questionId, inputDto));
    }

    @Test
    void createAnswer_ShouldThrowExceptionWhenNextQuestionNotFound() {
        // Given
        Long questionId = 1L;
        AnswerDto inputDto = new AnswerDto(null, "New Answer", 999L, null, 15L);
        when(questionsRepository.findById(questionId)).thenReturn(Optional.of(testQuestion));
        when(questionsRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> questionAdminService.createAnswer(questionId, inputDto));
    }

    @Test
    void updateAnswer_ShouldUpdateExistingAnswer() {
        // Given
        Long answerId = 1L;
        AnswerDto updateDto = new AnswerDto(answerId, "Updated Answer", 3L, "Updated end message", 20L);

        Question nextQuestion = new Question();
        nextQuestion.setId(3L);

        when(answerRepository.findById(answerId)).thenReturn(Optional.of(testAnswer));
        when(questionsRepository.findById(3L)).thenReturn(Optional.of(nextQuestion));
        when(answerRepository.save(any(Answer.class))).thenReturn(testAnswer);

        // When
        AnswerDto result = questionAdminService.updateAnswer(answerId, updateDto);

        // Then
        assertNotNull(result);
        verify(answerRepository).findById(answerId);
        verify(answerRepository).save(any(Answer.class));
    }

    @Test
    void updateAnswer_WithNullNextQuestion_ShouldSetNextQuestionToNull() {
        // Given
        Long answerId = 1L;
        AnswerDto updateDto = new AnswerDto(answerId, "Updated Answer", null, null, 20L);

        when(answerRepository.findById(answerId)).thenReturn(Optional.of(testAnswer));
        when(answerRepository.save(any(Answer.class))).thenReturn(testAnswer);

        // When
        questionAdminService.updateAnswer(answerId, updateDto);

        // Then
        verify(answerRepository).save(any(Answer.class));
        verify(questionsRepository, never()).findById(anyLong());
    }

    @Test
    void updateAnswer_ShouldThrowExceptionWhenAnswerNotFound() {
        // Given
        Long answerId = 999L;
        AnswerDto updateDto = new AnswerDto(answerId, "Updated Answer", null, null, 20L);
        when(answerRepository.findById(answerId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> questionAdminService.updateAnswer(answerId, updateDto));
    }

    @Test
    void deleteAnswer_ShouldDeleteAnswerAndSessionAnswers() {
        // Given
        Long answerId = 1L;
        doNothing().when(sessionAnswerRepository).deleteByAnswerId(answerId);
        doNothing().when(answerRepository).deleteById(answerId);

        // When
        questionAdminService.deleteAnswer(answerId);

        // Then
        verify(sessionAnswerRepository).deleteByAnswerId(answerId);
        verify(answerRepository).deleteById(answerId);
    }

    @Test
    void getAnswerById_ShouldReturnAnswer() {
        // Given
        Long answerId = 1L;
        when(answerRepository.findById(answerId)).thenReturn(Optional.of(testAnswer));

        // When
        AnswerDto result = questionAdminService.getAnswerById(answerId);

        // Then
        assertNotNull(result);
        assertEquals(answerId, result.getId());
        assertEquals(testAnswer.getText(), result.getText());
        assertEquals(testQuestion.getId(), result.getQuestionId());
        verify(answerRepository).findById(answerId);
    }

    @Test
    void getAnswerById_ShouldThrowExceptionWhenNotFound() {
        // Given
        Long answerId = 999L;
        when(answerRepository.findById(answerId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> questionAdminService.getAnswerById(answerId));
    }

    @Test
    void getAllQuestionsForDropdown_ShouldReturnAllQuestions() {
        // Given
        List<Question> questions = List.of(testQuestion);
        when(questionsRepository.findAll()).thenReturn(questions);
        when(answerRepository.findByQuestionId(1L)).thenReturn(new ArrayList<>());

        // When
        List<QuestionDto> result = questionAdminService.getAllQuestionsForDropdown();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(questionsRepository).findAll();
    }

    @Test
    void getQuestionsForDropdownByCategory_WithValidCategory_ShouldReturnFilteredQuestions() {
        // Given
        QuestionCategory category = QuestionCategory.RH;
        List<Question> questions = List.of(testQuestion);
        when(questionsRepository.findByCategory("RH")).thenReturn(questions);
        when(answerRepository.findByQuestionId(1L)).thenReturn(new ArrayList<>());

        // When
        List<QuestionDto> result = questionAdminService.getQuestionsForDropdownByCategory(category);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(questionsRepository).findByCategory("RH");
    }

    @Test
    void getQuestionsForDropdownByCategory_WithNullCategory_ShouldReturnAllQuestions() {
        // Given
        List<Question> questions = List.of(testQuestion);
        when(questionsRepository.findAll()).thenReturn(questions);
        when(answerRepository.findByQuestionId(1L)).thenReturn(new ArrayList<>());

        // When
        List<QuestionDto> result = questionAdminService.getQuestionsForDropdownByCategory(null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(questionsRepository).findAll();
    }


    @Test
    void getQuestionsForDropdownByCategoryExcluding_WithNullExcludeId_ShouldReturnAll() {
        // Given
        QuestionCategory category = QuestionCategory.ABO;
        List<Question> questions = List.of(testQuestion);
        when(questionsRepository.findByCategory("ABO")).thenReturn(questions);
        when(answerRepository.findByQuestionId(1L)).thenReturn(new ArrayList<>());

        // When
        List<QuestionDto> result = questionAdminService.getQuestionsForDropdownByCategoryExcluding(category, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void convertToDto_ShouldIncludeAnswers() {
        // Given
        Long questionId = 1L;
        List<Answer> answers = List.of(testAnswer);
        when(questionsRepository.findById(questionId)).thenReturn(Optional.of(testQuestion));
        when(answerRepository.findByQuestionId(questionId)).thenReturn(answers);

        // When
        QuestionDto result = questionAdminService.getQuestionById(questionId);

        // Then
        assertNotNull(result);
        assertNotNull(result.getAnswers());
        assertEquals(1, result.getAnswers().size());
        assertEquals(testAnswer.getId(), result.getAnswers().get(0).getId());
    }
}


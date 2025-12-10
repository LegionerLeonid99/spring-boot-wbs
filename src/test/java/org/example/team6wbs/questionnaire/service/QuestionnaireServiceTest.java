package org.example.team6wbs.questionnaire.service;

import org.example.team6wbs.login.entity.User;
import org.example.team6wbs.questionnaire.dto.QuestionDto;
import org.example.team6wbs.questionnaire.dto.QuestionSummaryDto;
import org.example.team6wbs.questionnaire.entity.Answer;
import org.example.team6wbs.questionnaire.entity.Question;
import org.example.team6wbs.questionnaire.entity.Session;
import org.example.team6wbs.questionnaire.entity.SessionAnswer;
import org.example.team6wbs.questionnaire.repository.AnswerRepository;
import org.example.team6wbs.questionnaire.repository.QuestionsRepository;
import org.example.team6wbs.questionnaire.repository.SessionAnswerRepository;
import org.example.team6wbs.questionnaire.repository.SessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuestionnaireServiceTest {

    @Mock
    private QuestionsRepository questionsRepository;

    @Mock
    private AnswerRepository answerRepository;

    @Mock
    private SessionRepository sessionRepository;

    @Mock
    private SessionAnswerRepository sessionAnswerRepository;

    @InjectMocks
    private QuestionnaireService questionnaireService;

    private User testUser;
    private Question testQuestion;
    private Answer testAnswer;
    private Session testSession;
    private SessionAnswer testSessionAnswer;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");

        testQuestion = new Question();
        testQuestion.setId(1L);
        testQuestion.setText("Test Question?");
        testQuestion.setIsFirstQuestion(true);
        testQuestion.setCategory("ABO");

        testAnswer = new Answer();
        testAnswer.setId(1L);
        testAnswer.setText("Test Answer");
        testAnswer.setQuestion(testQuestion);
        testAnswer.setWeight(10L);

        testSession = new Session(Session.SessionType.PATIENT_CASE);
        testSession.setId(1L);
        testSession.setUser(testUser);
        testSession.setIsCompleted(false);

        testSessionAnswer = new SessionAnswer(testSession, testQuestion, testAnswer);
        testSessionAnswer.setId(1L);
        testSessionAnswer.setAnsweredAt(LocalDateTime.now());
    }

    @Test
    void getFirstQuestion_ShouldReturnFirstQuestion() {
        // Given
        when(questionsRepository.findByIsFirstQuestionTrue())
                .thenReturn(Optional.of(testQuestion));
        when(answerRepository.findByQuestionId(1L))
                .thenReturn(List.of(testAnswer));

        // When
        QuestionDto result = questionnaireService.getFirstQuestion();

        // Then
        assertNotNull(result);
        assertEquals(testQuestion.getId(), result.getId());
        assertEquals(testQuestion.getText(), result.getText());
        assertEquals(1, result.getAnswers().size());
        verify(questionsRepository).findByIsFirstQuestionTrue();
    }

    @Test
    void getFirstQuestion_ShouldThrowExceptionWhenNotFound() {
        // Given
        when(questionsRepository.findByIsFirstQuestionTrue())
                .thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> questionnaireService.getFirstQuestion());
    }

    @Test
    void getFirstQuestionByCategory_ShouldReturnFirstQuestionForCategory() {
        // Given
        String category = "ABO";
        when(questionsRepository.findByCategory(category))
                .thenReturn(List.of(testQuestion));
        when(answerRepository.findByQuestionId(1L))
                .thenReturn(List.of(testAnswer));

        // When
        QuestionDto result = questionnaireService.getFirstQuestionByCategory(category);

        // Then
        assertNotNull(result);
        assertEquals(category, result.getCategory());
        verify(questionsRepository).findByCategory(category);
    }

    @Test
    void getFirstQuestionByCategory_WithNullCategory_ShouldReturnFirstQuestion() {
        // Given
        when(questionsRepository.findByIsFirstQuestionTrue())
                .thenReturn(Optional.of(testQuestion));
        when(answerRepository.findByQuestionId(1L))
                .thenReturn(List.of(testAnswer));

        // When
        QuestionDto result = questionnaireService.getFirstQuestionByCategory(null);

        // Then
        assertNotNull(result);
        verify(questionsRepository).findByIsFirstQuestionTrue();
    }

    @Test
    void getQuestionById_ShouldReturnQuestion() {
        // Given
        Long questionId = 1L;
        when(questionsRepository.findById(questionId))
                .thenReturn(Optional.of(testQuestion));
        when(answerRepository.findByQuestionId(questionId))
                .thenReturn(List.of(testAnswer));

        // When
        QuestionDto result = questionnaireService.getQuestionById(questionId);

        // Then
        assertNotNull(result);
        assertEquals(questionId, result.getId());
        verify(questionsRepository).findById(questionId);
    }

    @Test
    void getQuestionById_ShouldThrowExceptionWhenNotFound() {
        // Given
        Long questionId = 999L;
        when(questionsRepository.findById(questionId))
                .thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> questionnaireService.getQuestionById(questionId));
    }

    @Test
    void saveAnswerForQuestion_ShouldCreateNewAnswer() {
        // Given
        Long sessionId = 1L;
        Long questionId = 1L;
        Long answerId = 1L;

        when(sessionRepository.findById(sessionId))
                .thenReturn(Optional.of(testSession));
        when(questionsRepository.findById(questionId))
                .thenReturn(Optional.of(testQuestion));
        when(answerRepository.findById(answerId))
                .thenReturn(Optional.of(testAnswer));
        when(sessionAnswerRepository.findBySessionAndQuestion(sessionId, questionId))
                .thenReturn(Optional.empty());

        // When
        questionnaireService.saveAnswerForQuestion(sessionId, questionId, answerId);

        // Then
        verify(sessionAnswerRepository).findBySessionAndQuestion(sessionId, questionId);
        verify(sessionAnswerRepository).save(any(SessionAnswer.class));
    }

    @Test
    void saveAnswerForQuestion_ShouldUpdateExistingAnswer() {
        // Given
        Long sessionId = 1L;
        Long questionId = 1L;
        Long answerId = 2L;

        Answer newAnswer = new Answer();
        newAnswer.setId(2L);
        newAnswer.setText("Updated Answer");

        when(sessionRepository.findById(sessionId))
                .thenReturn(Optional.of(testSession));
        when(questionsRepository.findById(questionId))
                .thenReturn(Optional.of(testQuestion));
        when(answerRepository.findById(answerId))
                .thenReturn(Optional.of(newAnswer));
        when(sessionAnswerRepository.findBySessionAndQuestion(sessionId, questionId))
                .thenReturn(Optional.of(testSessionAnswer));

        // When
        questionnaireService.saveAnswerForQuestion(sessionId, questionId, answerId);

        // Then
        verify(sessionAnswerRepository).save(testSessionAnswer);
        assertEquals(newAnswer.getId(), testSessionAnswer.getAnswer().getId());
    }

    @Test
    void createSession_ShouldCreateNewSession() {
        // Given
        Session.SessionType sessionType = Session.SessionType.PATIENT_CASE;
        when(sessionRepository.save(any(Session.class)))
                .thenAnswer(invocation -> {
                    Session session = invocation.getArgument(0);
                    session.setId(1L);
                    return session;
                });

        // When
        Session result = questionnaireService.createSession(sessionType, testUser);

        // Then
        assertNotNull(result);
        assertEquals(sessionType, result.getSessionType());
        assertEquals(testUser, result.getUser());
        verify(sessionRepository).save(any(Session.class));
    }

    @Test
    void createSession_WithInitialWeight_ShouldCreateSessionWithWeight() {
        // Given
        Session.SessionType sessionType = Session.SessionType.PATIENT_CASE;
        Long initialWeight = 50L;
        when(sessionRepository.save(any(Session.class)))
                .thenAnswer(invocation -> {
                    Session session = invocation.getArgument(0);
                    session.setId(1L);
                    return session;
                });

        // When
        Session result = questionnaireService.createSession(sessionType, initialWeight, testUser);

        // Then
        assertNotNull(result);
        assertEquals(initialWeight, result.getInitialWeight());
        verify(sessionRepository).save(any(Session.class));
    }

    @Test
    void getSession_ShouldReturnSession() {
        // Given
        Long sessionId = 1L;
        when(sessionRepository.findById(sessionId))
                .thenReturn(Optional.of(testSession));

        // When
        Session result = questionnaireService.getSession(sessionId);

        // Then
        assertNotNull(result);
        assertEquals(sessionId, result.getId());
        verify(sessionRepository).findById(sessionId);
    }

    @Test
    void getSession_ShouldThrowExceptionWhenNotFound() {
        // Given
        Long sessionId = 999L;
        when(sessionRepository.findById(sessionId))
                .thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> questionnaireService.getSession(sessionId));
    }

    @Test
    void getSessionAnswers_ShouldReturnListOfAnswers() {
        // Given
        Long sessionId = 1L;
        List<SessionAnswer> expectedAnswers = List.of(testSessionAnswer);
        when(sessionAnswerRepository.findBySessionId(sessionId))
                .thenReturn(expectedAnswers);

        // When
        List<SessionAnswer> result = questionnaireService.getSessionAnswers(sessionId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(sessionAnswerRepository).findBySessionId(sessionId);
    }

    @Test
    void removeLastAnswer_ShouldCallRepository() {
        // Given
        Long sessionId = 1L;
        doNothing().when(sessionAnswerRepository).removeLastAnswerBySessionId(sessionId);

        // When
        questionnaireService.removeLastAnswer(sessionId);

        // Then
        verify(sessionAnswerRepository).removeLastAnswerBySessionId(sessionId);
    }

    @Test
    void getNextQuestion_ShouldReturnNextQuestion() {
        // Given
        Long answerId = 1L;
        Long sessionId = 1L;
        Question nextQuestion = new Question();
        nextQuestion.setId(2L);
        nextQuestion.setText("Next Question");

        Answer answerWithNext = new Answer();
        answerWithNext.setId(answerId);
        answerWithNext.setQuestion(testQuestion);
        answerWithNext.setNextQuestion(nextQuestion);

        when(answerRepository.findById(answerId))
                .thenReturn(Optional.of(answerWithNext));
        when(questionsRepository.findById(testQuestion.getId()))
                .thenReturn(Optional.of(testQuestion));
        when(sessionRepository.findById(sessionId))
                .thenReturn(Optional.of(testSession));
        when(questionsRepository.findById(nextQuestion.getId()))
                .thenReturn(Optional.of(nextQuestion));
        when(answerRepository.findByQuestionId(nextQuestion.getId()))
                .thenReturn(new ArrayList<>());
        when(sessionAnswerRepository.findBySessionAndQuestion(sessionId, nextQuestion.getId()))
                .thenReturn(Optional.empty());

        // When
        QuestionDto result = questionnaireService.getNextQuestion(answerId, sessionId);

        // Then
        assertNotNull(result);
        assertEquals(nextQuestion.getId(), result.getId());
        verify(questionsRepository).findById(nextQuestion.getId());
    }

    @Test
    void getNextQuestion_WithNoNextQuestion_ShouldReturnNull() {
        // Given
        Long answerId = 1L;
        Long sessionId = 1L;

        Answer answerWithoutNext = new Answer();
        answerWithoutNext.setId(answerId);
        answerWithoutNext.setQuestion(testQuestion);
        answerWithoutNext.setNextQuestion(null);

        when(answerRepository.findById(answerId))
                .thenReturn(Optional.of(answerWithoutNext));
        when(questionsRepository.findById(testQuestion.getId()))
                .thenReturn(Optional.of(testQuestion));
        when(sessionRepository.findById(sessionId))
                .thenReturn(Optional.of(testSession));

        // When
        QuestionDto result = questionnaireService.getNextQuestion(answerId, sessionId);

        // Then
        assertNull(result);
        assertTrue(testSession.getIsCompleted());
        verify(sessionRepository).save(testSession);
    }

    @Test
    void getNextQuestion_WithCategoryFilter_ShouldFilterByCategory() {
        // Given
        Long answerId = 1L;
        Long sessionId = 1L;
        String category = "ABO";

        Question nextQuestion = new Question();
        nextQuestion.setId(2L);
        nextQuestion.setText("Next Question");
        nextQuestion.setCategory("ABO");

        Answer answerWithNext = new Answer();
        answerWithNext.setId(answerId);
        answerWithNext.setQuestion(testQuestion);
        answerWithNext.setNextQuestion(nextQuestion);

        when(answerRepository.findById(answerId))
                .thenReturn(Optional.of(answerWithNext));
        when(questionsRepository.findById(testQuestion.getId()))
                .thenReturn(Optional.of(testQuestion));
        when(sessionRepository.findById(sessionId))
                .thenReturn(Optional.of(testSession));
        when(questionsRepository.findById(nextQuestion.getId()))
                .thenReturn(Optional.of(nextQuestion));
        when(answerRepository.findByQuestionId(nextQuestion.getId()))
                .thenReturn(new ArrayList<>());
        when(sessionAnswerRepository.findBySessionAndQuestion(sessionId, nextQuestion.getId()))
                .thenReturn(Optional.empty());

        // When
        QuestionDto result = questionnaireService.getNextQuestion(answerId, sessionId, category);

        // Then
        assertNotNull(result);
        assertEquals(category, result.getCategory());
    }

    @Test
    void getCurrentQuestionForSession_WithNoAnswers_ShouldReturnFirstQuestion() {
        // Given
        Long sessionId = 1L;
        when(sessionRepository.findById(sessionId))
                .thenReturn(Optional.of(testSession));
        when(sessionAnswerRepository.findLastBySessionId(sessionId))
                .thenReturn(Optional.empty());
        when(questionsRepository.findByIsFirstQuestionTrue())
                .thenReturn(Optional.of(testQuestion));
        when(answerRepository.findByQuestionId(1L))
                .thenReturn(List.of(testAnswer));

        // When
        QuestionDto result = questionnaireService.getCurrentQuestionForSession(sessionId);

        // Then
        assertNotNull(result);
        assertEquals(testQuestion.getId(), result.getId());
        verify(questionsRepository).findByIsFirstQuestionTrue();
    }

    @Test
    void getCurrentQuestionForSession_WithCompletedSession_ShouldReturnNull() {
        // Given
        Long sessionId = 1L;
        testSession.setIsCompleted(true);
        when(sessionRepository.findById(sessionId))
                .thenReturn(Optional.of(testSession));

        // When
        QuestionDto result = questionnaireService.getCurrentQuestionForSession(sessionId);

        // Then
        assertNull(result);
    }

    @Test
    void hasPreviousQuestion_ShouldReturnTrueWhenAnswerExists() {
        // Given
        Long sessionId = 1L;
        when(sessionAnswerRepository.findLastBySessionId(sessionId))
                .thenReturn(Optional.of(testSessionAnswer));

        // When
        boolean result = questionnaireService.hasPreviousQuestion(sessionId);

        // Then
        assertTrue(result);
    }

    @Test
    void hasPreviousQuestion_ShouldReturnFalseWhenNoAnswerExists() {
        // Given
        Long sessionId = 1L;
        when(sessionAnswerRepository.findLastBySessionId(sessionId))
                .thenReturn(Optional.empty());

        // When
        boolean result = questionnaireService.hasPreviousQuestion(sessionId);

        // Then
        assertFalse(result);
    }

    @Test
    void getQuestionSummary_ShouldReturnOrderedSummaries() {
        // Given
        Long sessionId = 1L;
        List<SessionAnswer> sessionAnswers = List.of(testSessionAnswer);

        when(sessionAnswerRepository.findBySessionId(sessionId))
                .thenReturn(sessionAnswers);
        when(questionsRepository.findById(testQuestion.getId()))
                .thenReturn(Optional.of(testQuestion));
        when(answerRepository.findById(testAnswer.getId()))
                .thenReturn(Optional.of(testAnswer));

        // When
        List<QuestionSummaryDto> result = questionnaireService.getQuestionSummary(sessionId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        QuestionSummaryDto summary = result.get(0);
        assertEquals(testQuestion.getId(), summary.getQuestionId());
        assertEquals(testAnswer.getId(), summary.getAnswerId());
        assertEquals(1, summary.getQuestionOrder());
    }

    @Test
    void removeAnswerForQuestion_ShouldDeleteWhenExists() {
        // Given
        Long sessionId = 1L;
        Long questionId = 1L;
        when(sessionAnswerRepository.findBySessionAndQuestion(sessionId, questionId))
                .thenReturn(Optional.of(testSessionAnswer));
        doNothing().when(sessionAnswerRepository).deleteById(testSessionAnswer.getId());

        // When
        questionnaireService.removeAnswerForQuestion(sessionId, questionId);

        // Then
        verify(sessionAnswerRepository).deleteById(testSessionAnswer.getId());
    }

    @Test
    void removeAnswerForQuestion_ShouldNotDeleteWhenNotExists() {
        // Given
        Long sessionId = 1L;
        Long questionId = 1L;
        when(sessionAnswerRepository.findBySessionAndQuestion(sessionId, questionId))
                .thenReturn(Optional.empty());

        // When
        questionnaireService.removeAnswerForQuestion(sessionId, questionId);

        // Then
        verify(sessionAnswerRepository, never()).deleteById(anyLong());
    }

    @Test
    void getSessionAnswerForQuestion_ShouldReturnAnswerWhenExists() {
        // Given
        Long sessionId = 1L;
        Long questionId = 1L;
        when(sessionAnswerRepository.findBySessionAndQuestion(sessionId, questionId))
                .thenReturn(Optional.of(testSessionAnswer));

        // When
        Optional<SessionAnswer> result = questionnaireService.getSessionAnswerForQuestion(sessionId, questionId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testSessionAnswer.getId(), result.get().getId());
    }

    @Test
    void updateSession_ShouldSaveAndReturnSession() {
        // Given
        when(sessionRepository.save(testSession))
                .thenReturn(testSession);

        // When
        Session result = questionnaireService.updateSession(testSession);

        // Then
        assertNotNull(result);
        verify(sessionRepository).save(testSession);
    }

    @Test
    void getPreviousQuestionForSession_ShouldReturnPreviousQuestion() {
        // Given
        Long sessionId = 1L;
        when(sessionAnswerRepository.findLastBySessionId(sessionId))
                .thenReturn(Optional.of(testSessionAnswer));
        when(answerRepository.findById(testAnswer.getId()))
                .thenReturn(Optional.of(testAnswer));
        when(questionsRepository.findById(testQuestion.getId()))
                .thenReturn(Optional.of(testQuestion));
        when(answerRepository.findByQuestionId(testQuestion.getId()))
                .thenReturn(List.of(testAnswer));
        when(sessionAnswerRepository.findBySessionAndQuestion(sessionId, testQuestion.getId()))
                .thenReturn(Optional.of(testSessionAnswer));

        // When
        QuestionDto result = questionnaireService.getPreviousQuestionForSession(sessionId);

        // Then
        assertNotNull(result);
        assertEquals(testQuestion.getId(), result.getId());
    }
}


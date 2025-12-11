package org.example.team6wbs.questionnaire.service;

import org.example.team6wbs.questionnaire.repository.AnswerRepository;
import org.example.team6wbs.questionnaire.repository.QuestionsRepository;
import org.example.team6wbs.questionnaire.repository.SessionAnswerRepository;
import org.example.team6wbs.questionnaire.repository.SessionRepository;
import org.example.team6wbs.questionnaire.repository.QuizResultRepository;
import org.example.team6wbs.questionnaire.dto.AnswerDto;
import org.example.team6wbs.questionnaire.dto.QuestionDto;
import org.example.team6wbs.questionnaire.dto.QuestionSummaryDto;
import org.example.team6wbs.questionnaire.entity.Answer;
import org.example.team6wbs.questionnaire.entity.Question;
import org.example.team6wbs.questionnaire.entity.Session;
import org.example.team6wbs.questionnaire.entity.SessionAnswer;
import org.example.team6wbs.questionnaire.entity.QuizResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Service
@Transactional
public class QuestionnaireService {

    private static final Logger log = LoggerFactory.getLogger(QuestionnaireService.class);

    private final QuestionsRepository questionsRepository;
    private final AnswerRepository answerRepository;
    private final SessionRepository sessionRepository;
    private final SessionAnswerRepository sessionAnswerRepository;
    private final QuizResultRepository quizResultRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public QuestionnaireService(
            QuestionsRepository questionsRepository,
            AnswerRepository answerRepository,
            SessionRepository sessionRepository,
            SessionAnswerRepository sessionAnswerRepository,
            QuizResultRepository quizResultRepository) {
        this.questionsRepository = questionsRepository;
        this.answerRepository = answerRepository;
        this.sessionRepository = sessionRepository;
        this.sessionAnswerRepository = sessionAnswerRepository;
        this.quizResultRepository = quizResultRepository;
    }

    public QuestionDto getFirstQuestion() {
        Question question = questionsRepository.findByIsFirstQuestionTrue()
                .orElseThrow(() -> new RuntimeException("No first question found"));
        return convertToDto(question);
    }

    public QuestionDto getFirstQuestionByCategory(String category) {
        if (category == null || category.isEmpty()) {
            return getFirstQuestion();
        }
        List<Question> questions = questionsRepository.findByCategory(category);
        Question firstQuestion = questions.stream()
                .filter(q -> q.getIsFirstQuestion() != null && q.getIsFirstQuestion())
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No first question found for category: " + category));
        return convertToDto(firstQuestion);
    }

    public QuestionDto getQuestionById(Long questionId) {
        Question question = questionsRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found: " + questionId));
        return convertToDto(question);
    }

    public void saveAnswerForQuestion(Long sessionId, Long questionId, Long answerId) {
        Session session = getSession(sessionId);
        Question question = questionsRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found: " + questionId));
        Answer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new RuntimeException("Answer not found: " + answerId));

        // Check if answer already exists for this question in this session
        Optional<SessionAnswer> existingAnswer = sessionAnswerRepository.findBySessionAndQuestion(sessionId, questionId);

        if (existingAnswer.isPresent()) {
            // Update existing answer
            SessionAnswer sessionAnswer = existingAnswer.get();
            sessionAnswer.setAnswer(answer);
            sessionAnswer.setAnsweredAt(java.time.LocalDateTime.now());
            sessionAnswerRepository.save(sessionAnswer);
        } else {
            // Create new answer
            SessionAnswer sessionAnswer = new SessionAnswer(session, question, answer);
            sessionAnswerRepository.save(sessionAnswer);
        }
    }

    public Answer getAnswerById(Long answerId) {
        return answerRepository.findById(answerId)
                .orElseThrow(() -> new RuntimeException("Answer not found: " + answerId));
    }

    public QuestionDto getNextQuestion(Long answerId, Long sessionId) {
        return getNextQuestion(answerId, sessionId, null);
    }

    public QuestionDto getNextQuestion(Long answerId, Long sessionId, String category) {
        Answer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new RuntimeException("Answer not found: " + answerId));

        // Load full question and next question objects
        Question question = questionsRepository.findById(answer.getQuestion().getId())
                .orElseThrow(() -> new RuntimeException("Question not found"));
        answer.setQuestion(question);

        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found: " + sessionId));

        // Get next question (answer should already be saved by controller)
        if (answer.getNextQuestion() != null && answer.getNextQuestion().getId() != null) {
            Question nextQuestion = questionsRepository.findById(answer.getNextQuestion().getId())
                    .orElse(null);
            if (nextQuestion == null) {
                // End of questionnaire
                session.setIsCompleted(true);
                sessionRepository.save(session);
                return null;
            }

            // Filter by category if provided
            if (category != null && !category.isEmpty() &&
                    (nextQuestion.getCategory() == null || !nextQuestion.getCategory().equalsIgnoreCase(category))) {
                // If the next question doesn't match the category, end the questionnaire
                session.setIsCompleted(true);
                sessionRepository.save(session);
                return null;
            }

            QuestionDto dto = convertToDto(nextQuestion);
            //Check if next question has a saved answer
            markSavedAnswer(dto, sessionId);
            return dto;
        } else {
            // End of questionnaire
            session.setIsCompleted(true);
            sessionRepository.save(session);
            return null;
        }
    }

    public Session createSession(Session.SessionType sessionType, org.example.team6wbs.login.entity.User user) {
        Session session = new Session(sessionType);
        session.setUser(user);
        return sessionRepository.save(session);
    }

    public Session createSession(Session.SessionType sessionType, Long initialWeight, org.example.team6wbs.login.entity.User user) {
        Session session = new Session(sessionType);
        session.setInitialWeight(initialWeight);
        session.setUser(user);
        return sessionRepository.save(session);
    }

    public List<Session> getSessionsByUser(org.example.team6wbs.login.entity.User user) {
        return sessionRepository.findByUserId(user.getId());
    }

    public List<Session> getAllEducationalSessions() {
        return sessionRepository.findBySessionType(Session.SessionType.EDUCATIONAL);
    }

    public Session getSession(Long sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found: " + sessionId));
    }

    public List<SessionAnswer> getSessionAnswers(Long sessionId) {
        return sessionAnswerRepository.findBySessionId(sessionId);
    }

    public void removeLastAnswer(Long sessionId) {
        sessionAnswerRepository.removeLastAnswerBySessionId(sessionId);
    }

    public SessionAnswer getLastAnswer(Long sessionId) {
        return sessionAnswerRepository.findLastBySessionId(sessionId)
                .orElseThrow(() -> new RuntimeException("No answers saved for session " + sessionId));
    }

    public QuestionDto getPreviousQuestionForSession(Long sessionId) {
        SessionAnswer lastAnswer = getLastAnswer(sessionId);
        Answer lastAnswerEntity = answerRepository.findById(lastAnswer.getAnswer().getId())
                .orElseThrow(() -> new RuntimeException("Answer not found"));

        Question previousQuestion = questionsRepository.findById(lastAnswerEntity.getQuestion().getId())
                .orElseThrow(() -> new RuntimeException("Question not found"));

        QuestionDto dto = convertToDto(previousQuestion);
        markSavedAnswer(dto, sessionId);
        return dto;
    }

    public QuestionDto getCurrentQuestionForSession(Long sessionId) {
        return getCurrentQuestionForSession(sessionId, null);
    }

    public QuestionDto getCurrentQuestionForSession(Long sessionId, String category) {
        Session session = getSession(sessionId);
        if (session.getIsCompleted() != null && session.getIsCompleted()) {
            return null;
        }
        SessionAnswer lastAnswer = sessionAnswerRepository.findLastBySessionId(sessionId).orElse(null);
        if (lastAnswer == null) {
            // Get first question, filtered by category if provided
            if (category != null && !category.isEmpty()) {
                return getFirstQuestionByCategory(category);
            }
            return getFirstQuestion();
        }
        Answer lastAnswerEntity = answerRepository.findById(lastAnswer.getAnswer().getId())
                .orElseThrow(() -> new RuntimeException("Answer not found"));
        if (lastAnswerEntity.getNextQuestion() == null) {
            return null;
        }
        Question nextQuestion = questionsRepository.findById(lastAnswerEntity.getNextQuestion().getId())
                .orElseThrow(() -> new RuntimeException("Question not found"));

        // Filter by category if provided and question doesn't match
        if (category != null && !category.isEmpty() &&
                (nextQuestion.getCategory() == null || !nextQuestion.getCategory().equalsIgnoreCase(category))) {
            // If the next question doesn't match the category, end the questionnaire
            session.setIsCompleted(true);
            sessionRepository.save(session);
            return null;
        }

        QuestionDto dto = convertToDto(nextQuestion);
        markSavedAnswer(dto, sessionId);
        return dto;
    }

    public boolean hasPreviousQuestion(Long sessionId) {
        return sessionAnswerRepository.findLastBySessionId(sessionId).isPresent();
    }

    public List<QuestionSummaryDto> getQuestionSummary(Long sessionId) {
        List<SessionAnswer> sessionAnswers = getSessionAnswers(sessionId);

        List<QuestionSummaryDto> summaries = new java.util.ArrayList<>();
        int order = 1;
        for (SessionAnswer sessionAnswer : sessionAnswers.stream()
                .sorted((sa1, sa2) -> sa1.getAnsweredAt().compareTo(sa2.getAnsweredAt()))
                .collect(Collectors.toList())) {
            // Load full question and answer entities to get text
            Question question = questionsRepository.findById(sessionAnswer.getQuestion().getId())
                    .orElseThrow(() -> new RuntimeException("Question not found: " + sessionAnswer.getQuestion().getId()));
            Answer answer = answerRepository.findById(sessionAnswer.getAnswer().getId())
                    .orElseThrow(() -> new RuntimeException("Answer not found: " + sessionAnswer.getAnswer().getId()));

            QuestionSummaryDto summary = new QuestionSummaryDto(
                    question.getId(),
                    question.getText(),
                    answer.getId(),
                    answer.getText(),
                    order++
            );
            summaries.add(summary);
        }
        return summaries;
    }

    // New helper to save or update QuizResult within transactional boundary
    public void saveOrUpdateQuizResult(Long sessionId,
                                       String userResult,
                                       String userExplanation,
                                       String correctResult,
                                       String feedback,
                                       boolean isCorrect,
                                       String questionAnswersJson) {
        log.debug("saveOrUpdateQuizResult called for sessionId={}, userResult={}, isCorrect={}", sessionId, userResult, isCorrect);
        // Ensure session exists
        Session session = getSession(sessionId);

        java.util.Optional<QuizResult> existing = quizResultRepository.findBySessionId(sessionId);
        QuizResult saved;
        if (existing.isPresent()) {
            QuizResult qr = existing.get();
            qr.setUserResult(userResult);
            qr.setUserExplanation(userExplanation);
            qr.setCorrectResult(correctResult);
            qr.setFeedback(feedback);
            qr.setIsCorrect(isCorrect);
            qr.setQuestionAnswersJson(questionAnswersJson);
            saved = quizResultRepository.save(qr);
            log.info("Updated existing QuizResult id={} for session={}", saved.getId(), sessionId);
        } else {
            QuizResult qr = new QuizResult(session, userResult, userExplanation, correctResult, feedback, isCorrect, questionAnswersJson);
            saved = quizResultRepository.save(qr);
            log.info("Inserted new QuizResult id={} for session={}", saved.getId(), sessionId);
        }

        // Force flush to ensure SQL is executed now and verify
        try {
            entityManager.flush();
            java.util.Optional<QuizResult> verify = quizResultRepository.findBySessionId(sessionId);
            if (verify.isPresent()) {
                log.info("Post-flush verification: QuizResult exists id={} for session={}", verify.get().getId(), sessionId);
            } else {
                log.warn("Post-flush verification: QuizResult NOT found for session={}", sessionId);
            }
        } catch (Exception e) {
            log.error("Error during flush/verification for session {}: {}", sessionId, e.getMessage(), e);
        }
    }

    public java.util.Optional<QuizResult> findQuizResultBySessionId(Long sessionId) {
        return quizResultRepository.findBySessionId(sessionId);
    }

    public void removeAnswerForQuestion(Long sessionId, Long questionId) {
        Optional<SessionAnswer> sessionAnswer = sessionAnswerRepository.findBySessionAndQuestion(sessionId, questionId);
        if (sessionAnswer.isPresent()) {
            sessionAnswerRepository.deleteById(sessionAnswer.get().getId());
        }
    }

    public Optional<SessionAnswer> getSessionAnswerForQuestion(Long sessionId, Long questionId) {
        return sessionAnswerRepository.findBySessionAndQuestion(sessionId, questionId);
    }

    public Session updateSession(Session session) {
        return sessionRepository.save(session);
    }

    public boolean hasQuizResult(Long sessionId) {
        return quizResultRepository.existsBySessionId(sessionId);
    }

    public void deleteSession(Long sessionId) {
        // Verify session exists (will throw exception if not found)
        getSession(sessionId);

        // Delete child records first to avoid foreign key constraint violations
        // Delete quiz results
        quizResultRepository.deleteBySessionId(sessionId);

        // Delete session answers
        sessionAnswerRepository.deleteBySessionId(sessionId);

        // Finally, delete the session itself
        sessionRepository.deleteById(sessionId);
    }

    private void markSavedAnswer(QuestionDto questionDto, Long sessionId) {
        if(questionDto == null || questionDto.getId() == null) {
            return;
        }
        Optional<SessionAnswer> existingAnswer = sessionAnswerRepository.findBySessionAndQuestion(sessionId, questionDto.getId());
        if (existingAnswer.isPresent()) {
            SessionAnswer sessionAnswer = existingAnswer.get();
            Long answerId = sessionAnswer.getAnswer().getId();
            questionDto.setSelectedAnswerId(answerId);
        }
    }

    private QuestionDto convertToDto(Question question) {
        QuestionDto dto = new QuestionDto(question.getId(), question.getText());
        dto.setSuggestion(question.getSuggestion());
        dto.setCategory(question.getCategory());
        dto.setInformationPoint(question.getInformationPoint());
        dto.setImagePath(question.getImagePath());
        // Load answers for this question
        List<Answer> answers = answerRepository.findByQuestionId(question.getId());
        List<AnswerDto> answerDtos = answers.stream()
                .map(answer -> {
                    AnswerDto answerDto = new AnswerDto(
                            answer.getId(),
                            answer.getText(),
                            answer.getNextQuestion() == null ? null : answer.getNextQuestion().getId(),
                            answer.getEndMessage(),
                            answer.getWeight()
                    );
                    return answerDto;
                })
                .collect(Collectors.toList());
        dto.setAnswers(answerDtos);
        return dto;
    }
}

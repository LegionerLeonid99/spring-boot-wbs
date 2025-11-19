package org.example.team6wbs.questionnaire.service;

import org.example.team6wbs.questionnaire.dao.AnswerDao;
import org.example.team6wbs.questionnaire.dao.QuestionDao;
import org.example.team6wbs.questionnaire.dao.SessionAnswerDao;
import org.example.team6wbs.questionnaire.dao.SessionDao;
import org.example.team6wbs.questionnaire.dto.AnswerDto;
import org.example.team6wbs.questionnaire.dto.QuestionDto;
import org.example.team6wbs.questionnaire.entity.Answer;
import org.example.team6wbs.questionnaire.entity.Question;
import org.example.team6wbs.questionnaire.entity.Session;
import org.example.team6wbs.questionnaire.entity.SessionAnswer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class QuestionnaireService {

    private final QuestionDao questionDao;
    private final AnswerDao answerDao;
    private final SessionDao sessionDao;
    private final SessionAnswerDao sessionAnswerDao;

    public QuestionnaireService(
            QuestionDao questionDao,
            AnswerDao answerDao,
            SessionDao sessionDao,
            SessionAnswerDao sessionAnswerDao) {
        this.questionDao = questionDao;
        this.answerDao = answerDao;
        this.sessionDao = sessionDao;
        this.sessionAnswerDao = sessionAnswerDao;
    }

    public QuestionDto getFirstQuestion() {
        Question question = questionDao.findByIsFirstQuestionTrue()
                .orElseThrow(() -> new RuntimeException("No first question found"));
        return convertToDto(question);
    }

    public QuestionDto getQuestionById(Long questionId) {
        Question question = questionDao.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found: " + questionId));
        return convertToDto(question);
    }

    public QuestionDto getNextQuestion(Long answerId, Long sessionId) {
        Answer answer = answerDao.findById(answerId)
                .orElseThrow(() -> new RuntimeException("Answer not found: " + answerId));

        // Load full question and next question objects
        Question question = questionDao.findById(answer.getQuestion().getId())
                .orElseThrow(() -> new RuntimeException("Question not found"));
        answer.setQuestion(question);

        Session session = sessionDao.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found: " + sessionId));

        // Save the answer
        SessionAnswer sessionAnswer = new SessionAnswer(session, question, answer);
        sessionAnswerDao.save(sessionAnswer);

        // Get next question
        if (answer.getNextQuestion() != null && answer.getNextQuestion().getId() != null) {
            Question nextQuestion = questionDao.findById(answer.getNextQuestion().getId())
                    .orElse(null);
            if (nextQuestion == null) {
                // End of questionnaire
                session.setIsCompleted(true);
                sessionDao.save(session);
                return null;
            }
            return convertToDto(nextQuestion);
        } else {
            // End of questionnaire
            session.setIsCompleted(true);
            sessionDao.save(session);
            return null;
        }
    }

    public Session createSession(Session.SessionType sessionType) {
        Session session = new Session(sessionType);
        return sessionDao.save(session);
    }

    public Session getSession(Long sessionId) {
        return sessionDao.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found: " + sessionId));
    }

    public QuestionDto getCurrentQuestionForSession(Long sessionId) {
        Session session = getSession(sessionId);

        // Find the last answered question
        List<SessionAnswer> answers = sessionAnswerDao.findBySessionId(sessionId);
        if (answers.isEmpty()) {
            // Start with first question
            return getFirstQuestion();
        }

        // Get the last answer's next question
        SessionAnswer lastAnswer = answers.get(answers.size() - 1);
        Answer lastAnswerEntity = answerDao.findById(lastAnswer.getAnswer().getId())
                .orElseThrow(() -> new RuntimeException("Answer not found"));

        // Load next question if it exists
        if (lastAnswerEntity.getNextQuestion() != null && lastAnswerEntity.getNextQuestion().getId() != null) {
            Question nextQuestion = questionDao.findById(lastAnswerEntity.getNextQuestion().getId())
                    .orElse(null);
            if (nextQuestion == null) {
                // Questionnaire completed
                session.setIsCompleted(true);
                sessionDao.save(session);
                return null;
            }
            return convertToDto(nextQuestion);
        } else {
            // Questionnaire completed
            session.setIsCompleted(true);
            sessionDao.save(session);
            return null;
        }
    }

    private QuestionDto convertToDto(Question question) {
        QuestionDto dto = new QuestionDto(question.getId(), question.getText());
        // Load answers for this question
        List<Answer> answers = answerDao.findByQuestionId(question.getId());
        List<AnswerDto> answerDtos = answers.stream()
                .map(answer -> new AnswerDto(answer.getId(), answer.getText()))
                .collect(Collectors.toList());
        dto.setAnswers(answerDtos);
        return dto;
    }
}


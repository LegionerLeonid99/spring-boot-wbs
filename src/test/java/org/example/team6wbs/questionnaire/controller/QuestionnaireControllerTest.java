package org.example.team6wbs.questionnaire.controller;

import org.example.team6wbs.analytics.service.ResultService;
import org.example.team6wbs.complexity.record.CaseSeverityThresholds;
import org.example.team6wbs.complexity.record.ReferralDecisionResult;
import org.example.team6wbs.complexity.record.ReferralLevel;
import org.example.team6wbs.complexity.service.SeverityScoringService;
import org.example.team6wbs.login.entity.Role;
import org.example.team6wbs.login.entity.User;
import org.example.team6wbs.questionnaire.dto.AnswerDto;
import org.example.team6wbs.questionnaire.dto.QuestionDto;
import org.example.team6wbs.questionnaire.dto.QuestionSummaryDto;
import org.example.team6wbs.questionnaire.entity.Answer;
import org.example.team6wbs.questionnaire.entity.Question;
import org.example.team6wbs.questionnaire.entity.Session;
import org.example.team6wbs.questionnaire.entity.SessionAnswer;
import org.example.team6wbs.questionnaire.repository.QuestionnaireSessionRepository;
import org.example.team6wbs.questionnaire.service.PatientCasePdfService;
import org.example.team6wbs.questionnaire.service.QuestionnaireService;
import org.example.team6wbs.login.repository.LoginRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class QuestionnaireControllerTest {

    private MockMvc mockMvc;

    @Mock
    private QuestionnaireService questionnaireService;

    @MockitoBean
    private SeverityScoringService severityScoringService;

    @MockitoBean
    private PatientCasePdfService patientCasePdfService;

    @MockitoBean
    private LoginRepository loginRepository;

    @MockitoBean
    private QuestionnaireSessionRepository questionnaireSessionRepository;

    @MockitoBean
    private ResultService resultService;

    @InjectMocks
    private QuestionnaireController questionnaireController;

    private User testUser;
    private Session testSession;
    private QuestionDto testQuestionDto;
    private Question testQuestion;
    private Answer testAnswer;
    private SessionAnswer testSessionAnswer;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(questionnaireController).build();
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setRole(Role.STAFF);

        testSession = new Session(Session.SessionType.PATIENT_CASE);
        testSession.setId(1L);
        testSession.setUser(testUser);
        testSession.setIsCompleted(false);

        testQuestion = new Question();
        testQuestion.setId(1L);
        testQuestion.setText("Test Question?");

        testAnswer = new Answer();
        testAnswer.setId(1L);
        testAnswer.setText("Test Answer");
        testAnswer.setQuestion(testQuestion);

        testQuestionDto = new QuestionDto(1L, "Test Question?");
        AnswerDto answerDto = new AnswerDto(1L, "Test Answer", 2L, null, 10L);
        testQuestionDto.setAnswers(List.of(answerDto));

        testSessionAnswer = new SessionAnswer(testSession, testQuestion, testAnswer);
        testSessionAnswer.setId(1L);
        testSessionAnswer.setAnsweredAt(LocalDateTime.now());
    }

    @Test
    void startQuestionnaire_Get_ShouldReturnStartPage() throws Exception {
        // Given
        CaseSeverityThresholds thresholds = new CaseSeverityThresholds(10, 50, 80);
        given(severityScoringService.getThresholds()).willReturn(thresholds);

        // When & Then
        mockMvc.perform(get("/questionnaire/start")
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().isOk())
                .andExpect(view().name("questionnaire/start"))
                .andExpect(model().attribute("monitorThreshold", 10))
                .andExpect(model().attribute("referralThreshold", 50))
                .andExpect(model().attribute("urgentThreshold", 80));
    }

    @Test
    void startQuestionnaire_Get_WithoutLogin_ShouldRedirectToLogin() throws Exception {
        // When & Then
        mockMvc.perform(get("/questionnaire/start"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void startQuestionnaire_Get_WithInitialWeight_ShouldIncludeWeightInModel() throws Exception {
        // Given
        Long initialWeight = 25L;
        CaseSeverityThresholds thresholds = new CaseSeverityThresholds(10, 50, 80);
        given(severityScoringService.getThresholds()).willReturn(thresholds);

        // When & Then
        mockMvc.perform(get("/questionnaire/start")
                        .param("initialWeight", initialWeight.toString())
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().isOk())
                .andExpect(model().attribute("initialWeight", initialWeight));
    }

    @Test
    void createSession_Post_ShouldCreateSessionAndRedirect() throws Exception {
        // Given
        given(questionnaireService.createSession(eq(Session.SessionType.PATIENT_CASE), any(User.class)))
                .willReturn(testSession);

        // When & Then
        mockMvc.perform(post("/questionnaire/start")
                        .param("sessionType", "patient_case")
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/categories?sessionId=*"));

        verify(questionnaireService).createSession(eq(Session.SessionType.PATIENT_CASE), any(User.class));
    }

    @Test
    void createSession_Post_WithInitialWeight_ShouldCreateSessionWithWeight() throws Exception {
        // Given
        Long initialWeight = 30L;
        given(questionnaireService.createSession(eq(Session.SessionType.PATIENT_CASE), eq(initialWeight), any(User.class)))
                .willReturn(testSession);

        // When & Then
        mockMvc.perform(post("/questionnaire/start")
                        .param("sessionType", "patient_case")
                        .param("initialWeight", initialWeight.toString())
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/categories?sessionId=*"));

        verify(questionnaireService).createSession(eq(Session.SessionType.PATIENT_CASE), eq(initialWeight), any(User.class));
    }

    @Test
    void createSession_Post_EducationalType_ShouldRedirectToEducation() throws Exception {
        // Given
        Session educationalSession = new Session(Session.SessionType.EDUCATIONAL);
        educationalSession.setId(2L);
        given(questionnaireService.createSession(eq(Session.SessionType.EDUCATIONAL), any(User.class)))
                .willReturn(educationalSession);

        // When & Then
        mockMvc.perform(post("/questionnaire/start")
                        .param("sessionType", "educational")
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/questionnaire/education/options?sessionId=*"));
    }

    @Test
    void createSession_Post_WithoutLogin_ShouldRedirectToLogin() throws Exception {
        // When & Then
        mockMvc.perform(post("/questionnaire/start")
                        .param("sessionType", "patient_case"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void showQuestion_Get_ShouldReturnQuestionPage() throws Exception {
        // Given
        Long sessionId = 1L;
        given(questionnaireService.getSession(sessionId)).willReturn(testSession);
        given(questionnaireService.getCurrentQuestionForSession(sessionId, null))
                .willReturn(testQuestionDto);
        given(questionnaireService.hasPreviousQuestion(sessionId)).willReturn(false);

        // When & Then
        mockMvc.perform(get("/questionnaire/question")
                        .param("sessionId", sessionId.toString())
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().isOk())
                .andExpect(view().name("questionnaire/question"))
                .andExpect(model().attribute("question", testQuestionDto))
                .andExpect(model().attribute("sessionId", sessionId))
                .andExpect(model().attribute("hasPrevious", false));
    }

    @Test
    void showQuestion_Get_WithCategory_ShouldIncludeCategory() throws Exception {
        // Given
        Long sessionId = 1L;
        String category = "ABO";
        given(questionnaireService.getSession(sessionId)).willReturn(testSession);
        given(questionnaireService.getCurrentQuestionForSession(sessionId, category))
                .willReturn(testQuestionDto);
        given(questionnaireService.hasPreviousQuestion(sessionId)).willReturn(false);

        // When & Then
        mockMvc.perform(get("/questionnaire/question")
                        .param("sessionId", sessionId.toString())
                        .param("category", category)
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().isOk())
                .andExpect(model().attribute("category", category));
    }

    @Test
    void showQuestion_Get_WhenCompleted_ShouldRedirectToSummary() throws Exception {
        // Given
        Long sessionId = 1L;
        given(questionnaireService.getSession(sessionId)).willReturn(testSession);
        given(questionnaireService.getCurrentQuestionForSession(sessionId, null))
                .willReturn(null);

        // When & Then
        mockMvc.perform(get("/questionnaire/question")
                        .param("sessionId", sessionId.toString())
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/questionnaire/summary?sessionId=*"));
    }

    @Test
    void showQuestion_Get_WithoutLogin_ShouldRedirectToLogin() throws Exception {
        // When & Then
        mockMvc.perform(get("/questionnaire/question")
                        .param("sessionId", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void submitAnswer_Post_ShouldSaveAnswerAndRedirect() throws Exception {
        // Given
        Long sessionId = 1L;
        Long questionId = 1L;
        Long answerId = 1L;

        QuestionDto nextQuestion = new QuestionDto(2L, "Next Question");
        given(questionnaireService.getNextQuestion(answerId, sessionId, null))
                .willReturn(nextQuestion);

        // When & Then
        mockMvc.perform(post("/questionnaire/answer")
                        .param("sessionId", sessionId.toString())
                        .param("questionId", questionId.toString())
                        .param("answerId", answerId.toString())
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/questionnaire/question?sessionId=*"));

        verify(questionnaireService).saveAnswerForQuestion(sessionId, questionId, answerId);
    }

    @Test
    void submitAnswer_Post_WithoutAnswerId_ShouldRedirectWithError() throws Exception {
        // Given
        Long sessionId = 1L;
        Long questionId = 1L;

        // When & Then
        mockMvc.perform(post("/questionnaire/answer")
                        .param("sessionId", sessionId.toString())
                        .param("questionId", questionId.toString())
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/questionnaire/question?sessionId=*"));

        verify(questionnaireService, never()).saveAnswerForQuestion(anyLong(), anyLong(), anyLong());
    }

    @Test
    void submitAnswer_Post_WhenCompleted_ShouldRedirectToSummary() throws Exception {
        // Given
        Long sessionId = 1L;
        Long questionId = 1L;
        Long answerId = 1L;

        given(questionnaireService.getNextQuestion(answerId, sessionId, null))
                .willReturn(null);

        // When & Then
        mockMvc.perform(post("/questionnaire/answer")
                        .param("sessionId", sessionId.toString())
                        .param("questionId", questionId.toString())
                        .param("answerId", answerId.toString())
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/questionnaire/summary?sessionId=*"));
    }

    @Test
    void goToPreviousQuestion_Post_ShouldRemoveLastAnswerAndRedirect() throws Exception {
        // Given
        Long sessionId = 1L;
        QuestionDto previousQuestion = new QuestionDto(1L, "Previous Question");
        given(questionnaireService.getPreviousQuestionForSession(sessionId))
                .willReturn(previousQuestion);

        // When & Then
        mockMvc.perform(post("/questionnaire/previous")
                        .param("sessionId", sessionId.toString())
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/questionnaire/question?sessionId=*"));

        verify(questionnaireService).removeLastAnswer(sessionId);
    }

    @Test
    void goToPreviousQuestion_Post_WhenNoPrevious_ShouldRedirectToStart() throws Exception {
        // Given
        Long sessionId = 1L;
        given(questionnaireService.getPreviousQuestionForSession(sessionId))
                .willReturn(null);

        // When & Then
        mockMvc.perform(post("/questionnaire/previous")
                        .param("sessionId", sessionId.toString())
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/questionnaire/start"));
    }

    @Test
    void showSummary_Get_ShouldReturnSummaryPage() throws Exception {
        // Given
        Long sessionId = 1L;
        List<QuestionSummaryDto> summaries = List.of(
                new QuestionSummaryDto(1L, "Question 1", 1L, "Answer 1", 1)
        );
        given(questionnaireService.getQuestionSummary(sessionId))
                .willReturn(summaries);

        // When & Then
        mockMvc.perform(get("/questionnaire/summary")
                        .param("sessionId", sessionId.toString())
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().isOk())
                .andExpect(view().name("questionnaire/summary"))
                .andExpect(model().attribute("summaries", summaries))
                .andExpect(model().attribute("sessionId", sessionId));
    }

    @Test
    void showSummary_Get_WhenNoAnswers_ShouldReturnError() throws Exception {
        // Given
        Long sessionId = 1L;
        given(questionnaireService.getQuestionSummary(sessionId))
                .willReturn(new ArrayList<>());

        // When & Then
        mockMvc.perform(get("/questionnaire/summary")
                        .param("sessionId", sessionId.toString())
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().isOk())
                .andExpect(view().name("questionnaire/error"))
                .andExpect(model().attributeExists("error"));
    }

    @Test
    void confirmAndContinue_Post_ShouldMarkSessionCompletedAndRedirect() throws Exception {
        // Given
        Long sessionId = 1L;
        given(questionnaireService.getSession(sessionId)).willReturn(testSession);

        // When & Then
        mockMvc.perform(post("/questionnaire/summary/confirm")
                        .param("sessionId", sessionId.toString())
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/questionnaire/viewResults?sessionId=*"));

        verify(questionnaireService).updateSession(any(Session.class));
    }

    @Test
    void viewResults_Get_ShouldReturnResultsPage() throws Exception {
        // Given
        Long sessionId = 1L;
        List<SessionAnswer> sessionAnswers = List.of(testSessionAnswer);
        ReferralDecisionResult result = new ReferralDecisionResult(30, ReferralLevel.MONITOR, "Continue monitoring");

        given(questionnaireService.getSession(sessionId)).willReturn(testSession);
        given(questionnaireService.getSessionAnswers(sessionId)).willReturn(sessionAnswers);
        given(severityScoringService.evaluate(any())).willReturn(result);
        given(questionnaireService.getQuestionById(1L)).willReturn(testQuestionDto);
        given(questionnaireService.getAnswerById(1L)).willReturn(testAnswer);

        // When & Then
        mockMvc.perform(get("/questionnaire/viewResults")
                        .param("sessionId", sessionId.toString())
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().isOk())
                .andExpect(view().name("viewResults"))
                .andExpect(model().attributeExists("results"))
                .andExpect(model().attribute("result", result));
    }

    @Test
    void viewResults_Get_WithInitialWeight_ShouldCombineWeights() throws Exception {
        // Given
        Long sessionId = 1L;
        Long initialWeight = 20L;
        testSession.setInitialWeight(initialWeight);
        List<SessionAnswer> sessionAnswers = List.of(testSessionAnswer);
        ReferralDecisionResult baseResult = new ReferralDecisionResult(30, ReferralLevel.MONITOR, "Continue monitoring");
        CaseSeverityThresholds thresholds = new CaseSeverityThresholds(10, 50, 80);

        given(questionnaireService.getSession(sessionId)).willReturn(testSession);
        given(questionnaireService.getSessionAnswers(sessionId)).willReturn(sessionAnswers);
        given(severityScoringService.evaluate(any())).willReturn(baseResult);
        given(severityScoringService.getThresholds()).willReturn(thresholds);
        given(questionnaireService.getQuestionById(1L)).willReturn(testQuestionDto);
        given(questionnaireService.getAnswerById(1L)).willReturn(testAnswer);

        // When & Then
        mockMvc.perform(get("/questionnaire/viewResults")
                        .param("sessionId", sessionId.toString())
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().isOk())
                .andExpect(model().attribute("initialWeight", 20))
                .andExpect(model().attributeExists("result"));
    }

    @Test
    void viewResults_Get_WhenNoAnswers_ShouldReturnError() throws Exception {
        // Given
        Long sessionId = 1L;
        given(questionnaireService.getSession(sessionId)).willReturn(testSession);
        given(questionnaireService.getSessionAnswers(sessionId)).willReturn(new ArrayList<>());

        // When & Then
        mockMvc.perform(get("/questionnaire/viewResults")
                        .param("sessionId", sessionId.toString())
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().isOk())
                .andExpect(view().name("questionnaire/error"))
                .andExpect(model().attributeExists("error"));
    }

    @Test
    void editAnswerFromSummary_Get_ShouldRemoveSubsequentAnswersAndRedirect() throws Exception {
        // Given
        Long sessionId = 1L;
        Long questionId = 1L;
        List<SessionAnswer> allAnswers = List.of(testSessionAnswer);

        given(questionnaireService.getSessionAnswers(sessionId)).willReturn(allAnswers);
        given(questionnaireService.getSession(sessionId)).willReturn(testSession);
        given(questionnaireService.getQuestionById(questionId)).willReturn(testQuestionDto);
        given(questionnaireService.getSessionAnswerForQuestion(sessionId, questionId))
                .willReturn(Optional.of(testSessionAnswer));

        // When & Then
        mockMvc.perform(get("/questionnaire/summary/edit")
                        .param("sessionId", sessionId.toString())
                        .param("questionId", questionId.toString())
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/questionnaire/question?sessionId=*"));

        verify(questionnaireService).getSessionAnswers(sessionId);
        verify(questionnaireService).getSession(sessionId);
        verify(questionnaireService).getQuestionById(questionId);
        verify(questionnaireService).getSessionAnswerForQuestion(sessionId, questionId);
        verify(questionnaireService).updateSession(any(Session.class));
        // Since there's only one answer, removeAnswerForQuestion should not be called
        verify(questionnaireService, never()).removeAnswerForQuestion(anyLong(), anyLong());
    }

    @Test
    void editAnswerFromSummary_Get_WithMultipleAnswers_ShouldRemoveSubsequentAnswers() throws Exception {
        // Given
        Long sessionId = 1L;
        Long questionId = 1L;
        Long subsequentQuestionId = 2L;

        Question subsequentQuestion = new Question();
        subsequentQuestion.setId(subsequentQuestionId);
        subsequentQuestion.setText("Subsequent Question?");

        Answer subsequentAnswer = new Answer();
        subsequentAnswer.setId(2L);
        subsequentAnswer.setText("Subsequent Answer");
        subsequentAnswer.setQuestion(subsequentQuestion);

        SessionAnswer subsequentSessionAnswer = new SessionAnswer(testSession, subsequentQuestion, subsequentAnswer);
        subsequentSessionAnswer.setId(2L);
        subsequentSessionAnswer.setAnsweredAt(LocalDateTime.now().plusMinutes(1));

        List<SessionAnswer> allAnswers = List.of(testSessionAnswer, subsequentSessionAnswer);

        given(questionnaireService.getSessionAnswers(sessionId)).willReturn(allAnswers);
        given(questionnaireService.getSession(sessionId)).willReturn(testSession);
        given(questionnaireService.getQuestionById(questionId)).willReturn(testQuestionDto);
        given(questionnaireService.getSessionAnswerForQuestion(sessionId, questionId))
                .willReturn(Optional.of(testSessionAnswer));

        // When & Then
        mockMvc.perform(get("/questionnaire/summary/edit")
                        .param("sessionId", sessionId.toString())
                        .param("questionId", questionId.toString())
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/questionnaire/question?sessionId=*"));

        verify(questionnaireService).getSessionAnswers(sessionId);
        verify(questionnaireService).getSession(sessionId);
        verify(questionnaireService).getQuestionById(questionId);
        verify(questionnaireService).getSessionAnswerForQuestion(sessionId, questionId);
        verify(questionnaireService).removeAnswerForQuestion(sessionId, subsequentQuestionId);
        verify(questionnaireService).updateSession(any(Session.class));
    }

    @Test
    void resumeQuestionnaire_Get_ShouldRedirectToQuestion() throws Exception {
        // Given
        Long sessionId = 1L;

        // When & Then
        mockMvc.perform(get("/questionnaire/resume")
                        .param("sessionId", sessionId.toString())
                        .sessionAttr("loggedInUser", testUser))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/questionnaire/question?sessionId=*"));
    }

    @Test
    void resumeQuestionnaire_Get_WithoutLogin_ShouldRedirectToLogin() throws Exception {
        // When & Then
        mockMvc.perform(get("/questionnaire/resume")
                        .param("sessionId", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }
}


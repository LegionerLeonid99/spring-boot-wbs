package org.example.team6wbs.questionnaire.service;

import org.example.team6wbs.questionnaire.dto.*;
import org.example.team6wbs.questionnaire.entity.*;
import org.example.team6wbs.questionnaire.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ScenarioAdminService {

    private final ScenarioRepository scenarioRepository;
    private final ScenarioQuestionRepository scenarioQuestionRepository;
    private final ScenarioAnswerRepository scenarioAnswerRepository;
    private final ScenarioFeedbackRepository scenarioFeedbackRepository;
    private final QuestionAdminService questionAdminService;

    public ScenarioAdminService(ScenarioRepository scenarioRepository,
                                ScenarioQuestionRepository scenarioQuestionRepository,
                                ScenarioAnswerRepository scenarioAnswerRepository,
                                ScenarioFeedbackRepository scenarioFeedbackRepository,
                                QuestionAdminService questionAdminService) {
        this.scenarioRepository = scenarioRepository;
        this.scenarioQuestionRepository = scenarioQuestionRepository;
        this.scenarioAnswerRepository = scenarioAnswerRepository;
        this.scenarioFeedbackRepository = scenarioFeedbackRepository;
        this.questionAdminService = questionAdminService;
    }

    public List<ScenarioDto> getAllScenarios() {
        List<Scenario> scenarios = scenarioRepository.findAll();
        return scenarios.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ScenarioDto> getScenariosByCategory(String category) {
        List<Scenario> scenarios = scenarioRepository.findByCategory(category);
        return scenarios.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ScenarioDto> getPublishedScenariosByCategory(String category) {
        List<Scenario> scenarios = scenarioRepository.findPublishedByCategory(category);
        return scenarios.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public ScenarioDto getScenarioById(Long id) {
        Scenario scenario = scenarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Scenario not found: " + id));
        return convertToDto(scenario);
    }

    public ScenarioDto createScenario(ScenarioDto scenarioDto) {
        Scenario scenario = new Scenario();
        scenario.setTitle(scenarioDto.getTitle());
        scenario.setCategory(scenarioDto.getCategory());
        scenario.setScenarioText(scenarioDto.getScenarioText());
        scenario.setIsPublished(scenarioDto.getIsPublished() != null ? scenarioDto.getIsPublished() : false);
        scenario.setComplexityResult(scenarioDto.getComplexityResult());
        scenario.setOverallFeedback(scenarioDto.getOverallFeedback());

        scenario = scenarioRepository.save(scenario);

        // Save questions, answers, and feedbacks if provided
        if (scenarioDto.getQuestions() != null && !scenarioDto.getQuestions().isEmpty()) {
            saveScenarioQuestions(scenario.getId(), scenarioDto.getQuestions());
        }
        if (scenarioDto.getAnswers() != null && !scenarioDto.getAnswers().isEmpty()) {
            saveScenarioAnswers(scenario.getId(), scenarioDto.getAnswers());
        }
        if (scenarioDto.getFeedbacks() != null && !scenarioDto.getFeedbacks().isEmpty()) {
            saveScenarioFeedbacks(scenario.getId(), scenarioDto.getFeedbacks());
        }

        return convertToDto(scenario);
    }

    public ScenarioDto updateScenario(Long id, ScenarioDto scenarioDto) {
        Scenario scenario = scenarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Scenario not found: " + id));

        scenario.setTitle(scenarioDto.getTitle());
        scenario.setCategory(scenarioDto.getCategory());
        scenario.setScenarioText(scenarioDto.getScenarioText());
        scenario.setIsPublished(scenarioDto.getIsPublished() != null ? scenarioDto.getIsPublished() : false);
        scenario.setComplexityResult(scenarioDto.getComplexityResult());
        scenario.setOverallFeedback(scenarioDto.getOverallFeedback());

        scenario = scenarioRepository.save(scenario);

        // Update questions, answers, and feedbacks
        // Delete existing and recreate (simpler than merge logic)
        scenarioQuestionRepository.deleteByScenarioId(id);
        scenarioAnswerRepository.deleteByScenarioId(id);
        scenarioFeedbackRepository.deleteByScenarioId(id);

        if (scenarioDto.getQuestions() != null && !scenarioDto.getQuestions().isEmpty()) {
            saveScenarioQuestions(id, scenarioDto.getQuestions());
        }
        if (scenarioDto.getAnswers() != null && !scenarioDto.getAnswers().isEmpty()) {
            saveScenarioAnswers(id, scenarioDto.getAnswers());
        }
        if (scenarioDto.getFeedbacks() != null && !scenarioDto.getFeedbacks().isEmpty()) {
            saveScenarioFeedbacks(id, scenarioDto.getFeedbacks());
        }

        return convertToDto(scenario);
    }

    public void deleteScenario(Long id) {
        // Cascade delete will handle related records
        scenarioRepository.deleteById(id);
    }

    private void saveScenarioQuestions(Long scenarioId, List<ScenarioQuestionDto> questionDtos) {
        for (int i = 0; i < questionDtos.size(); i++) {
            ScenarioQuestionDto sqDto = questionDtos.get(i);
            ScenarioQuestion sq = new ScenarioQuestion(scenarioId, sqDto.getQuestionId(), i + 1);
            scenarioQuestionRepository.save(sq);
        }
    }

    private void saveScenarioAnswers(Long scenarioId, List<ScenarioAnswerDto> answerDtos) {
        for (ScenarioAnswerDto saDto : answerDtos) {
            ScenarioAnswer sa = new ScenarioAnswer(scenarioId, saDto.getQuestionId(), saDto.getAnswerId());
            scenarioAnswerRepository.save(sa);
        }
    }

    private void saveScenarioFeedbacks(Long scenarioId, List<ScenarioFeedbackDto> feedbackDtos) {
        for (ScenarioFeedbackDto sfDto : feedbackDtos) {
            ScenarioFeedback sf = new ScenarioFeedback(scenarioId, sfDto.getQuestionId(), sfDto.getAnswerId(), sfDto.getFeedbackText());
            scenarioFeedbackRepository.save(sf);
        }
    }

    private ScenarioDto convertToDto(Scenario scenario) {
        ScenarioDto dto = new ScenarioDto();
        dto.setId(scenario.getId());
        dto.setTitle(scenario.getTitle());
        dto.setCategory(scenario.getCategory());
        dto.setScenarioText(scenario.getScenarioText());
        dto.setIsPublished(scenario.getIsPublished());
        dto.setComplexityResult(scenario.getComplexityResult());
        dto.setOverallFeedback(scenario.getOverallFeedback());
        dto.setCreatedAt(scenario.getCreatedAt());
        dto.setUpdatedAt(scenario.getUpdatedAt());

        // Load related questions
        List<ScenarioQuestion> scenarioQuestions = scenarioQuestionRepository.findByScenarioId(scenario.getId());
        List<ScenarioQuestionDto> questionDtos = new ArrayList<>();
        for (ScenarioQuestion sq : scenarioQuestions) {
            ScenarioQuestionDto sqDto = new ScenarioQuestionDto();
            sqDto.setId(sq.getId());
            sqDto.setScenarioId(sq.getScenarioId());
            sqDto.setQuestionId(sq.getQuestionId());
            sqDto.setOrderIndex(sq.getOrderIndex());
            // Load full question details
            try {
                QuestionDto questionDto = questionAdminService.getQuestionById(sq.getQuestionId());
                sqDto.setQuestion(questionDto);
            } catch (Exception e) {
                // Question might be deleted, skip it
            }
            questionDtos.add(sqDto);
        }
        dto.setQuestions(questionDtos);

        // Load related answers
        List<ScenarioAnswer> scenarioAnswers = scenarioAnswerRepository.findByScenarioId(scenario.getId());
        List<ScenarioAnswerDto> answerDtos = new ArrayList<>();
        for (ScenarioAnswer sa : scenarioAnswers) {
            ScenarioAnswerDto saDto = new ScenarioAnswerDto();
            saDto.setId(sa.getId());
            saDto.setScenarioId(sa.getScenarioId());
            saDto.setQuestionId(sa.getQuestionId());
            saDto.setAnswerId(sa.getAnswerId());
            // Load full answer details
            try {
                AnswerDto answerDto = questionAdminService.getAnswerById(sa.getAnswerId());
                saDto.setAnswer(answerDto);
            } catch (Exception e) {
                // Answer might be deleted, skip it
            }
            answerDtos.add(saDto);
        }
        dto.setAnswers(answerDtos);

        // Load related feedbacks
        List<ScenarioFeedback> scenarioFeedbacks = scenarioFeedbackRepository.findByScenarioId(scenario.getId());
        List<ScenarioFeedbackDto> feedbackDtos = new ArrayList<>();
        for (ScenarioFeedback sf : scenarioFeedbacks) {
            ScenarioFeedbackDto sfDto = new ScenarioFeedbackDto();
            sfDto.setId(sf.getId());
            sfDto.setScenarioId(sf.getScenarioId());
            sfDto.setQuestionId(sf.getQuestionId());
            sfDto.setAnswerId(sf.getAnswerId());
            sfDto.setFeedbackText(sf.getFeedbackText());
            // Load full answer details
            try {
                AnswerDto answerDto = questionAdminService.getAnswerById(sf.getAnswerId());
                sfDto.setAnswer(answerDto);
            } catch (Exception e) {
                // Answer might be deleted, skip it
            }
            feedbackDtos.add(sfDto);
        }
        dto.setFeedbacks(feedbackDtos);

        return dto;
    }

    // Get a random published scenario for a category (for education pages)
    public ScenarioDto getRandomPublishedScenarioByCategory(String category) {
        List<Scenario> scenarios = scenarioRepository.findPublishedByCategory(category);
        if (scenarios.isEmpty()) {
            return null;
        }
        int randomIndex = (int) (Math.random() * scenarios.size());
        return convertToDto(scenarios.get(randomIndex));
    }
}


package org.example.team6wbs.questionnaire.config;

import org.example.team6wbs.questionnaire.repository.AnswerRepository;
import org.example.team6wbs.questionnaire.repository.QuestionsRepository;
import org.example.team6wbs.questionnaire.entity.Answer;
import org.example.team6wbs.questionnaire.entity.Question;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private static final String REFER_TO_RCI = "Refer to RCI";

    private final QuestionsRepository questionsRepository;
    private final AnswerRepository answerRepository;

    public DataInitializer(QuestionsRepository questionsRepository, AnswerRepository answerRepository) {
        this.questionsRepository = questionsRepository;
        this.answerRepository = answerRepository;
    }

    @Override
    public void run(String... args) {
//         Clear existing data and reinitialize (for development)

//        answerRepository.deleteAll();
//        questionsRepository.deleteAll();
//        initializeQuestions();

//         For production, use this instead:
        if (questionsRepository.count() == 0) {
            initializeQuestions();
        }
    }

    private void initializeQuestions() {
        // ABO Category Questions
        // Q1: Do you have a valid ABO? (First Question)
        Question abo_q1 = new Question("Do you have a valid ABO?");
        abo_q1.setIsFirstQuestion(true);
        abo_q1.setCategory("ABO");
        abo_q1.setSuggestion("Valid ABO group – no dual population reactions, accepted control result, reverse group reactions as expected. (Picture)");
        abo_q1 = questionsRepository.save(abo_q1);

        // Q2: Has patient been transfused in last 3 months?
        Question abo_q2 = new Question("Has patient been transfused in last 3 months?");
        abo_q2.setCategory("ABO");
        abo_q2.setSuggestion("Recent transfusions (within 3 months) can cause mixed field reactions due to the presence of both donor and recipient red cells in circulation.");
        abo_q2 = questionsRepository.save(abo_q2);

        // Q3: Is the patient > 6 months old?
        Question abo_q3 = new Question("Is the patient > 6 months old?");
        abo_q3.setCategory("ABO");
        abo_q3.setSuggestion("ABO antigens are not fully developed on neonates, which can cause dual population reactions. Re-testing at 6 months is advised when ABO antigens are more fully expressed.");
        abo_q3.setInformationPoint("ABO antigens are not fully developed on neonates, explaining dual population reactions. Re-testing at 6 months is advised for");
        abo_q3 = questionsRepository.save(abo_q3);

        // Q4: Was the patient transfused identical ABO type? E.g. group A to a group A
        Question abo_q4 = new Question("Was the patient transfused identical ABO type? E.g. group A to a group A");
        abo_q4.setCategory("ABO");
        abo_q4.setSuggestion("If identical ABO type was transfused, the dual population reaction is expected and acceptable. If different ABO type was transfused, this may indicate a problem.");
        abo_q4 = questionsRepository.save(abo_q4);

        // Q5: Has the patient received a Bone Marrow Transplant/ Stem Cell Transplant?
        Question abo_q5 = new Question("Has the patient received a Bone Marrow Transplant/ Stem Cell Transplant?");
        abo_q5.setCategory("ABO");
        abo_q5.setSuggestion("BMT/SCT patients may have mixed chimerism, resulting in dual population reactions. This is expected during the engraftment period.");
        abo_q5 = questionsRepository.save(abo_q5);

        // Q6: Is the dual population supported by the transfusion information?
        Question abo_q6 = new Question("Is the dual population supported by the transfusion information?");
        abo_q6.setCategory("ABO");
        abo_q6.setSuggestion("Verify that the dual population reaction matches the transfusion history. If the reaction pattern is consistent with recent transfusion of a different ABO type, this explains the mixed field reaction.");
        abo_q6 = questionsRepository.save(abo_q6);

        // Q7: Is the dual population supported by BMT/ SCT information?
        Question abo_q7 = new Question("Is the dual population supported by BMT/ SCT information?");
        abo_q7.setCategory("ABO");
        abo_q7.setSuggestion("BMT/SCT patients may have mixed chimerism where both donor and recipient cells are present. The dual population reaction should match the BMT/SCT history and transfusion protocol.");
        abo_q7.setInformationPoint("BMT/SCT patients have strict transfusion protocol which must be followed");
        abo_q7 = questionsRepository.save(abo_q7);

        // Answers for ABO Q1: Do you have a valid ABO?
        saveAnswer(abo_q1, null, "Yes", 0, null);
        saveAnswer(abo_q1, abo_q2, "No", 20, null);

        // Answers for ABO Q2: Has patient been transfused in last 3 months?
        saveAnswer(abo_q2, abo_q4, "Yes", 15, null);
        saveAnswer(abo_q2, abo_q3, "No", 3, null);

        // Answers for ABO Q3: Is the patient > 6 months old?
        saveAnswer(abo_q3, abo_q4, "Yes", 0, null);
        saveAnswer(abo_q3, null, "No", 8, null);

        // Answers for ABO Q4: Was the patient transfused identical ABO type?
        saveAnswer(abo_q4, abo_q5, "Yes", 5, null);
        saveAnswer(abo_q4, abo_q6, "No", 12, null);

        // Answers for ABO Q5: Has the patient received a Bone Marrow Transplant/ Stem Cell Transplant?
        saveAnswer(abo_q5, abo_q7, "Yes", 15, null);
        saveAnswer(abo_q5, null, "No", 0, REFER_TO_RCI);

        // Answers for ABO Q6: Is the dual population supported by the transfusion information?
        saveAnswer(abo_q6, null, "Yes", 0, null);
        saveAnswer(abo_q6, null, "No", 10, REFER_TO_RCI);

        // Answers for ABO Q7: Is the dual population supported by BMT/ SCT information?
        saveAnswer(abo_q7, null, "Yes", 2, null);
        saveAnswer(abo_q7, null, "No", 12, REFER_TO_RCI);
    }

    private void saveAnswer(Question question,
                            Question nextQuestion,
                            String text,
                            long weight,
                            String endMessage) {
        Answer answer = new Answer(text);
        answer.setQuestion(question);
        answer.setNextQuestion(nextQuestion);
        answer.setWeight(weight);
        if (endMessage != null && !endMessage.isBlank()) {
            answer.setEndMessage(endMessage);
        }
        answerRepository.save(answer);
    }
}

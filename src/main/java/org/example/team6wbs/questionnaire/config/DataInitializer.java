package org.example.team6wbs.questionnaire.config;

import org.example.team6wbs.questionnaire.dao.AnswerDao;
import org.example.team6wbs.questionnaire.dao.QuestionDao;
import org.example.team6wbs.questionnaire.entity.Answer;
import org.example.team6wbs.questionnaire.entity.Question;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final QuestionDao questionDao;
    private final AnswerDao answerDao;

    public DataInitializer(QuestionDao questionDao, AnswerDao answerDao) {
        this.questionDao = questionDao;
        this.answerDao = answerDao;
    }

    @Override
    public void run(String... args) {
        // Only initialize if no questions exist
        if (questionDao.count() == 0) {
            initializeQuestions();
        }
    }

    private void initializeQuestions() {
        // Q1: What is the main reason you're considering a referral?
        Question q1 = new Question("What is the main reason you're considering a referral?");
        q1.setIsFirstQuestion(true);
        q1 = questionDao.save(q1);

        // Q2: How urgent does the situation feel?
        Question q2 = new Question("How urgent does the situation feel?");
        q2 = questionDao.save(q2);

        // Q3: Have any initial steps already been taken?
        Question q3 = new Question("Have any initial steps already been taken?");
        q3 = questionDao.save(q3);

        // Q4: Would specialist involvement add clear value at this stage?
        Question q4 = new Question("Would specialist involvement add clear value at this stage?");
        q4 = questionDao.save(q4);

        // Q5: Is there uncertainty about the current diagnosis or care plan?
        Question q5 = new Question("Is there uncertainty about the current diagnosis or care plan?");
        q5 = questionDao.save(q5);

        // Q6: Are there any risks or complexities that might benefit from external input?
        Question q6 = new Question("Are there any risks or complexities that might benefit from external input?");
        q6 = questionDao.save(q6);

        // Q7: What outcome are you hoping for from this process?
        Question q7 = new Question("What outcome are you hoping for from this process?");
        q7 = questionDao.save(q7);

        // Answers for Q1
        Answer a1_specialist = new Answer("To get specialist input");
        a1_specialist.setQuestion(q1);
        a1_specialist.setNextQuestion(q2);
        answerDao.save(a1_specialist);

        Answer a1_confirm = new Answer("To confirm a diagnosis");
        a1_confirm.setQuestion(q1);
        a1_confirm.setNextQuestion(q2);
        answerDao.save(a1_confirm);

        Answer a1_support = new Answer("To support ongoing care");
        a1_support.setQuestion(q1);
        a1_support.setNextQuestion(q2);
        answerDao.save(a1_support);

        // Answers for Q2
        Answer a2_immediate = new Answer("Immediate concern");
        a2_immediate.setQuestion(q2);
        a2_immediate.setNextQuestion(q3);
        answerDao.save(a2_immediate);

        Answer a2_soon = new Answer("Needs attention soon");
        a2_soon.setQuestion(q2);
        a2_soon.setNextQuestion(q3);
        answerDao.save(a2_soon);

        Answer a2_monitor = new Answer("Can be monitored for now");
        a2_monitor.setQuestion(q2);
        a2_monitor.setNextQuestion(q4);
        answerDao.save(a2_monitor);

        // Answers for Q3
        Answer a3_yes = new Answer("Yes, basic checks completed");
        a3_yes.setQuestion(q3);
        a3_yes.setNextQuestion(q5);
        answerDao.save(a3_yes);

        Answer a3_no = new Answer("No, still gathering information");
        a3_no.setQuestion(q3);
        a3_no.setNextQuestion(q5);
        answerDao.save(a3_no);

        // Answers for Q4
        Answer a4_yes = new Answer("Yes");
        a4_yes.setQuestion(q4);
        a4_yes.setNextQuestion(q6);
        answerDao.save(a4_yes);

        Answer a4_possibly = new Answer("Possibly, but not certain");
        a4_possibly.setQuestion(q4);
        a4_possibly.setNextQuestion(q6);
        answerDao.save(a4_possibly);

        Answer a4_no = new Answer("No");
        a4_no.setQuestion(q4);
        a4_no.setNextQuestion(null); // END: Consider monitoring or internal discussion
        answerDao.save(a4_no);

        // Answers for Q5
        Answer a5_yes = new Answer("Yes, it's unclear");
        a5_yes.setQuestion(q5);
        a5_yes.setNextQuestion(q6);
        answerDao.save(a5_yes);

        Answer a5_no = new Answer("No, it's fairly clear");
        a5_no.setQuestion(q5);
        a5_no.setNextQuestion(q6);
        answerDao.save(a5_no);

        // Answers for Q6
        Answer a6_yes = new Answer("Yes, definitely");
        a6_yes.setQuestion(q6);
        a6_yes.setNextQuestion(q7);
        answerDao.save(a6_yes);

        Answer a6_notsure = new Answer("Not sure");
        a6_notsure.setQuestion(q6);
        a6_notsure.setNextQuestion(q7);
        answerDao.save(a6_notsure);

        Answer a6_no = new Answer("No, it's straightforward");
        a6_no.setQuestion(q6);
        a6_no.setNextQuestion(null); // END: Likely manageable without referral
        answerDao.save(a6_no);

        // Answers for Q7
        Answer a7_guidance = new Answer("Clear guidance on treatment");
        a7_guidance.setQuestion(q7);
        a7_guidance.setNextQuestion(null); // END: Consider seeking advice or referral
        answerDao.save(a7_guidance);

        Answer a7_confirmation = new Answer("Confirmation that referral is appropriate");
        a7_confirmation.setQuestion(q7);
        a7_confirmation.setNextQuestion(null); // END: Discuss with senior colleague
        answerDao.save(a7_confirmation);

        Answer a7_reassurance = new Answer("Reassurance that referral is not needed");
        a7_reassurance.setQuestion(q7);
        a7_reassurance.setNextQuestion(null); // END: Monitoring may be appropriate
        answerDao.save(a7_reassurance);
    }
}


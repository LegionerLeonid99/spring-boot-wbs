package org.example.team6wbs.viewQuestionnaireResults;

public class QuestionnaireResults {
    public String complexity;
    public String caseId;
    public String summary;
    public String fullQuestions;

    public QuestionnaireResults(String complexity, String summary, String fullQuestions, String caseId) {
        this.complexity = complexity;
        this.summary = summary;
        this.fullQuestions = fullQuestions;
        this.caseId = caseId;
    }

    public String getComplexity() {return complexity;}
    public String getCaseId() {return caseId;}
    public String getSummary() {return summary;}
    public String getFullQuestions() {return fullQuestions;}
}


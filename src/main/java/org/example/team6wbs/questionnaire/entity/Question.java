package org.example.team6wbs.questionnaire.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "questions")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1000)
    private String text;

    @Column(name = "is_first_question", nullable = false)
    private Boolean isFirstQuestion = false;

    @Column(name = "suggestion", length = 2000)
    private String suggestion;

    @Column(name = "category", length = 50)
    private String category; //ABO, Rh, Antibody ID, Autoantibody ID, Crossmatch

    @Column(name = "information_point", length = 2000)
    private String informationPoint; //Information to display after certain answers

    @Column(name = "image_path", length = 500)
    private String imagePath; //Path to uploaded image for the question

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Answer> answers = new ArrayList<>();

    public Question() {}

    public Question(String text) { this.text = text; }

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getText() { return text; }

    public void setText(String text) { this.text = text; }

    public Boolean getIsFirstQuestion() { return isFirstQuestion; }

    public void setIsFirstQuestion(Boolean isFirstQuestion) { this.isFirstQuestion = isFirstQuestion; }

    public List<Answer> getAnswers() { return answers; }

    public void setAnswers(List<Answer> answers) { this.answers = answers; }

    public String getSuggestion() { return suggestion; }

    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }

    public String getCategory() { return category; }

    public void setCategory(String category) { this.category = category; }

    // Helper methods for Category enum
    public QuestionCategory getCategoryEnum() {
        return QuestionCategory.fromString(this.category);
    }

    public void setCategoryEnum(QuestionCategory categoryEnum) {
        this.category = categoryEnum != null ? categoryEnum.name() : null;
    }

    public String getInformationPoint() { return informationPoint; }

    public void setInformationPoint(String informationPoint) { this.informationPoint = informationPoint; }

    public String getImagePath() { return imagePath; }

    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}

package org.example.team6wbs.form.repository;

import org.example.team6wbs.form.model.Question;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends CrudRepository<Question, Long> {
    List<Question> findByFormIdOrderByOrderIndexAsc(Long formId); // Fetch questions by form ID ordered by orderIndex
}

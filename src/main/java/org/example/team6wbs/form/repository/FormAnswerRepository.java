package org.example.team6wbs.form.repository;

import org.example.team6wbs.form.model.FormAnswer;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FormAnswerRepository extends CrudRepository<FormAnswer, Long> {
    // Delete all answers for a specific form response (used when updating drafts)
    void deleteByFormResponseId(Long formResponseId);
}
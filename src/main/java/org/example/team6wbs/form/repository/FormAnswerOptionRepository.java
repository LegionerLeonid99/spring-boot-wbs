package org.example.team6wbs.form.repository;

import org.example.team6wbs.form.model.FormAnswerOption;

import java.util.List;
import java.util.Optional;

public interface FormAnswerOptionRepository {

    Optional<FormAnswerOption> findByQuestionIdAndText(Long questionId, String optionText);

    List<FormAnswerOption> findByQuestionId(Long questionId);

    List<FormAnswerOption> findAll();

    void updateWeight(Long questionId, String optionText, Long weight);

    void insertOption(Long questionId, String optionText, Long weight);

    FormAnswerOption save(FormAnswerOption option);

    void deleteById(Long id);

    Optional<FormAnswerOption> findById(Long id);
}

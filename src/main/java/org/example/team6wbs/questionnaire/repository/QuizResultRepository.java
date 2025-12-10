package org.example.team6wbs.questionnaire.repository;

import org.example.team6wbs.questionnaire.entity.QuizResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface QuizResultRepository extends JpaRepository<QuizResult, Long> {

    Optional<QuizResult> findBySessionId(Long sessionId);

    boolean existsBySessionId(Long sessionId);

    @Modifying
    @Query("DELETE FROM QuizResult qr WHERE qr.session.id = :sessionId")
    void deleteBySessionId(@Param("sessionId") Long sessionId);
}

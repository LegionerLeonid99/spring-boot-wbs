package org.example.team6wbs.analysis.repository;

import org.example.team6wbs.analysis.entity.Result;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ResultRepository extends JpaRepository<Result, Long> {

    @Query("""
    SELECT DATE(r.time),
           COUNT(CASE WHEN r.complexity = 'Complex' THEN 1 END),
           COUNT(CASE WHEN r.complexity = 'Non-complex' THEN 1 END)
    FROM Result r
    GROUP BY DATE(r.time)
    ORDER BY DATE(r.time)
    """)
    List<Object[]> getFrequencyByTime();

    @Query(value = """
    SELECT COUNT(id)
    FROM results
    """, nativeQuery = true)
    long count();
}

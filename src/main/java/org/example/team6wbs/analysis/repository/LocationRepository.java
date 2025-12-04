package org.example.team6wbs.analysis.repository;

import org.example.team6wbs.analysis.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LocationRepository extends JpaRepository<Location, Long> {

    @Query(value = """
    SELECT l.*, COUNT(r.id) AS frequency
    FROM locations l
    LEFT JOIN results r ON r.location_id = l.id
    GROUP BY l.id
    """, nativeQuery = true)
    List<Object[]> getLocationFrequencies();

    @Query(value = """
    SELECT l.*, COUNT(r.id) AS frequency
    FROM locations l
    LEFT JOIN results r ON r.location_id = l.id
    GROUP BY l.id
    ORDER BY COUNT(r.id) DESC
    """, nativeQuery = true)
    Object[] getMostFrequentLocation();

    @Query(value = """
    SELECT l.*, COUNT(r.id) AS frequency
    FROM locations l
    LEFT JOIN results r ON r.location_id = l.id
    GROUP BY l.id
    ORDER BY COUNT(r.id) ASC
    """, nativeQuery = true)
    Object[] getLeastFrequentLocation();

    @Query(value = """
    SELECT COUNT(id)
    FROM locations
    """, nativeQuery = true)
    long count();
}

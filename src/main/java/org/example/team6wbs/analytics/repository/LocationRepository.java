package org.example.team6wbs.analytics.repository;

import org.example.team6wbs.analytics.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LocationRepository extends JpaRepository<Location, Long> {

    Location findByLatitudeAndLongitude(double latitude, double longitude);

    @Query(value = """
    SELECT l.*, COUNT(r.id) AS frequency
    FROM locations l
    LEFT JOIN results r ON r.location_id = l.id
    GROUP BY l.id
    ORDER BY frequency DESC
    """, nativeQuery = true)
    List<Object[]> getLocationFrequencies();

    @Query(value = """
    SELECT l.*, COUNT(r.id) AS frequency
    FROM locations l
    LEFT JOIN results r ON r.location_id = l.id
    WHERE complexity = 'Complex'
    GROUP BY l.id
    """, nativeQuery = true)
    List<Object[]> getReferralLocationFrequencies();

    @Query(value = """
    SELECT l.*, COUNT(r.id) AS frequency
    FROM locations l
    LEFT JOIN results r ON r.location_id = l.id
    GROUP BY l.id
    ORDER BY frequency DESC
    LIMIT 1
    """, nativeQuery = true)
    List<Object[]> getMostFrequentLocation();

    @Query(value = """
    SELECT l.*, COUNT(r.id) AS frequency
    FROM locations l
    LEFT JOIN results r ON r.location_id = l.id
    GROUP BY l.id
    ORDER BY frequency ASC
    LIMIT 1
    """, nativeQuery = true)
    List<Object[]> getLeastFrequentLocation();

    @Query(value = """
    SELECT COUNT(id)
    FROM locations
    """, nativeQuery = true)
    long count();
}

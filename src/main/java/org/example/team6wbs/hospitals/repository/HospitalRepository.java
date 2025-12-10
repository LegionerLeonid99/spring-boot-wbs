package org.example.team6wbs.hospitals.repository;

import org.example.team6wbs.hospitals.model.Hospital;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface HospitalRepository extends JpaRepository<Hospital, Long> {
    // Custom query to find duplicate names during creation
    boolean existsByName(String name);


}

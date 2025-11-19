package org.example.team6wbs.form.repository;

import org.example.team6wbs.form.model.FormResponse;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FormRepository extends CrudRepository<FormResponse, Long> {

    // Return the most recent response for a patient with the given status to avoid multiple-result errors
    Optional<FormResponse> findFirstByPatientIdAndStatusOrderByUpdatedAtDesc(long patientId, String status);
}

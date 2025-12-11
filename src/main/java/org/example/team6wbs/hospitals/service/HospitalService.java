package org.example.team6wbs.hospitals.service;

import org.example.team6wbs.hospitals.dto.HospitalRequest;
import org.example.team6wbs.hospitals.dto.HospitalResponse;
import org.example.team6wbs.hospitals.model.Hospital;
import org.example.team6wbs.hospitals.repository.HospitalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class for managing hospital-related operations.
 */
@Service
@Transactional
public class HospitalService {

    private final HospitalRepository hospitalRepository;

    /**
     * Constructor for HospitalService.
     *
     * @param hospitalRepository The repository used for accessing hospital data.
     */
    public HospitalService(HospitalRepository hospitalRepository) {
        this.hospitalRepository = hospitalRepository;
    }

    /**
     * Creates a new hospital entry in the system.
     *
     * @param request The request object containing hospital details.
     * @return A response object containing the details of the created hospital.
     * @throws IllegalArgumentException if a hospital with the same name already exists.
     */
    public HospitalResponse createHospital(HospitalRequest request) {
        if (hospitalRepository.existsByName(request.name())) {
            throw new IllegalArgumentException("Hospital with this name already exists");
        }

        // Create a new Hospital entity and populate its fields from the request
        var hospital = new Hospital();
        hospital.setName(request.name());
        hospital.setLocation(request.location());
        hospital.setContactInfo(request.contactInfo());
        hospital.setActive(true);

        // Save the hospital entity to the repository and map it to a response object
        var saved = hospitalRepository.save(hospital);
        return mapToResponse(saved);
    }

    /**
     * Retrieves all hospitals from the system.
     *
     * @return A list of HospitalResponse objects representing all hospitals.
     */
    @Transactional(readOnly = true)
    public List<HospitalResponse> getAllHospitals() {
        return hospitalRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Updates an existing hospital's details.
     *
     * @param id      The ID of the hospital to update.
     * @param request The request object containing updated hospital details.
     * @return A response object containing the updated hospital details.
     * @throws IllegalArgumentException if the hospital with the given ID is not found.
     */
    public HospitalResponse updateHospital(Long id, HospitalRequest request) {
        var hospital = hospitalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Hospital not found"));

        hospital.setName(request.name());
        hospital.setLocation(request.location());
        hospital.setContactInfo(request.contactInfo());

        // Save is implicit in Transactional, but explicit save is good practice
        return mapToResponse(hospitalRepository.save(hospital));
    }

    /**
     * Deactivates (soft deletes) a hospital by setting its active status to false.
     *
     * @param id The ID of the hospital to deactivate.
     * @throws IllegalArgumentException if the hospital with the given ID is not found.
     */
    public void deactivateHospital(Long id) {
        var hospital = hospitalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Hospital not found"));

        hospital.setActive(false);
        hospitalRepository.save(hospital);
    }

    /**
     * Maps a Hospital entity to a HospitalResponse DTO.
     *
     * @param h The Hospital entity to be mapped.
     * @return A HospitalResponse DTO containing the hospital's details.
     */
    private HospitalResponse mapToResponse(Hospital h) {
        return new HospitalResponse(
                h.getId(),
                h.getName(),
                h.getLocation(),
                h.getContactInfo(),
                h.isActive()
        );
    }
}

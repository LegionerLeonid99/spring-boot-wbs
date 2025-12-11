package org.example.team6wbs.hospitals.controller;


import jakarta.validation.Valid;
import org.example.team6wbs.hospitals.dto.HospitalRequest;
import org.example.team6wbs.hospitals.dto.HospitalResponse;
import org.example.team6wbs.hospitals.service.HospitalService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing hospital-related operations.
 */
@RestController
@RequestMapping("/api/admin/hospitals")
public class HospitalRESTController {

    private final HospitalService service;

    /**
     * Constructor for hospitalController.
     *
     * @param service The HospitalService used to handle hospital operations.
     */
    public HospitalRESTController(HospitalService service) {
        this.service = service;
    }

    /**
     * Adds a new hospital to the system.
     *
     * @param request The HospitalRequest object containing the details of the hospital to be added.
     * @return A HospitalResponse object containing the details of the created hospital.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HospitalResponse addHospital(@RequestBody @Valid HospitalRequest request) {
        return service.createHospital(request);
    }

    /**
     * Retrieves a list of all hospitals in the system.
     *
     * @return A list of HospitalResponse objects representing all hospitals.
     */
    @GetMapping
    public List<HospitalResponse> listAllHospitals() {
        return service.getAllHospitals();
    }

    /**
     * Updates the details of an existing hospital.
     *
     * @param id      The ID of the hospital to be updated.
     * @param request The HospitalRequest object containing the updated details of the hospital.
     * @return A HospitalResponse object containing the updated hospital details.
     */
    @PutMapping("/{id}")
    public HospitalResponse updateHospital(
            @PathVariable Long id,
            @RequestBody @Valid HospitalRequest request) {
        return service.updateHospital(id, request);
    }

    /**
     * Deactivates a hospital by setting its active status to false.
     *
     * @param id The ID of the hospital to be deactivated.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateHospital(@PathVariable Long id) {
        service.deactivateHospital(id);
    }
}


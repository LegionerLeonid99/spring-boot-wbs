package org.example.team6wbs.hospitals.dto;

import jakarta.validation.constraints.NotBlank;

public record HospitalRequest(
        @NotBlank(message = "Name cannot be empty") String name,
        @NotBlank(message = "Location cannot be empty") String location,
        @NotBlank(message = "Contact info cannot be empty") String contactInfo
) {}


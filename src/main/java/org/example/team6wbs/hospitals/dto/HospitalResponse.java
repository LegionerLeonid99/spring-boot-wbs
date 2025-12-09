package org.example.team6wbs.hospitals.dto;

public record HospitalResponse(
        Long id,
        String name,
        String location,
        String contactInfo,
        boolean isActive,
        String statusLabel // Helper for UI: "Active" or "Inactive"
) {
    // Compact Constructor for mapping logic
    public HospitalResponse(Long id, String name, String location, String contactInfo, boolean isActive) {
        this(id, name, location, contactInfo, isActive, isActive ? "Active" : "Inactive");
    }
}

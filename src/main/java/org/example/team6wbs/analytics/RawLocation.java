package org.example.team6wbs.analytics;

import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public class RawLocation {

    private double latitude;
    private double longitude;
    private String description;

    public RawLocation(double latitude, double longitude, String description) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.description = description;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return "RawLocation{" +
                "latitude=" + latitude +
                ", longitude=" + longitude +
                ", description='" + description + '\'' +
                '}';
    }
}

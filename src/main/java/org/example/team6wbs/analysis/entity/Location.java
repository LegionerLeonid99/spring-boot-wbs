package org.example.team6wbs.analysis.entity;

import jakarta.persistence.*;
import org.example.team6wbs.analysis.RawLocation;

@Entity
@Table(name = "locations")
public class Location extends RawLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    public Location(double latitude, double longitude, String description) {
        super(latitude, longitude, description);
    }

    public Location() {
        this(0D, 0D, null);
    }
}
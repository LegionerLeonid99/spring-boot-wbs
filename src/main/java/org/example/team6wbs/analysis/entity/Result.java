package org.example.team6wbs.analysis.entity;

import jakarta.persistence.*;
import org.example.team6wbs.analysis.Complexity;

import java.time.LocalDateTime;

@Entity
@Table(name = "results")
public class Result {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private long authorId;
    @Enumerated(EnumType.STRING)
    private Complexity complexity;
    @ManyToOne
    @JoinColumn(name = "location_id")
    private Location location;
    private LocalDateTime time;

    public Result(
            long authorId,
            Complexity complexity,
            Location location
    ) {
        this.authorId = authorId;
        this.complexity = complexity;
        this.location = location;
        this.time = LocalDateTime.now();
    }

    public Result() {
        this(0L, null, null);
    }

    public long getId() {
        return id;
    }

    public long getAuthorId() {
        return authorId;
    }

    public Complexity getComplexity() {
        return complexity;
    }

    public Location getLocation() {
        return location;
    }

    public LocalDateTime getTime() {
        return time;
    }
}

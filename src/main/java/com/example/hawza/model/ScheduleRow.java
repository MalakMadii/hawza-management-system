package com.example.hawza.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
public class ScheduleRow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The time slot for this row (e.g., "08:00 - 09:00")
    private String timeSlot;

    // Each row belongs to a specific class
    @ManyToOne
    @JoinColumn(name = "class_id")
    private Class aClass;

    // One row has many cells, each cell could represent a day or subject info for this time slot
    @OneToMany(mappedBy = "scheduleRow", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ScheduleCell> cells;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public Class getaClass() { return aClass; }
    public void setaClass(Class aClass) { this.aClass = aClass; }

    public List<ScheduleCell> getCells() { return cells; }
    public void setCells(List<ScheduleCell> cells) { this.cells = cells; }
}

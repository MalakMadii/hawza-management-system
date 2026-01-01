package com.example.hawza.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "courses")
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Course() {
    }
    public Course(Long id) {
        this.id = id;
    }

    private String name; // اسم المادة

    @ManyToOne
    @JoinColumn(name = "level_id", nullable = false)
    private Level level; // المادة تابعة لمرحلة دراسية معينة

    // getters and setters

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Level getLevel() {
        return level;
    }

    public void setLevel(Level level) {
        this.level = level;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}

package com.example.hawza.dto;

public class CourseStatsDTO {
    private String name;
    private Long classCount;

    public CourseStatsDTO(String name, Long classCount) {
        this.name = name;
        this.classCount = classCount;
    }

    // Getters
    public String getName() {
        return name;
    }

    public Long getClassCount() {
        return classCount;
    }
}
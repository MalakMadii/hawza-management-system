package com.example.hawza.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "grade_type")
public class GradeType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "اسم التقييم مطلوب")
    private String name;

    @Min(value = 1, message = "يجب أن تكون الدرجة القصوى على الأقل 1")
    private double maxScore;

    @Min(value = 1, message = "يجب أن يكون الوزن على الأقل 1%")
    @Max(value = 100, message = "لا يمكن أن يتجاوز الوزن 100%")
    private double weight;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(double maxScore) {
        this.maxScore = maxScore;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

}

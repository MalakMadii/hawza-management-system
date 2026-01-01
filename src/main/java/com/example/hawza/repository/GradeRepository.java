package com.example.hawza.repository;

import com.example.hawza.model.Course;
import com.example.hawza.model.Grade;
import com.example.hawza.model.GradeType;
import com.example.hawza.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GradeRepository extends JpaRepository<Grade, Long> {
    List<Grade> findByStudentAndCourse(Student student, Course course);

    Optional<Grade> findByStudentAndCourseAndGradeType(Student student, Course course, GradeType gradeType);
    boolean existsByStudentId(Long studentId);
    boolean existsByCourseId(long courseId);

    boolean existsByGradeTypeId(long gradeTypeId);
}
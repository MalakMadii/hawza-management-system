package com.example.hawza.repository;

import com.example.hawza.model.Course;
import com.example.hawza.model.Level;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByLevel(Level level);
    List<Course> findByLevelId(Long levelId);
    boolean existsByLevel(Level level);

    @Query("SELECT c.level, COUNT(c) FROM Course c GROUP BY c.level")
    List<Object[]> countByLevel();

    // for course stats







}




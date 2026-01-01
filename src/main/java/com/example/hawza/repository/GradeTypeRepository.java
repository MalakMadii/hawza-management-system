package com.example.hawza.repository;

import com.example.hawza.model.GradeType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GradeTypeRepository extends JpaRepository<GradeType, Long> {
    List<GradeType> findAllByOrderByNameAsc();
}

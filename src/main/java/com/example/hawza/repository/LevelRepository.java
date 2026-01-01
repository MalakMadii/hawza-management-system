package com.example.hawza.repository;

import com.example.hawza.model.Level;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LevelRepository extends JpaRepository<Level, Long> {
    Optional<Level> findByNameAndYear(String name, String year);

}
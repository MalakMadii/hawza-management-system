package com.example.hawza.repository;

public interface StudentRepositoryCustom {
    long countByUserEnabled(boolean enabled);
    long countByLevelYear(String year);
}

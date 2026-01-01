package com.example.hawza.repository;

import com.example.hawza.model.Class;
import com.example.hawza.model.Level;
import com.example.hawza.model.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClassRepository extends JpaRepository<Class, Long> {
    // Existing methods
    List<Class> findByLevelId(Long levelId);
    boolean existsByLevel(Level level);

    // New methods needed for TeacherController
    @Query("SELECT c FROM Class c JOIN c.students s WHERE s.id = :studentId")
    Optional<Class> findByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT DISTINCT c FROM Class c JOIN c.level l WHERE l.id = :levelId")
    List<Class> findAllByLevelId(@Param("levelId") Long levelId);

    @Query("SELECT c FROM Class c WHERE c.level = :level AND c.name = :name")
    Optional<Class> findByLevelAndName(@Param("level") Level level,
                                       @Param("name") String name);

    @Query("SELECT c FROM Class c JOIN FETCH c.students WHERE c.id = :id")
    Optional<Class> findByIdWithStudents(@Param("id") Long id);
}
package com.example.hawza.repository;

import com.example.hawza.model.Class;
import com.example.hawza.model.Level;
import com.example.hawza.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    // Existing methods
    List<Student> findByLevelAndAClassIsNull(Level level);
    List<Student> findByLevel(Level level);
    boolean existsByAClassId(Long classId);

    @Query("SELECT s FROM Student s JOIN s.user u WHERE u.username = :username")
    Optional<Student> findByUserUsername(@Param("username") String username);

    // New methods needed for TeacherController
    List<Student> findByAClass(Class aClass);

    @Query("SELECT s FROM Student s WHERE s.aClass.id = :classId")
    List<Student> findByClassId(@Param("classId") Long classId);

    boolean existsByLevel(Level level);
    @Query("SELECT s FROM Student s WHERE s.level = :level AND s.aClass IS NULL")
    List<Student> findUnassignedStudentsByLevel(@Param("level") Level level);
    @Query("SELECT COUNT(s) FROM Student s WHERE s.level = :level")
    long countByLevel(@Param("level") Level level);



    @Query("SELECT COUNT(s) FROM Student s WHERE s.newOrOld = :status")
    long countByNewOrOld(String status);


    @Query("SELECT s.maritalStatus, COUNT(s) FROM Student s GROUP BY s.maritalStatus")
    List<Object[]> countByMaritalStatus();

    @Query("SELECT s.residence, COUNT(s) FROM Student s GROUP BY s.residence")
    List<Object[]> countByResidence();

    @Query("SELECT s.newOrOld, COUNT(s) FROM Student s GROUP BY s.newOrOld")
    List<Object[]> countByNewOrOld();

    @Query("SELECT COUNT(s) FROM Student s WHERE s.moammam = :moammam")
    long countByMoammam(String moammam);

}
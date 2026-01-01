package com.example.hawza.repository;

import com.example.hawza.model.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    @Query("SELECT t FROM Teacher t JOIN t.user u WHERE u.username = :username")
    Optional<Teacher> findByUserUsername(@Param("username") String username);

    @Query("SELECT t.gender, COUNT(t) FROM Teacher t GROUP BY t.gender")
    List<Object[]> countByGender();

    @Query("SELECT t.moammam, COUNT(t) FROM Teacher t GROUP BY t.moammam")
    List<Object[]> countByMoammam();

    @Query("SELECT t.maritalStatus, COUNT(t) FROM Teacher t GROUP BY t.maritalStatus")
    List<Object[]> countByMaritalStatus();

    @Query("SELECT t.residence, COUNT(t) FROM Teacher t GROUP BY t.residence")
    List<Object[]> countByResidence();
}
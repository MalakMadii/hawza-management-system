package com.example.hawza.repository;

import com.example.hawza.model.AttendanceRecord;
import com.example.hawza.model.SchedulePeriod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {
    List<AttendanceRecord> findBySchedulePeriodId(Long periodId);
    List<AttendanceRecord> findByStudentId(Long studentId);

    @Query("SELECT ar FROM AttendanceRecord ar WHERE ar.schedulePeriod.id = :periodId AND ar.student.id = :studentId AND ar.date = :date")
    Optional<AttendanceRecord> findBySchedulePeriodIdAndStudentIdAndDate(
            @Param("periodId") Long periodId,
            @Param("studentId") Long studentId,
            @Param("date") LocalDate date);

    @Query("SELECT ar FROM AttendanceRecord ar " +
            "WHERE ar.student.id = :studentId " +
            "AND ar.schedulePeriod.course.id = :courseId " +
            "ORDER BY ar.date DESC")
    List<AttendanceRecord> findByStudentIdAndCourseId(
            @Param("studentId") Long studentId,
            @Param("courseId") Long courseId
    );

    boolean existsByStudentId(Long studentId);
    boolean existsBySchedulePeriod(SchedulePeriod schedulePeriod);
}
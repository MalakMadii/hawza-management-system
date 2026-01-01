package com.example.hawza.repository;
import com.example.hawza.model.Class;
import com.example.hawza.model.Course;
import com.example.hawza.model.SchedulePeriod;
import com.example.hawza.model.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SchedulePeriodRepository extends JpaRepository<SchedulePeriod, Long> {
    List<SchedulePeriod> findByAClass(Class aClass);
    boolean existsByAClassId(Long classId);

    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END " +
            "FROM SchedulePeriod p " +
            "WHERE p.aClass.id = :classId AND p.dayOfWeek = :day " +
            "AND ((p.startTime < :endTime AND p.endTime > :startTime))")
    boolean existsByaClassAndDayOfWeekAndTimeOverlap(Long classId, String day, String startTime, String endTime);

    List<SchedulePeriod> findByTeacher(Teacher teacher);
    boolean existsByTeacherAndAClass(Teacher teacher, Class aClass);

    List<SchedulePeriod> findByTeacherAndAClass(Teacher teacher, Class aClass);

    List<SchedulePeriod> findByAClassAndCourse(Class aClass, Course course);


    boolean existsByTeacherAndAClassAndCourse(Teacher teacher, Class aClass, Course course);
    boolean existsByTeacherId(Long teacherId);
    boolean existsByCourseId(long courseId);



        @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END " +
                "FROM SchedulePeriod p " +
                "WHERE p.aClass.id = :classId " +
                "AND p.dayOfWeek = :day " +
                "AND p.id <> :excludeId " +  // Exclude current period
                "AND ((p.startTime < :endTime AND p.endTime > :startTime))")
        boolean existsByClassAndDayAndTimeOverlapExcludingPeriod(
                @Param("classId") Long classId,
                @Param("day") String day,
                @Param("startTime") String startTime,
                @Param("endTime") String endTime,
                @Param("excludeId") Long excludeId);

}

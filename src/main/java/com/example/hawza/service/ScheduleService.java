package com.example.hawza.service;
import com.example.hawza.model.Class;
import com.example.hawza.model.Course;
import com.example.hawza.model.SchedulePeriod;
import com.example.hawza.model.Teacher;
import com.example.hawza.repository.ClassRepository;
import com.example.hawza.repository.CourseRepository;
import com.example.hawza.repository.SchedulePeriodRepository;
import com.example.hawza.repository.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalTime;

@Service
public class ScheduleService {
    @Autowired
    private ClassRepository classRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private SchedulePeriodRepository schedulePeriodRepository;


    public void addPeriodToClass(Long classId, Long courseId, Long teacherId, String day,
                                 String startTime, String endTime) {


        Class c = classRepository.findById(classId).orElseThrow();
        Course course = courseRepository.findById(courseId).orElseThrow();
        Teacher teacher = teacherRepository.findById(teacherId).orElseThrow();


        SchedulePeriod period = new SchedulePeriod();
        period.setaClass(c);
        period.setCourse(course);
        period.setTeacher(teacher);
        period.setDayOfWeek(day);
        period.setStartTime(startTime);
        period.setEndTime(endTime);
        schedulePeriodRepository.save(period);
    }

}

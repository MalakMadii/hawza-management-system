package com.example.hawza.model;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "schedule_period")
public class SchedulePeriod {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "class_id", nullable = false)
    private Class aClass; // الشعبة

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course; // المادة

    @ManyToOne
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher; // المدرس

    @OneToMany(mappedBy = "schedulePeriod", cascade = CascadeType.ALL)
    private List<AttendanceRecord> attendanceRecords;

    public List<AttendanceRecord> getAttendanceRecords() {
        return attendanceRecords;
    }

    public void setAttendanceRecords(List<AttendanceRecord> attendanceRecords) {
        this.attendanceRecords = attendanceRecords;
    }

    private String dayOfWeek; // يوم الأسبوع (مثلاً: الأحد، الإثنين، ...)

    private String startTime; // وقت بداية الحصة (مثلاً: "08:00")

    private String endTime; // وقت نهاية الحصة (مثلاً: "09:30")

    // getters and setters


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Class getaClass() {
        return aClass;
    }

    public void setaClass(Class aClass) {
        this.aClass = aClass;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }
}

package com.example.hawza.controller;

import com.example.hawza.model.*;
import com.example.hawza.model.Class;
import com.example.hawza.repository.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
// At the top of your StudentController.java file
import java.util.Set;
import java.util.TreeSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Controller
public class StudentController {
    private final GradeTypeRepository gradeTypeRepository;
    private final CourseRepository courseRepository;
    private final GradeRepository gradeRepository;
    private final StudentRepository studentRepository;
    private final SchedulePeriodRepository schedulePeriodRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final NotificationRepository notificationRepository;
    private final PostRepository postRepository;

    public StudentController(GradeTypeRepository gradeTypeRepository, CourseRepository courseRepository, GradeRepository gradeRepository, StudentRepository studentRepository,
                             SchedulePeriodRepository schedulePeriodRepository, AttendanceRecordRepository attendanceRecordRepository, NotificationRepository notificationRepository, PostRepository postRepository) {
        this.gradeTypeRepository = gradeTypeRepository;
        this.courseRepository = courseRepository;
        this.gradeRepository = gradeRepository;
        this.studentRepository = studentRepository;
        this.schedulePeriodRepository = schedulePeriodRepository;
        this.attendanceRecordRepository = attendanceRecordRepository;
        this.notificationRepository = notificationRepository;
        this.postRepository = postRepository;
    }

    @GetMapping("/student/dashboard")
    public String studentDashboard(Model model) {
        // Get the currently authenticated user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        // Find the student by username from the User table
        Optional<Student> studentOpt = studentRepository.findByUserUsername(username);

        if (studentOpt.isEmpty()) {
            // Handle case where student not found
            return "redirect:/error?message=Student not found";
        }

        Student student = studentOpt.get();
        Class studentClass = student.getaClass();
        // Fetch unread notifications
        List<Notification> notifications = notificationRepository
                .findByStudentIdAndReadFalseOrderByCreatedAtDesc(student.getId());

        model.addAttribute("notifications", notifications);

        if (studentClass != null) {
            // Get the schedule for the student's class
            List<SchedulePeriod> schedule = schedulePeriodRepository.findByAClass(studentClass);

            // Days of the week in order
            List<String> daysOfWeek = List.of("السبت", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة");

            // Extract unique time slots and sort them
            Set<String> timeSlots = new TreeSet<>();
            for (SchedulePeriod period : schedule) {
                String slot = period.getStartTime() + " - " + period.getEndTime();
                timeSlots.add(slot);
            }

            // Create schedule table
            List<ScheduleRow> scheduleTable = new ArrayList<>();

            for (String slot : timeSlots) {
                ScheduleRow row = new ScheduleRow();
                row.setTimeSlot(slot);
                row.setaClass(studentClass);

                List<ScheduleCell> cells = new ArrayList<>();
                for (String day : daysOfWeek) {
                    SchedulePeriod matchedPeriod = schedule.stream()
                            .filter(p -> (p.getStartTime() + " - " + p.getEndTime()).equals(slot) && p.getDayOfWeek().equals(day))
                            .findFirst()
                            .orElse(null);

                    ScheduleCell cell = new ScheduleCell();
                    cell.setDayOfWeek(day);
                    cell.setScheduleRow(row);
                    cell.setPeriod(matchedPeriod);
                    cells.add(cell);
                }
                row.setCells(cells);
                scheduleTable.add(row);
            }

            // NEW: Get courses and grades
            List<CourseGradeView> courseGrades = new ArrayList<>();

            // Get all courses for the student's class
            Set<Course> courses = schedulePeriodRepository.findByAClass(studentClass).stream()
                    .map(SchedulePeriod::getCourse)
                    .collect(Collectors.toSet());

            for (Course course : courses) {
                // Calculate total grade for each course
                List<Grade> grades = gradeRepository.findByStudentAndCourse(student, course);
                double totalGrade = grades.stream()
                        .mapToDouble(g -> g.getScore() * (g.getGradeType().getWeight() / 100))
                        .sum();

                courseGrades.add(new CourseGradeView(course, totalGrade));
            }

            model.addAttribute("courseGrades", courseGrades);
            model.addAttribute("student", student);
            model.addAttribute("daysOfWeek", daysOfWeek);
            model.addAttribute("scheduleTable", scheduleTable);
            model.addAttribute("courses", courses);
        }

        return "student-dashboard";
    }
    public class CourseGradeView {
        private Course course;
        private double totalGrade;

        // constructor, getters and setters
        public CourseGradeView(Course course, double totalGrade) {
            this.course = course;
            this.totalGrade = totalGrade;
        }

        public Course getCourse() { return course; }
        public double getTotalGrade() { return totalGrade; }
    }
    @GetMapping("/student/course-grades/{studentId}/{courseId}")
    public String viewCourseGrades(@PathVariable Long studentId,
                                   @PathVariable Long courseId,
                                   Model model) {
        // Authentication and validation
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        // Get all grade types and existing grades
        List<GradeType> gradeTypes = gradeTypeRepository.findAll();
        List<Grade> grades = gradeRepository.findByStudentAndCourse(student, course);

        // Prepare grade details and calculate total grade
        List<GradeDetail> gradeDetails = new ArrayList<>();
        double totalGrade = 0.0;

        for (GradeType gradeType : gradeTypes) {
            GradeDetail detail = new GradeDetail();
            detail.setGradeType(gradeType);

            Optional<Grade> matchingGrade = grades.stream()
                    .filter(g -> g.getGradeType().getId().equals(gradeType.getId()))
                    .findFirst();

            if (matchingGrade.isPresent()) {
                detail.setGrade(matchingGrade.get());
                // Calculate weighted contribution to total grade
                totalGrade += matchingGrade.get().getScore() * (gradeType.getWeight() / 100.0);
            }

            gradeDetails.add(detail);
        }

        model.addAttribute("student", student);
        model.addAttribute("course", course);
        model.addAttribute("gradeDetails", gradeDetails);
        model.addAttribute("totalGrade", totalGrade);

        return "student-course-grades";
    }

    // Helper class for grade details
    public class GradeDetail {
        private GradeType gradeType;
        private Grade grade;

        public GradeType getGradeType() {
            return gradeType;
        }

        public void setGradeType(GradeType gradeType) {
            this.gradeType = gradeType;
        }

        public Grade getGrade() {
            return grade;
        }

        public void setGrade(Grade grade) {
            this.grade = grade;
        }
    }
    @GetMapping("/student/course-attendance/{studentId}/{courseId}")
    public String viewCourseAttendance(@PathVariable Long studentId,
                                       @PathVariable Long courseId,
                                       Model model) {

        // Authentication and validation
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        // Get attendance records
        List<AttendanceRecord> attendanceRecords = attendanceRecordRepository
                .findByStudentIdAndCourseId(studentId, courseId);

        // Calculate attendance statistics
        long totalClasses = attendanceRecords.size();
        long presentCount = attendanceRecords.stream()
                .filter(AttendanceRecord::isPresent)
                .count();
        double attendancePercentage = totalClasses > 0 ?
                (presentCount * 100.0) / totalClasses : 0.0;

        model.addAttribute("student", student);
        model.addAttribute("course", course);
        model.addAttribute("attendanceRecords", attendanceRecords);
        model.addAttribute("totalClasses", totalClasses);
        model.addAttribute("presentCount", presentCount);
        model.addAttribute("attendancePercentage", attendancePercentage);

        return "student-course-attendance";
    }
    @PostMapping("/student/mark-notification-read/{notificationId}")
    @ResponseBody
    public void markNotificationRead(@PathVariable Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(notification -> {
            notification.setRead(true);
            notificationRepository.save(notification);
        });
    }
    @PostMapping("/student/mark-all-notifications-read")
    @ResponseBody
    public void markAllNotificationsRead() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        Optional<Student> studentOpt = studentRepository.findByUserUsername(username);
        if (studentOpt.isPresent()) {
            List<Notification> notifications = notificationRepository
                    .findByStudentIdAndReadFalse(studentOpt.get().getId());

            notifications.forEach(notification -> notification.setRead(true));
            notificationRepository.saveAll(notifications);
        }
    }
    @GetMapping("/student/view-posts/{courseId}")
    public String viewCoursePosts(@PathVariable Long courseId, Model model) {
        // Get authenticated student
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        Optional<Student> studentOpt = studentRepository.findByUserUsername(username);
        if (studentOpt.isEmpty()) {
            return "redirect:/error?message=Student not found";
        }

        Student student = studentOpt.get();
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        // Get posts for student's class and this course
        List<Post> posts = postRepository.findByCourseAndAClass(course, student.getaClass());

        model.addAttribute("student", student);
        model.addAttribute("course", course);
        model.addAttribute("posts", posts);

        return "view-post";
    }
}

package com.example.hawza.controller;

import com.example.hawza.model.*;
import com.example.hawza.model.Class;
import com.example.hawza.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Controller
public class TeacherController {

    private final TeacherRepository teacherRepository;
    private final SchedulePeriodRepository schedulePeriodRepository;
    private final ClassRepository classRepository;
    private final StudentRepository studentRepository;

    private final CourseRepository courseRepository;

    public TeacherController(TeacherRepository teacherRepository,
                             SchedulePeriodRepository schedulePeriodRepository,
                             ClassRepository classRepository,
                             StudentRepository studentRepository, CourseRepository courseRepository) {
        this.teacherRepository = teacherRepository;
        this.schedulePeriodRepository = schedulePeriodRepository;
        this.classRepository = classRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    @GetMapping("/teacher/dashboard")
    public String teacherDashboard(Model model) {
        // Get the currently authenticated teacher
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        Teacher teacher = teacherRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        // Get all schedule periods for this teacher
        List<SchedulePeriod> teacherPeriods = schedulePeriodRepository.findByTeacher(teacher);

        // 3. Create parallel lists
        List<Class> teacherClasses = new ArrayList<>();
        List<List<Course>> coursesForClasses = new ArrayList<>();

        // 4. Organize data
        for (SchedulePeriod period : teacherPeriods) {
            Class currentClass = period.getaClass();
            Course currentCourse = period.getCourse();

            int classIndex = -1;
            for (int i = 0; i < teacherClasses.size(); i++) {
                if (teacherClasses.get(i).getId().equals(currentClass.getId())) {
                    classIndex = i;
                    break;
                }
            }

            if (classIndex == -1) {
                teacherClasses.add(currentClass);
                coursesForClasses.add(new ArrayList<>(List.of(currentCourse)));
            } else if (!coursesForClasses.get(classIndex).contains(currentCourse)) {
                coursesForClasses.get(classIndex).add(currentCourse);
            }
        }

        // Ordered days of the week
        List<String> daysOfWeek = List.of("السبت", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة");

        // Extract unique time slots and sort them
        Set<String> timeSlots = new TreeSet<>();
        for (SchedulePeriod period : teacherPeriods) {
            String slot = period.getStartTime() + " - " + period.getEndTime();
            timeSlots.add(slot);
        }

        // Create schedule table
        List<ScheduleRow> scheduleTable = new ArrayList<>();

        for (String slot : timeSlots) {
            ScheduleRow row = new ScheduleRow();
            row.setTimeSlot(slot);

            List<ScheduleCell> cells = new ArrayList<>();
            for (String day : daysOfWeek) {
                // Find the period that matches this time slot and day
                SchedulePeriod matchedPeriod = teacherPeriods.stream()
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

        model.addAttribute("coursesForClasses", coursesForClasses);
        model.addAttribute("teacherClasses", teacherClasses);
        model.addAttribute("teacher", teacher);
        model.addAttribute("daysOfWeek", daysOfWeek);
        model.addAttribute("scheduleTable", scheduleTable);

        return "teacher-dashboard";
    }
}


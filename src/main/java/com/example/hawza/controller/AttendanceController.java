package com.example.hawza.controller;

import com.example.hawza.model.Class;
import com.example.hawza.model.*;
import com.example.hawza.repository.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/attendance")
public class AttendanceController {

    private final SchedulePeriodRepository schedulePeriodRepository;
    private final StudentRepository studentRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final ClassRepository classRepository;
    private final NotificationRepository notificationRepository;

    public AttendanceController(SchedulePeriodRepository schedulePeriodRepository,
                                StudentRepository studentRepository,
                                AttendanceRecordRepository attendanceRecordRepository,
                                ClassRepository classRepository, NotificationRepository notificationRepository) {
        this.schedulePeriodRepository = schedulePeriodRepository;
        this.studentRepository = studentRepository;
        this.attendanceRecordRepository = attendanceRecordRepository;
        this.classRepository = classRepository;
        this.notificationRepository = notificationRepository;
    }

    @GetMapping("/take/{periodId}")
    public String showAttendanceForm(@PathVariable Long periodId, Model model) {
        SchedulePeriod period = schedulePeriodRepository.findById(periodId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid period ID"));

        Class aClass = period.getaClass();
        List<Student> students = studentRepository.findByClassId(aClass.getId());

        model.addAttribute("period", period);
        model.addAttribute("students", students);
        model.addAttribute("today", LocalDate.now());
        return "attendance-form";
    }

    @PostMapping("/save")
    public String saveAttendance(@RequestParam Long periodId,
                                 @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                 @RequestParam("studentIds") List<Long> studentIds,
                                 HttpServletRequest request,
                                 RedirectAttributes redirectAttributes) {

        SchedulePeriod period = schedulePeriodRepository.findById(periodId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid period ID"));

        List<AttendanceRecord> records = new ArrayList<>();
        ZoneId beirutZone = ZoneId.of("Asia/Beirut");

        // Get current date and time in Beirut time zone
        LocalDate today = LocalDate.now(beirutZone);
        LocalDateTime recordedAt = LocalDateTime.now(beirutZone);

        for (Long studentId : studentIds) {
            String statusParam = request.getParameter("attendanceStatus_" + studentId);
            boolean isPresent = "1".equals(statusParam);

            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid student ID: " + studentId));

            Optional<AttendanceRecord> existingRecord = attendanceRecordRepository
                    .findBySchedulePeriodIdAndStudentIdAndDate(periodId, studentId, date);

            AttendanceRecord record;
            if (existingRecord.isPresent()) {
                record = existingRecord.get();
            } else {
                record = new AttendanceRecord();
                record.setSchedulePeriod(period);
                record.setStudent(student);
                record.setDate(today);
            }


            record.setPresent(isPresent);
            record.setRecordedAt(recordedAt); // Now using LocalDateTime
            records.add(record);
            if (!isPresent) {
                // Create absence notification
                Notification notification = new Notification();
                notification.setStudent(student);
                notification.setMessage("تم تسجيلك غائبًا في مادة " +
                        period.getCourse().getName() + " بتاريخ " + today);
                notification.setCreatedAt(LocalDateTime.now());
                notification.setRead(false);
                notificationRepository.save(notification);
            }
        }

        attendanceRecordRepository.saveAll(records);

        redirectAttributes.addFlashAttribute("successMessage",
                "تم تسجيل الحضور بنجاح");

        return "redirect:/teacher/dashboard#schedule-section";
    }

}
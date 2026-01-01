package com.example.hawza;

import com.example.hawza.model.*;
import com.example.hawza.model.Class;
import com.example.hawza.repository.*;
import com.example.hawza.service.ClassService;
import com.example.hawza.service.ExcelExportService;
import com.example.hawza.service.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.io.IOException;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Controller
public class ClassDashboardController {


    private final StudentRepository studentRepository;
    private final ClassRepository classRepository;
    private final ExcelExportService excelExportService;
    private final TeacherRepository teacherRepository;
    private final LevelRepository levelRepository;

    private final SchedulePeriodRepository schedulePeriodRepository;

    public ClassDashboardController(StudentRepository studentRepository, ExcelExportService excelExportService, TeacherRepository teacherRepository, LevelRepository levelRepository, ClassRepository classRepository, SchedulePeriodRepository schedulePeriodRepository) {
        this.studentRepository = studentRepository;
        this.excelExportService = excelExportService;
        this.teacherRepository = teacherRepository;
        this.levelRepository = levelRepository;
        this.classRepository = classRepository;
        this.schedulePeriodRepository=schedulePeriodRepository;
    }
    @Autowired
    private ClassService classService;

    @GetMapping("/class-dashboard/{classId}")
    public String showClassDashboard(@PathVariable("classId") Long classId, Model model) {
        Class classObj = classService.findById(classId);
        if (classObj == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "الشعبة غير موجودة");
        }

        List<Student> assignedStudents = classObj.getStudents();
        List<SchedulePeriod> schedule = schedulePeriodRepository.findByAClass(classObj);

        // الأيام المرتبة
        List<String> daysOfWeek = List.of("السبت", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة");

        // استخراج جميع الأوقات الفريدة وترتيبها
        Set<String> timeSlots = new TreeSet<>();
        for (SchedulePeriod period : schedule) {
            String slot = period.getStartTime() + " - " + period.getEndTime();
            timeSlots.add(slot);
        }

        // إنشاء جدول الحصص كسطر لكل وقت، يحتوي على خلايا الأيام
        List<ScheduleRow> scheduleTable = new ArrayList<>();

        for (String slot : timeSlots) {
            ScheduleRow row = new ScheduleRow();
            row.setTimeSlot(slot);
            row.setaClass(classObj);

            List<ScheduleCell> cells = new ArrayList<>();
            for (String day : daysOfWeek) {
                // البحث عن الحصة التي تطابق الوقت واليوم
                SchedulePeriod matchedPeriod = schedule.stream()
                        .filter(p -> (p.getStartTime() + " - " + p.getEndTime()).equals(slot) && p.getDayOfWeek().equals(day))
                        .findFirst()
                        .orElse(null);

                ScheduleCell cell = new ScheduleCell();
                cell.setDayOfWeek(day);
                cell.setScheduleRow(row); // تعيين العلاقة العكسية

                // هنا نضع period مباشرة داخل cell بدل المعلم والمادة
                cell.setPeriod(matchedPeriod);

                cells.add(cell);
            }
            row.setCells(cells);
            scheduleTable.add(row);
        }

        model.addAttribute("class", classObj);
        model.addAttribute("students", assignedStudents);
        model.addAttribute("levelId", classObj.getLevel().getId());
        model.addAttribute("daysOfWeek", daysOfWeek);
        model.addAttribute("scheduleTable", scheduleTable);
        model.addAttribute("schedule", schedule);

        return "class-dashboard";
    }


    @GetMapping("/assign-students-to-class")
    public String showAssignStudentsForm(@RequestParam("classId") Long classId, Model model) {
        Class classObj = classService.findById(classId);

        if (classObj == null) {
            return "error";
        }

        List<Student> studentsWithSameLevel = studentRepository.findByLevel(classObj.getLevel());
        List<Student> assignedStudents = classObj.getStudents();
        // Get ONLY unassigned students (not in any class)
        List<Student> unassignedStudents = studentRepository.findUnassignedStudentsByLevel(classObj.getLevel());
        model.addAttribute("class", classObj);
        model.addAttribute("students", unassignedStudents);
        model.addAttribute("classId", classId); // ✅ مهم

        return "assign-students";
    }

    @PostMapping("/assign-students-to-class/{classId}")
    public String assignStudentsToClass(@PathVariable("classId") Long classId,
                                        @RequestParam("studentIds") List<Long> studentIds,
                                        RedirectAttributes redirectAttributes)
    {
        com.example.hawza.model.Class classObj = classService.findById(classId);
        if (classObj == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "الشعبة غير موجودة.");
            return "redirect:/admin/dashboard";
        }

        List<Student> studentsToAssign = studentRepository.findAllById(studentIds);

        for (Student student : studentsToAssign) {
            classObj.addStudent(student);
            student.setaClass(classObj);
        }

        studentRepository.saveAll(studentsToAssign);

        redirectAttributes.addFlashAttribute("successMessage", "تم تعيين الطلاب إلى الشعبة بنجاح.");
        return "redirect:/class-dashboard/" + classId;
    }
    @PostMapping("/classes/{classId}/students/{studentId}/remove")
    public String removeStudentFromClass(@PathVariable Long classId, @PathVariable Long studentId, RedirectAttributes redirectAttributes) {
        classService.removeStudentFromClass(classId, studentId);
        redirectAttributes.addFlashAttribute("successMessage", "تم إزالة الطالب من الشعبة بنجاح.");
        return "redirect:/class-dashboard/" + classId;
    }
    @GetMapping("/export-class-students/{classId}")
    public ResponseEntity<byte[]> exportStudents(@PathVariable Long classId) throws IOException {
        Class classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        List<Student> students = classEntity.getStudents(); // Assuming `ClassEntity` has `getStudents()`
        byte[] excelData = excelExportService.exportClassStudentsToExcel(students, classEntity.getName());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=class_students.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excelData);
    }

}



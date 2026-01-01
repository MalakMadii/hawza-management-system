package com.example.hawza.controller;

import com.example.hawza.service.ExcelExportService;
import com.example.hawza.service.ScheduleService;
import org.springframework.ui.Model;
import com.example.hawza.model.Course;
import com.example.hawza.model.SchedulePeriod;
import com.example.hawza.model.Teacher;
import com.example.hawza.repository.ClassRepository;
import com.example.hawza.repository.CourseRepository;
import com.example.hawza.repository.SchedulePeriodRepository;
import com.example.hawza.repository.TeacherRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import com.example.hawza.model.Class;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class ScheduleController {

    private final SchedulePeriodRepository schedulePeriodRepository;
    private final ClassRepository classRepository;
    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;

    private final ScheduleService scheduleService;
    public ScheduleController(SchedulePeriodRepository schedulePeriodRepository,
                              ClassRepository classRepository,
                              CourseRepository courseRepository,
                              TeacherRepository teacherRepository, ScheduleService scheduleService) {
        this.schedulePeriodRepository = schedulePeriodRepository;
        this.classRepository = classRepository;
        this.courseRepository = courseRepository;
        this.teacherRepository = teacherRepository;
        this.scheduleService=scheduleService;
    }

    @GetMapping("/add-period")
    public String showAddPeriodForm(@RequestParam("classId") Long classId, Model model) {
        Class c = classRepository.findById(classId).orElseThrow();
        List<Course> courses = courseRepository.findByLevel(c.getLevel());
        List<Teacher> teachers = teacherRepository.findAll();

        model.addAttribute("class", c);
        model.addAttribute("classId", classId);
        model.addAttribute("courses", courses);
        model.addAttribute("teachers", teachers);
        model.addAttribute("days", List.of("السبت", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة"));

        return "add-period"; // تأكد أن لديك القالب بهذا الاسم
    }

    @PostMapping("/add-period")
    public String addPeriod(@RequestParam Long classId,
                            @RequestParam Long courseId,
                            @RequestParam Long teacherId,
                            @RequestParam String day,
                            @RequestParam String startTime,
                            @RequestParam String endTime,
                            RedirectAttributes redirectAttributes) {

        final String redirectToForm = "redirect:/admin/add-period?classId=" + classId;

        // تحقق من تنسيق الوقت
        LocalTime start, end;
        try {
            start = LocalTime.parse(startTime);
            end = LocalTime.parse(endTime);
        } catch (DateTimeParseException e) {
            redirectAttributes.addFlashAttribute("error", "تنسيق الوقت غير صحيح. الرجاء استخدام HH:mm.");
            return redirectToForm;
        }

        // تحقق من أن وقت البداية قبل النهاية
        if (!start.isBefore(end)) {
            redirectAttributes.addFlashAttribute("error", "يجب أن يكون وقت البداية قبل وقت النهاية.");
            return redirectToForm;
        }

        // تحقق من وجود تعارض مع حصة أخرى
        boolean hasConflict = schedulePeriodRepository.existsByaClassAndDayOfWeekAndTimeOverlap(
                classId, day, startTime, endTime);
        if (hasConflict) {
            redirectAttributes.addFlashAttribute("error", "هناك تعارض مع حصة أخرى في نفس الوقت.");
            return redirectToForm;
        }

        try {
            scheduleService.addPeriodToClass(classId, courseId, teacherId, day, startTime, endTime);
            redirectAttributes.addFlashAttribute("success", "تمت إضافة الحصة بنجاح.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "حدث خطأ أثناء إضافة الحصة: " + e.getMessage());
        }
        scheduleService.addPeriodToClass(classId, courseId, teacherId, day, startTime, endTime);
        redirectAttributes.addFlashAttribute("successMessage", "تمت إضافة الحصة بنجاح");
        return "redirect:/class-dashboard/" + classId + "#schedule-section";
    }


    @GetMapping("/class-schedule/edit/{id}")
    public String showEditPeriodForm(@PathVariable("id") Long periodId,  Model model) {
        SchedulePeriod period = schedulePeriodRepository.findById(periodId).orElseThrow();
        Class c = period.getaClass(); // نفترض أن SchedulePeriod يحتوي على مرجع للفئة Class (مع اسم getter مناسب)
        List<Course> courses = courseRepository.findByLevel(c.getLevel());
        List<Teacher> teachers = teacherRepository.findAll();

        model.addAttribute("period", period);
        model.addAttribute("classId", c.getId());
        model.addAttribute("class", c);
        model.addAttribute("courses", courses);
        model.addAttribute("teachers", teachers);
        model.addAttribute("days", List.of("السبت", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة"));

        return "edit-period"; // قالب Thymeleaf لتعديل الحصة
    }
    @PostMapping("/edit-period")
    public String updatePeriod(
            @RequestParam Long periodId,  // Get period ID from form
            @RequestParam Long classId,
            @RequestParam Long courseId,
            @RequestParam Long teacherId,
            @RequestParam String day,
            @RequestParam String startTime,
            @RequestParam String endTime,
            RedirectAttributes redirectAttributes) {

        final String redirectToEdit = "redirect:/admin/class-schedule/edit/" + periodId;

        // 1. Validate time format
        LocalTime start, end;
        try {
            start = LocalTime.parse(startTime);
            end = LocalTime.parse(endTime);
        } catch (DateTimeParseException e) {
            redirectAttributes.addFlashAttribute("error", "تنسيق الوقت غير صحيح. الرجاء استخدام HH:mm.");
            return redirectToEdit;
        }

        // 2. Validate time order
        if (!start.isBefore(end)) {
            redirectAttributes.addFlashAttribute("error", "يجب أن يكون وقت البداية قبل وقت النهاية.");
            return redirectToEdit;
        }

        // 3. Get existing period
        SchedulePeriod period = schedulePeriodRepository.findById(periodId)
                .orElseThrow(() -> new IllegalArgumentException("الحصة غير موجودة"));

        // 4. Check for conflicts (EXCLUDING current period)
        boolean hasConflict = schedulePeriodRepository.existsByClassAndDayAndTimeOverlapExcludingPeriod(
                classId,
                day,
                startTime,
                endTime,
                periodId  // Exclude current period from conflict check
        );

        if (hasConflict) {
            redirectAttributes.addFlashAttribute("error", "هناك تعارض مع حصة أخرى في نفس الوقت.");
            return redirectToEdit;
        }

        // 5. Update existing period
        Course course = courseRepository.findById(courseId).orElseThrow();
        Teacher teacher = teacherRepository.findById(teacherId).orElseThrow();

        period.setCourse(course);
        period.setTeacher(teacher);
        period.setDayOfWeek(day);
        period.setStartTime(startTime);
        period.setEndTime(endTime);

        schedulePeriodRepository.save(period);

        redirectAttributes.addFlashAttribute("successMessage", "تم تحديث الحصة بنجاح");
        return "redirect:/class-dashboard/" + classId + "#schedule-section";
    }

    @PostMapping("/class-schedule/delete/{id}")
    public String deletePeriod(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        SchedulePeriod period = schedulePeriodRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("لا يوجد حصة بهذا المعرف: " + id));

        Long classId = period.getaClass().getId(); // الحصول على الـ classId لإعادة التوجيه للصفحة المناسبة

        schedulePeriodRepository.delete(period);

        redirectAttributes.addFlashAttribute("successMessage", "تم حذف الحصة بنجاح");
        return "redirect:/class-dashboard/" + classId + "#schedule-section";
    }
}

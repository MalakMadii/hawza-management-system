package com.example.hawza.controller;

import com.example.hawza.model.Class;
import com.example.hawza.model.Course;
import com.example.hawza.model.Level;
import com.example.hawza.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;



import java.util.List;

@Controller
public class LevelDashboardController {
    private final LevelRepository levelRepository;
    private final ClassRepository classRepository;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final SchedulePeriodRepository schedulePeriodRepository;
    private  final GradeRepository gradeRepository;

    @Autowired
    public LevelDashboardController(LevelRepository levelRepository, ClassRepository classRepository, CourseRepository courseRepository, StudentRepository studentRepository, SchedulePeriodRepository schedulePeriodRepository, GradeRepository gradeRepository) {
        this.levelRepository = levelRepository;
        this.classRepository = classRepository;
        this.courseRepository=courseRepository;
        this.studentRepository = studentRepository;
        this.schedulePeriodRepository = schedulePeriodRepository;
        this.gradeRepository = gradeRepository;
    }

    @GetMapping("/add-course")
    public String showCourseForm(@RequestParam("levelId") Long levelId, Model model) {
        model.addAttribute("course", new Course());
        model.addAttribute("levelId", levelId);
        return "add-course";
    }

    @PostMapping("/add-course")
    public String addCourse(@ModelAttribute Course course,
                            @RequestParam("levelId") Long levelId,
                            RedirectAttributes redirectAttributes) {
        Level level = levelRepository.findById(levelId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid level ID: " + levelId));
        course.setLevel(level);

        courseRepository.save(course);

        redirectAttributes.addFlashAttribute("successMessage", "تمت إضافة المادة بنجاح!");
        return "redirect:/level-dashboard/" + levelId + "#courses-section";
    }

    @GetMapping("/edit-course/{id}")
    public String showEditCourseForm(@PathVariable Long id, Model model) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid course ID: " + id));

        Long levelId = course.getLevel().getId(); // Get levelId from the course

        model.addAttribute("course", course);
        model.addAttribute("levelId", levelId); // Pass it to the template

        return "edit-course";
    }


    @PostMapping("/update-course/{id}")
    public String updateClass(@PathVariable Long id,
                              @ModelAttribute Course c,
                              RedirectAttributes redirectAttributes) {

        Course existingCourse = courseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid class ID: " + id));

        existingCourse.setName(c.getName()); // Only update the name
        // Keep the existing level
        // existingClass.setLevel(existingClass.getLevel()); // not needed since it's not changed

        courseRepository.save(existingCourse);
        Long levelId = existingCourse.getLevel().getId();

        redirectAttributes.addFlashAttribute("successMessage", "تم تعديل اسم المادة بنجاح!");
        return "redirect:/level-dashboard/" + levelId + "#courses-section";
    }


    @GetMapping("/delete-course/{id}")
    public String deleteCourse(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Course c = courseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid course ID: " + id));

        Long levelId = c.getLevel().getId();
        boolean hasGrades = gradeRepository.existsByCourseId(id);
        boolean hasSchedulePeriods = schedulePeriodRepository.existsByCourseId(id);
        if (hasGrades || hasSchedulePeriods) {
            redirectAttributes.addFlashAttribute("errorMessage", "لا يمكن حذف المادة لأنها تحتوي على حصص جدول أو علامات مرتبطة.");
            return "redirect:/level-dashboard/" + levelId + "#courses-section";
        }
        courseRepository.delete(c);

        redirectAttributes.addFlashAttribute("successMessage", "تم حذف المادة بنجاح!");
        return "redirect:/level-dashboard/" + levelId + "#courses-section";

    }

    @GetMapping("/level-dashboard/{id}")
    public String showLevelDashboard(@PathVariable Long id, Model model) {
        Level level = levelRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid level ID: " + id));

        List<Class> classes = classRepository.findByLevelId(id);
        List<Course> courses = courseRepository.findByLevelId(id);
        model.addAttribute("level", level);
        model.addAttribute("classes", classes);
        model.addAttribute("courses", courses);

        return "level-dashboard"; // صفحة Thymeleaf جديدة
    }

    @GetMapping("/add-class")
    public String showClassRegistrationForm(@RequestParam("levelId") Long levelId, Model model) {
        model.addAttribute("class", new Class());
        model.addAttribute("levelId", levelId); // فقط ID يكفي
        return "add-class";
    }

    @PostMapping("/add-class")
    public String addClassModelAttribute(@ModelAttribute Class c,
                                         @RequestParam("levelId") Long levelId,
                                         RedirectAttributes redirectAttributes) {
        // Fetch the level by ID and link it
        Level level = levelRepository.findById(levelId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid level ID: " + levelId));
        c.setLevel(level);

        classRepository.save(c);

        redirectAttributes.addFlashAttribute("successMessage", "تم إضافة الشعبة بنجاح!");
        return "redirect:/level-dashboard/" + levelId + "#classes-section";

    }

    @GetMapping("/edit-class/{id}")
    public String showEditClassForm(@PathVariable Long id, Model model) {
        Class c = classRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid class ID: " + id));

        Long levelId = c.getLevel().getId(); // Extract level ID from the class

        model.addAttribute("class", c);
        model.addAttribute("levelId", levelId); // Pass it to the template

        return "edit-class";
    }


    @PostMapping("/update-class/{id}")
    public String updateClass(@PathVariable Long id,
                              @ModelAttribute Class c,
                              RedirectAttributes redirectAttributes) {

        Class existingClass = classRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid class ID: " + id));

        existingClass.setName(c.getName()); // Only update the name
        // Keep the existing level
        // existingClass.setLevel(existingClass.getLevel()); // not needed since it's not changed

        classRepository.save(existingClass);
        Long levelId = existingClass.getLevel().getId();

        redirectAttributes.addFlashAttribute("successMessage", "تم تعديل اسم الشعبة بنجاح!");
        return "redirect:/level-dashboard/" + levelId + "#classes-section";
    }


    @GetMapping("/delete-class/{id}")
    public String deleteClass(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Class c = classRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid class ID: " + id));

        Long levelId = c.getLevel().getId();

        // تحقق من وجود حصص جدول مرتبطة بالشعبة
        boolean hasSchedulePeriods = schedulePeriodRepository.existsByAClassId(id);

        if (hasSchedulePeriods) {
            redirectAttributes.addFlashAttribute("errorMessage", "لا يمكن حذف الشعبة لأنها تحتوي على حصص جدول مرتبطة.");
            return "redirect:/level-dashboard/" + levelId + "#classes-section";
        }

        // تحقق من وجود طلاب مرتبطين بالشعبة
        boolean hasStudents = studentRepository.existsByAClassId(id);
        if (hasStudents) {
            redirectAttributes.addFlashAttribute("errorMessage", "لا يمكن حذف الشعبة لأنها تحتوي على طلاب مرتبطين.");
            return "redirect:/level-dashboard/" + levelId + "#classes-section";
        }

        // إذا لم توجد سجلات مرتبطة، نفذ الحذف
        classRepository.delete(c);
        redirectAttributes.addFlashAttribute("successMessage", "تم حذف الشعبة بنجاح!");
        return "redirect:/level-dashboard/" + levelId + "#classes-section";
    }

}



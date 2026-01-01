package com.example.hawza.controller;

import com.example.hawza.model.Class;
import com.example.hawza.model.*;
import com.example.hawza.repository.*;
import com.example.hawza.service.ExcelExportService;
import com.example.hawza.util.FileUploadUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriUtils;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class CourseDashboardController {

    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private CourseRepository courseRepository;
    @Autowired
    private GradeRepository gradeRepository;
    @Autowired
    private GradeTypeRepository gradeTypeRepository;
    @Autowired
    private ClassRepository classRepository;
    @Autowired
    private SchedulePeriodRepository schedulePeriodRepository;
    @Autowired
    private TeacherRepository teacherRepository;
    @Autowired
    private PostRepository postRepository;

    @Autowired
    private NotificationRepository notificationRepository;


    @Autowired
    private ExcelExportService excelExportService;


    @GetMapping("/course-dashboard/{classId}/{courseId}")
    public String courseDashboard(@PathVariable Long classId,
                                  @PathVariable Long courseId,
                                  Model model) {
        // Authentication and validation
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        Teacher teacher = teacherRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        Class aClass = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        // Verify teacher teaches this course
        if (!schedulePeriodRepository.existsByTeacherAndAClassAndCourse(teacher, aClass, course)) {
            throw new AccessDeniedException("You don't teach this course");
        }

        // Get students and their grades
        List<Student> students = studentRepository.findByAClass(aClass);
        // Create parallel lists for students and their total grades
        List<Double> totalGrades = new ArrayList<>();

        for (Student student : students) {
            List<Grade> grades = gradeRepository.findByStudentAndCourse(student, course);
            double totalGrade = grades.stream()
                    .mapToDouble(g -> g.getScore() * (g.getGradeType().getWeight() / 100))
                    .sum();

            totalGrades.add(totalGrade);
        }
        // Get schedule
        List<SchedulePeriod> schedule = schedulePeriodRepository.findByAClassAndCourse(aClass, course);
        // Get posts for this course and class
        List<Post> posts = postRepository.findByCourseAndAClass(course, aClass);
        model.addAttribute("aClass", aClass);
        model.addAttribute("course", course);
        model.addAttribute("students", students);
        model.addAttribute("totalGrades", totalGrades);
        model.addAttribute("schedule", schedule);
        model.addAttribute("posts", posts); // Add this line

        return "course-dashboard";
    }

    @GetMapping("/grade-student/{studentId}/{courseId}")
    public String gradeStudent(@PathVariable Long studentId,
                               @PathVariable Long courseId,
                               Model model) {
        // Authentication and validation
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        Teacher teacher = teacherRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        Class aClass = student.getaClass();

        // Verify teacher teaches this course
        if (!schedulePeriodRepository.existsByTeacherAndAClassAndCourse(teacher, aClass, course)) {
            throw new AccessDeniedException("You don't teach this course");
        }

        // Get all grade types for this course
        List<GradeType> gradeTypes = gradeTypeRepository.findAllByOrderByNameAsc();

        // Get existing grades for this student in this course
        List<Grade> existingGrades = gradeRepository.findByStudentAndCourse(student, course);

        // Prepare grade entries (combine grade types with existing grades)
        List<GradeEntry> gradeEntries = new ArrayList<>();
        for (GradeType gradeType : gradeTypes) {
            GradeEntry entry = new GradeEntry();
            entry.setGradeType(gradeType);

            // Find existing grade for this type
            Optional<Grade> existingGrade = existingGrades.stream()
                    .filter(g -> g.getGradeType().getId().equals(gradeType.getId()))
                    .findFirst();

            if (existingGrade.isPresent()) {
                entry.setGrade(existingGrade.get());
            }

            gradeEntries.add(entry);
        }
        double totalGrade = existingGrades.stream()
                .mapToDouble(g -> g.getScore() * (g.getGradeType().getWeight() / 100))
                .sum();

        model.addAttribute("student", student);
        model.addAttribute("course", course);
        model.addAttribute("aClass", aClass);
        model.addAttribute("gradeEntries", gradeEntries);
        model.addAttribute("totalGrade", totalGrade);
        return "grade-student";
    }

    @PostMapping("/save-grades/{studentId}/{courseId}")
    public String saveGrades(@PathVariable Long studentId,
                             @PathVariable Long courseId,
                             @RequestParam("gradeTypeIds") List<Long> gradeTypeIds,
                             @RequestParam("scores") List<Double> scores,
                             RedirectAttributes redirectAttributes) {
        // Authentication and validation
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        Teacher teacher = teacherRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        Class aClass = student.getaClass();

        // Verify teacher teaches this course
        if (!schedulePeriodRepository.existsByTeacherAndAClassAndCourse(teacher, aClass, course)) {
            throw new AccessDeniedException("You don't teach this course");
        }

        // Save or update grades
        for (int i = 0; i < gradeTypeIds.size(); i++) {
            GradeType gradeType = gradeTypeRepository.findById(gradeTypeIds.get(i))
                    .orElseThrow(() -> new RuntimeException("Grade type not found"));

            // Check if grade already exists
            Optional<Grade> existingGrade = gradeRepository.findByStudentAndCourseAndGradeType(student, course, gradeType);

            Grade grade;
            if (existingGrade.isPresent()) {
                grade = existingGrade.get();
            } else {
                grade = new Grade();
                grade.setStudent(student);
                grade.setCourse(course);
                grade.setGradeType(gradeType);
            }

            grade.setScore(scores.get(i));

            gradeRepository.save(grade);
        }
        // Inside saveGrades(), before the redirect:
        double newTotalGrade = gradeRepository.findByStudentAndCourse(student, course).stream()
                .mapToDouble(g -> g.getScore() * (g.getGradeType().getWeight() / 100))
                .sum();

        redirectAttributes.addFlashAttribute("updatedTotalGrade", newTotalGrade);
        redirectAttributes.addFlashAttribute("currentStudentId", studentId);
        redirectAttributes.addFlashAttribute("successMessage", "تم حفظ الدرجات بنجاح");
        return "redirect:/course-dashboard/" + aClass.getId() + "/" + courseId;
    }

    // Helper class for grade entries
    public static class GradeEntry {
        private GradeType gradeType;
        private Grade grade;

        // Getters and Setters
        public GradeType getGradeType() { return gradeType; }
        public void setGradeType(GradeType gradeType) { this.gradeType = gradeType; }
        public Grade getGrade() { return grade; }
        public void setGrade(Grade grade) { this.grade = grade; }

        public boolean hasGrade() {
            return grade != null;
        }
    }
    // Add these methods to the controller
    @GetMapping("/posts/{classId}/{courseId}")
    public String postsSection(@PathVariable Long classId,
                               @PathVariable Long courseId,
                               Model model) {
        // Authentication and validation
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        Teacher teacher = teacherRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        Class aClass = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        // Get posts for this course and class
        List<Post> posts = postRepository.findByCourseAndAClass(course, aClass);

        model.addAttribute("aClass", aClass);
        model.addAttribute("course", course);
        model.addAttribute("posts", posts);

        return "posts-section";
    }
    @GetMapping("/add-post/{classId}/{courseId}")
    public String showAddPostForm(@PathVariable Long classId,
                                  @PathVariable Long courseId,
                                  Model model) {
        // Authentication and validation
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        Teacher teacher = teacherRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        Class aClass = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));


        model.addAttribute("aClass", aClass);
        model.addAttribute("course", course);
        model.addAttribute("post", new Post());

        return "add-post";
    }
    @PostMapping("/save-post/{classId}/{courseId}")
    public String savePost(@PathVariable Long classId,
                           @PathVariable Long courseId,
                           @ModelAttribute Post post,
                           @RequestParam("file") MultipartFile file,
                           RedirectAttributes redirectAttributes) {
        // Authentication and validation
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        Teacher teacher = teacherRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        Class aClass = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        // Handle file upload
        if (!file.isEmpty()) {
            try {
                String fileName = StringUtils.cleanPath(file.getOriginalFilename());
                String uploadDir = "uploads/posts/";
                FileUploadUtil.saveFile(uploadDir, fileName, file);
                post.setAttachmentPath(uploadDir + fileName);
            } catch (IOException e) {
                redirectAttributes.addFlashAttribute("errorMessage", "حدث خطأ أثناء رفع الملف");
                return "redirect:/add-post/" + classId + "/" + courseId;
            }
        }

        // Set relations
        post.setCourse(course);
        post.setaClass(aClass);
        post.setTeacher(teacher);
        // Handle grade - if empty, set to null
        if (post.getGrade()==null || post.getGrade() == 0) {
            post.setGrade(null);
        }
        // Save the post
        Post savedPost = postRepository.save(post);

        // Create notifications for all students in the class
        createNotificationsForNewPost(savedPost, aClass, course);
        postRepository.save(post);

        redirectAttributes.addFlashAttribute("successMessage", "تم إضافة المنشور بنجاح");
        return "redirect:/course-dashboard/" + classId + "/" + courseId + "#posts-section";
    }
    @GetMapping("/delete-post/{postId}")
    public String deletePost(@PathVariable Long postId,
                             RedirectAttributes redirectAttributes) {
        // Authentication and validation
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        Teacher teacher = teacherRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        // Verify teacher owns this post
        if (!post.getTeacher().getId().equals(teacher.getId())) {
            throw new AccessDeniedException("You don't own this post");
        }

        postRepository.delete(post);

        redirectAttributes.addFlashAttribute("successMessage", "تم حذف المنشور بنجاح");
        return "redirect:/course-dashboard/" + post.getaClass().getId() + "/" + post.getCourse().getId() + "#posts-section";
    }
    @PostMapping("/update-post/{postId}")
    public String updatePost(@PathVariable Long postId,
                             @ModelAttribute("post") Post updatedPost,
                             @RequestParam("file") MultipartFile file,
                             @RequestParam(value = "removeAttachment", required = false) boolean removeAttachment,
                             RedirectAttributes redirectAttributes) {
        // Authentication and validation
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        Teacher teacher = teacherRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        Post existingPost = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        // Handle attachment removal
        if (removeAttachment) {
            existingPost.setAttachmentPath(null);
        }
        // Update fields
        existingPost.setTitle(updatedPost.getTitle());
        existingPost.setContent(updatedPost.getContent());
        existingPost.setDeadline(updatedPost.getDeadline());
        existingPost.setGrade(updatedPost.getGrade());

        // Handle file update
        if (!file.isEmpty()) {
            try {
                String fileName = StringUtils.cleanPath(file.getOriginalFilename());
                String uploadDir = "uploads/posts/";
                FileUploadUtil.saveFile(uploadDir, fileName, file);
                existingPost.setAttachmentPath(uploadDir + fileName);
            } catch (IOException e) {
                redirectAttributes.addFlashAttribute("errorMessage", "حدث خطأ أثناء رفع الملف");
                return "redirect:/edit-post/" + postId;
            }
        }

        // Verify teacher owns this post
        if (!existingPost.getTeacher().getId().equals(teacher.getId())) {
            throw new AccessDeniedException("You don't own this post");
        }

        // Handle file update
        if (!file.isEmpty()) {
            try {
                String fileName = StringUtils.cleanPath(file.getOriginalFilename());
                String uploadDir = "uploads/posts/";
                FileUploadUtil.saveFile(uploadDir, fileName, file);
                existingPost.setAttachmentPath(uploadDir + fileName);
            } catch (IOException e) {
                redirectAttributes.addFlashAttribute("errorMessage", "حدث خطأ أثناء رفع الملف");
                return "redirect:/edit-post/" + postId;
            }
        }

        postRepository.save(existingPost);

        redirectAttributes.addFlashAttribute("successMessage", "تم تحديث المنشور بنجاح");
        return "redirect:/course-dashboard/" + existingPost.getaClass().getId() + "/" + existingPost.getCourse().getId() + "#posts-section";
    }
    @GetMapping("/edit-post/{id}")
    public String editPost(@PathVariable Long id, Model model) {
        // Authentication and validation - ADDED SECURITY CHECK
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        Teacher teacher = teacherRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        // Use the repository to find the post by ID
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        // Verify teacher owns this post - ADDED OWNERSHIP CHECK
        if (!post.getTeacher().getId().equals(teacher.getId())) {
            throw new AccessDeniedException("You don't own this post");
        }

        // Add class and course to model - CRITICAL FIX
        model.addAttribute("aClass", post.getaClass());
        model.addAttribute("course", post.getCourse());
        model.addAttribute("post", post);

        return "edit-post";
    }
    private void createNotificationsForNewPost(Post post, Class aClass, Course course) {
        // Get all students in the class
        List<Student> students = studentRepository.findByAClass(aClass);

        for (Student student : students) {
            Notification notification = new Notification();
            notification.setStudent(student);
            notification.setMessage("تم إضافة منشور جديد في مادة " + course.getName());
            notification.setCreatedAt(LocalDateTime.now());
            notification.setType("NEW_POST");
            notification.setRead(false);
            notificationRepository.save(notification);
        }
    }
    @GetMapping("/export-students-in-class")
    public ResponseEntity<byte[]> exportStudentsInClass(
            @RequestParam Long classId,
            @RequestParam Long courseId) throws IOException {

        // Authentication and validation
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        Teacher teacher = teacherRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        Class aClass = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        // Verify teacher teaches this course
        if (!schedulePeriodRepository.existsByTeacherAndAClassAndCourse(teacher, aClass, course)) {
            throw new AccessDeniedException("You don't teach this course");
        }

        // Get students for this class
        List<Student> students = studentRepository.findByAClass(aClass);

        // Generate Excel file
        byte[] excelBytes = excelExportService.exportClassStudentsToExcel(students, aClass.getName());

        // Set response headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        String filename = "طلاب_ال" + aClass.getName() + ".xlsx";
        String encodedFilename = UriUtils.encode(filename, StandardCharsets.UTF_8);
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFilename);

        return ResponseEntity.ok()
                .headers(headers)
                .body(excelBytes);
    }
}


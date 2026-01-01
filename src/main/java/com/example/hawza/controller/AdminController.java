package com.example.hawza.controller;

import com.example.hawza.dto.CourseStatsDTO;
import com.example.hawza.dto.EmailAttachment;
import com.example.hawza.model.*;
import com.example.hawza.repository.*;
import com.example.hawza.service.EmailService;
import com.example.hawza.service.ExcelExportService;
import com.ibm.icu.text.Transliterator;
import jakarta.mail.MessagingException;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.example.hawza.model.GradeType;
import com.example.hawza.repository.GradeTypeRepository;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.mail.MailException;

@Controller
public class AdminController {
    private final GradeTypeRepository gradeTypeRepository;
    private final StudentRepository studentRepository;
    private final ExcelExportService excelExportService;
    private final TeacherRepository teacherRepository;
    private final LevelRepository levelRepository;
    private final ClassRepository classRepository;
    private final CourseRepository courseRepository;
    private final SubscriptionRepository subscriptionRepository;




    private UserRepository userRepository;

    private RoleRepository roleRepository;
    private PasswordEncoder passwordEncoder;
    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    private final AttendanceRecordRepository attendanceRecordRepository;
    private final GradeRepository gradeRepository;
    private final SchedulePeriodRepository schedulePeriodRepository;

    private String transliterateArabicToLatin(String arabicText) {
        Transliterator transliterator = Transliterator.getInstance("Arabic-Latin");
        return transliterator.transliterate(arabicText)
                .replaceAll("[^a-zA-Z0-9]", "_")
                .toLowerCase();
    }

    public AdminController(GradeTypeRepository gradeTypeRepository, StudentRepository studentRepository, ExcelExportService excelExportService, TeacherRepository teacherRepository, LevelRepository levelRepository, ClassRepository classRepository, CourseRepository courseRepository, SubscriptionRepository subscriptionRepository, UserRepository userRepository, RoleRepository roleRepository , PasswordEncoder passwordEncoder, NotificationRepository notificationRepository, EmailService emailService, AttendanceRecordRepository attendanceRecordRepository, GradeRepository gradeRepository, SchedulePeriodRepository schedulePeriodRepository, ContactMessageRepository contactMessageRepository) {
        this.gradeTypeRepository = gradeTypeRepository;
        this.studentRepository = studentRepository;
        this.excelExportService = excelExportService;
        this.teacherRepository = teacherRepository;
        this.levelRepository = levelRepository;
        this.classRepository = classRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository=userRepository;
        this.roleRepository= roleRepository;
        this.passwordEncoder=passwordEncoder;
        this.courseRepository=courseRepository;
        this.notificationRepository = notificationRepository;
        this.emailService = emailService;
        this.attendanceRecordRepository=attendanceRecordRepository;
        this.gradeRepository = gradeRepository;
        this.schedulePeriodRepository = schedulePeriodRepository;
    }
    // Display all students and teachers
    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("students", studentRepository.findAll());
        model.addAttribute("teachers", teacherRepository.findAll());
        model.addAttribute("levels", levelRepository.findAll());
        model.addAttribute("classes", classRepository.findAll());
        List<User> admins = userRepository.findUsersByRoleName("Admin");
        model.addAttribute("admins", admins);
        // Fetch grade types (sorted by name)
        List<GradeType> gradeTypes = gradeTypeRepository.findAllByOrderByNameAsc();
        // Add these lines to load statistics data
        model.addAttribute("totalStudents", studentRepository.count());
        model.addAttribute("totalTeachers", teacherRepository.count());
        model.addAttribute("totalCourses", courseRepository.count());



        // Load level distribution data
        Map<String, Long> studentsByLevel = new LinkedHashMap<>();
        levelRepository.findAll().forEach(level -> {
            studentsByLevel.put(level.getName() + " " + level.getYear(),
                    studentRepository.countByLevel(level));
        });
        model.addAttribute("studentsByLevel", studentsByLevel);
        model.addAttribute("gradeTypes", gradeTypes);
        model.addAttribute("subscriptions", subscriptionRepository.findAll());
        List<Notification> adminNotifications = notificationRepository.findByTypeAndReadFalseOrderByCreatedAtDesc("ADMIN");
        model.addAttribute("adminNotifications", adminNotifications);
        return "admin-dashboard";
    }

    // Show form to add a new student
    @GetMapping("/register-student")
    public String showRegistrationForm(Model model) {
        model.addAttribute("student", new Student());
        return "register-student";
    }

    @PostMapping("/register-student")
    public String registerStudent(@ModelAttribute Student student, RedirectAttributes redirectAttributes) {
        Level newLevel = student.getLevel();

        // Check if a level with the same name and year already exists
        Optional<Level> existingLevelOpt = levelRepository.findByNameAndYear(newLevel.getName(), newLevel.getYear());

        if (existingLevelOpt.isPresent()) {
            student.setLevel(existingLevelOpt.get()); // Use existing Level -> JPA sets the foreign key correctly
        } else {
            Level savedLevel = levelRepository.save(newLevel); // Save new level
            student.setLevel(savedLevel); // Now assign saved level to student
        }

        // إنشاء User وربطه بالطالب
        User user = new User();
        String uniqueSuffix = UUID.randomUUID().toString().substring(0, 6); // short and unique
        user.setUsername(uniqueSuffix);
        user.setEmail("student" + uniqueSuffix + "@gmail.com");
        user.setPassword(passwordEncoder.encode(student.getName())); // تشفير كلمة السر
        user.setEnabled(true);// ربط الـ User بالطالب (One-to-One)

        // إضافة دور الطالب إلى مجموعة الأدوار للمستخدم
        Role studentRole = roleRepository.findByName("Student")
                .orElseThrow(() -> new RuntimeException("دور الطالب غير موجود"));
        user.getRoles().add(studentRole);  // إضافة الدور للمجموعة

        User savedUser = userRepository.save(user);
        student.setUser(savedUser);
        studentRepository.save(student);

        redirectAttributes.addFlashAttribute("successMessage", "تم تسجيل الطالب بنجاح!");
        return "redirect:/admin/dashboard#students-section";
    }

    // Show form to edit a student
    @GetMapping("/edit-student/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid student ID: " + id));
        model.addAttribute("student", student);
        System.out.println("Student to edit: " + student);
        return "edit-student";
    }

    @PostMapping("/update-student/{id}")
    public String updateStudent(@PathVariable Long id,
                                @ModelAttribute Student student,
                                @RequestParam(name = "newPassword", required = false) String newPassword,
                                @RequestParam(name = "level.year", required = false) String academicYear,
                                RedirectAttributes redirectAttributes) {

        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid student ID: " + id));

        // Update user details
        User user = existingStudent.getUser();
        user.setUsername(student.getUser().getUsername());
        user.setEmail(student.getUser().getEmail());
        user.setEnabled(student.getUser().isEnabled());

        if (newPassword != null && !newPassword.isEmpty()) {
            user.setPassword(passwordEncoder.encode(newPassword));
        }
        userRepository.save(user);

        // Update academic level
        Level newLevel = student.getLevel();
        if (newLevel != null) {
            // Preserve existing year if not provided in the form
            if (academicYear == null || academicYear.isEmpty()) {
                // Keep the existing academic year
                newLevel.setYear(existingStudent.getLevel().getYear());
            } else {
                newLevel.setYear(academicYear);
            }

            Optional<Level> levelOpt = levelRepository.findByNameAndYear(newLevel.getName(), newLevel.getYear());
            levelOpt.ifPresentOrElse(existingStudent::setLevel, () -> {
                Level savedLevel = levelRepository.save(newLevel);
                existingStudent.setLevel(savedLevel);
            });
        }

        // Update other student fields
        existingStudent.setName(student.getName());
        existingStudent.setFatherName(student.getFatherName());
        existingStudent.setMotherName(student.getMotherName());
        existingStudent.setNickname(student.getNickname());
        existingStudent.setMaritalStatus(student.getMaritalStatus());
        existingStudent.setPhoneNumber(student.getPhoneNumber());
        existingStudent.setNewOrOld(student.getNewOrOld());
        existingStudent.setComingFromHawza(student.getComingFromHawza());
        existingStudent.setResidence(student.getResidence());
        existingStudent.setBirthPlace(student.getBirthPlace());
        existingStudent.setBirthDate(student.getBirthDate());
        existingStudent.setNationality(student.getNationality());
        existingStudent.setDistrict(student.getDistrict());
        existingStudent.setRegistryPlace(student.getRegistryPlace());
        existingStudent.setRegistryNumber(student.getRegistryNumber());
        existingStudent.setMoammam(student.getMoammam());

        studentRepository.save(existingStudent);

        redirectAttributes.addFlashAttribute("successMessage", "تم تحديث بيانات الطالب والمستخدم بنجاح!");
        return "redirect:/admin/dashboard#students-section";
    }


    // Delete a student
    @GetMapping("/delete-student/{id}")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Student> studentOptional = studentRepository.findById(id);

        if (studentOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "الطالب غير موجود!");
            return "redirect:/admin/dashboard#students-section";
        }

        Student student = studentOptional.get();

        // Check for existing references in related tables
        boolean hasAttendanceRecords = attendanceRecordRepository.existsByStudentId(id);
        boolean hasGrades = gradeRepository.existsByStudentId(id);
        boolean hasNotifications = notificationRepository.existsByStudentId(id);

        if (hasAttendanceRecords || hasGrades || hasNotifications) {
            redirectAttributes.addFlashAttribute("errorMessage", "لا يمكن حذف الطالب لأنه مرتبط بسجلات الحضور أو الدرجات أو الإشعارات.");
            return "redirect:/admin/dashboard#students-section";
        }

        // Proceed with deletion if no references exist
        User user = student.getUser();

        try {
            studentRepository.delete(student);
            if (user != null) {
                userRepository.delete(user);
            }
            redirectAttributes.addFlashAttribute("successMessage", "تم حذف الطالب والمستخدم المرتبط به بنجاح!");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "حدث خطأ غير متوقع أثناء الحذف. يرجى المحاولة مرة أخرى.");
        }

        return "redirect:/admin/dashboard#students-section";
    }


    // Export students to Excel
    @GetMapping("/export-students")
    public ResponseEntity<ByteArrayResource> exportStudents() throws IOException {
        List<Student> students = studentRepository.findAll();
        byte[] excelContent = excelExportService.exportStudentsToExcel(students);

        // Set headers for the response
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=students.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new ByteArrayResource(excelContent));
    }

    // Show form to add a new teacher
    @GetMapping("/register-teacher")
    public String showTeacherRegistrationForm(Model model) {
        model.addAttribute("teacher", new Teacher());
        return "register-teacher";
    }

    // Add a new teacher
    @PostMapping("/register-teacher")
    public String registerTeacher(@ModelAttribute Teacher teacher, RedirectAttributes redirectAttributes) {
        // إنشاء User وربطه بالطالب
        User user = new User();
        String uniqueSuffix = UUID.randomUUID().toString().substring(0, 6); // short and unique
        user.setUsername(uniqueSuffix);
        user.setEmail("teacher" + uniqueSuffix + "@gmail.com");
        user.setPassword(passwordEncoder.encode(teacher.getName())); // تشفير كلمة السر
        user.setEnabled(true);// ربط الـ User بالطالب (One-to-One)

        // إضافة دور الطالب إلى مجموعة الأدوار للمستخدم
        Role teacherRole = roleRepository.findByName("Teacher")
                .orElseThrow(() -> new RuntimeException("دور المعلم غير موجود"));
        user.getRoles().add(teacherRole);  // إضافة الدور للمجموعة

        User savedUser = userRepository.save(user);
        teacher.setUser(savedUser);

        teacherRepository.save(teacher);
        redirectAttributes.addFlashAttribute("successMessage", "تم تسجيل المعلم بنجاح!");
        return "redirect:/admin/dashboard#teachers-section";
    }

    // Show form to edit a teacher
    @GetMapping("/edit-teacher/{id}")
    public String showEditTeacherForm(@PathVariable Long id, Model model) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid teacher ID: " + id));
        model.addAttribute("teacher", teacher);
        return "edit-teacher";
    }

    // Update a teacher
    @PostMapping("/update-teacher/{id}")
    public String updateTeacher(@PathVariable Long id,
                                @ModelAttribute Teacher teacher,
                                @RequestParam(name = "newPassword", required = false) String newPassword,
                                RedirectAttributes redirectAttributes) {
        Teacher existingTeacher = teacherRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("معرّف غير صالح: " + id));

        // تحديث بيانات المعلّم
        teacher.setId(id);
        teacher.setUser(existingTeacher.getUser()); // نربط بنفس المستخدم السابق إن لم يتم تغييره

        // تحديث بيانات المستخدم المرتبط
        User user = teacher.getUser();
        user.setUsername(teacher.getUser().getUsername());
        user.setEmail(teacher.getUser().getEmail());
        user.setEnabled(teacher.getUser().isEnabled());

        if (newPassword != null && !newPassword.isEmpty()) {
            user.setPassword(passwordEncoder.encode(newPassword));
        }
            userRepository.save(user);
        // Update other student fields
        existingTeacher.setName(teacher.getName());
        existingTeacher.setFatherName(teacher.getFatherName());
        existingTeacher.setMotherName(teacher.getMotherName());
        existingTeacher.setNickname(teacher.getNickname());
        existingTeacher.setMaritalStatus(teacher.getMaritalStatus());
        existingTeacher.setPhoneNumber(teacher.getPhoneNumber());
        existingTeacher.setNewOrOld(teacher.getNewOrOld());
        existingTeacher.setComingFromHawza(teacher.getComingFromHawza());
        existingTeacher.setResidence(teacher.getResidence());
        existingTeacher.setBirthPlace(teacher.getBirthPlace());
        existingTeacher.setBirthDate(teacher.getBirthDate());
        existingTeacher.setNationality(teacher.getNationality());
        existingTeacher.setDistrict(teacher.getDistrict());
        existingTeacher.setRegistryPlace(teacher.getRegistryPlace());
        existingTeacher.setRegistryNumber(teacher.getRegistryNumber());
        existingTeacher.setMoammam(teacher.getMoammam());
        existingTeacher.setGender(teacher.getGender());

        teacherRepository.save(teacher);
        redirectAttributes.addFlashAttribute("successMessage", "تم تحديث بيانات المعلم والمستخدم بنجاح!");
        return "redirect:/admin/dashboard#teachers-section";
    }


    // Delete a teacher
    @GetMapping("/delete-teacher/{id}")
    public String deleteTeacher(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Teacher> teacherOptional = teacherRepository.findById(id);

        if (teacherOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "المعلم غير موجود!");
            return "redirect:/admin/dashboard#teachers-section";
        }

        Teacher teacher = teacherOptional.get();

        // Check for existing references in schedule_period table
        boolean hasSchedulePeriods = schedulePeriodRepository.existsByTeacherId(id);

        if (hasSchedulePeriods) {
            redirectAttributes.addFlashAttribute("errorMessage", "لا يمكن حذف المعلم لأنه مرتبط بجدول الحصص الدراسية.");
            return "redirect:/admin/dashboard#teachers-section";
        }

        // Proceed with deletion if no references exist
        User user = teacher.getUser();

        try {
            teacherRepository.delete(teacher);
            if (user != null) {
                userRepository.delete(user);
            }
            redirectAttributes.addFlashAttribute("successMessage", "تم حذف المعلم والمستخدم المرتبط به بنجاح!");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "حدث خطأ غير متوقع أثناء الحذف. يرجى المحاولة مرة أخرى.");
        }

        return "redirect:/admin/dashboard#teachers-section";
    }

    // Export students to Excel
    @GetMapping("/export-teachers")
    public ResponseEntity<ByteArrayResource> exportTeachers() throws IOException {
        List<Teacher> teachers = teacherRepository.findAll();
        byte[] excelContent = excelExportService.exportTeachersToExcel(teachers);

        // Set headers for the response
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=teachers.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new ByteArrayResource(excelContent));
    }
    // Show form to add a new level
    @GetMapping("/add-level")
    public String showLevelRegistrationForm(Model model) {
        model.addAttribute("level", new Level());
        return "add-level";
    }

    // Add a new level
    @PostMapping("/add-level")
    public String addLevelModelAttribute (Level level, RedirectAttributes redirectAttributes) {
        levelRepository.save(level);
        redirectAttributes.addFlashAttribute("successMessage", "تم إضافة المرحلة الدراسية بنجاح!");
        return "redirect:/admin/dashboard#levels-section";
    }
    @GetMapping("/edit-level/{id}")
    public String showEditLevelForm(@PathVariable Long id, Model model) {
        Level level = levelRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid level ID: "+ id));
        model.addAttribute("level", level);
        return "edit-level"; // make sure to create edit-level.html
    }

    @PostMapping("/update-level/{id}")
    public String updateLevel(@PathVariable Long id,@ModelAttribute Level level, RedirectAttributes redirectAttributes) {
        level.setId(id);
        levelRepository.save(level); // will update if ID exists
        redirectAttributes.addFlashAttribute("successMessage", "تم تعديل المرحلة الدراسية بنجاح!");
        return "redirect:/admin/dashboard#levels-section";
    }

    @GetMapping("/delete-level/{id}")
    public String deleteLevel(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Level level = levelRepository.findById(id).orElse(null);
        if (level == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "المرحلة غير موجودة");
            return "redirect:/admin/dashboard#levels-section";
        }

        boolean hasClasses = classRepository.existsByLevel(level);
        boolean hasCourses = courseRepository.existsByLevel(level);
        boolean hasStudents = studentRepository.existsByLevel(level);

        if (hasClasses || hasCourses || hasStudents) {
            redirectAttributes.addFlashAttribute("errorMessage", "لا يمكن حذف المرحلة لأنها تحتوي على شعب أو مواد مرتبطة بها أو طلاب مسجلين فيها");
            return "redirect:/admin/dashboard#levels-section";
        }

        levelRepository.delete(level);
        redirectAttributes.addFlashAttribute("successMessage", "تم حذف المرحلة الدراسية!");
        return "redirect:/admin/dashboard#levels-section";
    }



    @GetMapping("/register-admin")
    public String showRegisterAdminForm(Model model) {
        model.addAttribute("admin", new User()); // سيتم تعبئة الحقول: username, email, password
        return "register-admin";
    }

    @PostMapping("/add-admin")
    public String addAdmin(@ModelAttribute("admin") User user, RedirectAttributes redirectAttributes) {
        if (userRepository.existsByEmail(user.getEmail())) {
            redirectAttributes.addFlashAttribute("errorMessage", "البريد الإلكتروني مستخدم مسبقًا.");
            return "redirect:/admin/dashboard#admins-section";
        }

        user.setPassword(passwordEncoder.encode(user.getPassword())); // تشفير كلمة المرور

        Role adminRole = roleRepository.findByName("Admin")
                .orElseThrow(() -> new RuntimeException("دور المدير غير موجود"));
        user.getRoles().add(adminRole);

        userRepository.save(user);

        redirectAttributes.addFlashAttribute("successMessage", "تم إضافة المدير بنجاح!");
        return "redirect:/admin/dashboard#admins-section";
    }


    @GetMapping("/delete-admin/{id}")
    public String deleteAdmin(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<User> userOptional = userRepository.findById(id);

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            boolean isAdmin = user.getRoles().stream()
                    .anyMatch(role -> role.getName().equalsIgnoreCase("Admin"));

            if (isAdmin) {
                userRepository.deleteById(id);
                redirectAttributes.addFlashAttribute("successMessage", "تم حذف المدير بنجاح!");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "المستخدم المحدد ليس مديرًا.");
            }
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "المستخدم غير موجود.");
        }

        return "redirect:/admin/dashboard#admins-section";
    }

    @GetMapping("/edit-admin/{id}")
    public String showEditAdminForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isPresent()) {
            model.addAttribute("admin", optionalUser.get());
            return "edit-admin";
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "لم يتم العثور على المدير.");
            return "redirect:/admin/dashboard#admins-section";
        }
    }

    @PostMapping("/update-admin")
    public String updateAdmin(@ModelAttribute("admin") User updatedUser,
                              @RequestParam(required = false) String newPassword,
                              RedirectAttributes redirectAttributes) {
        User user = userRepository.findById(updatedUser.getId())
                .orElseThrow(() -> new RuntimeException("المدير غير موجود"));

        user.setUsername(updatedUser.getUsername());
        user.setEmail(updatedUser.getEmail());
        user.setEnabled(updatedUser.isEnabled()); // تحديث حالة التفعيل

        if (newPassword != null && !newPassword.isEmpty()) {
            user.setPassword(passwordEncoder.encode(newPassword));
        }

        userRepository.save(user);
        redirectAttributes.addFlashAttribute("successMessage", "تم تعديل معلومات المدير بنجاح!");
        return "redirect:/admin/dashboard#admins-section";
    }

    @GetMapping("/export-admins")
    public ResponseEntity<ByteArrayResource> exportAdmins() throws IOException {
        // Fetch users who have the ADMIN role
        List<User> admins = userRepository.findByRoles_Name("ADMIN");

        byte[] excelContent = excelExportService.exportAdminsToExcel(admins);

        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=admins.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new ByteArrayResource(excelContent));
    }

    @GetMapping("/grade-types")
    public String listGradeTypes(Model model) {
        model.addAttribute("gradeTypes", gradeTypeRepository.findAllByOrderByNameAsc());
        return "admin-dashboard"; // This will show the dashboard with grade types section
    }

    @GetMapping("/grade-types/add")
    public String showAddGradeTypeForm(Model model) {
        model.addAttribute("gradeType", new GradeType());
        return "add-grade-type";
    }

    @PostMapping("/grade-types/add")
    public String addGradeType(@Valid @ModelAttribute GradeType gradeType,
                               BindingResult result,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "add-grade-type";
        }

        gradeTypeRepository.save(gradeType);
        redirectAttributes.addFlashAttribute("successMessage", "تم إضافة نوع التقييم بنجاح");
        return "redirect:/admin/dashboard#grading-section";
    }

    @GetMapping("/grade-types/edit/{id}")
    public String showEditGradeTypeForm(@PathVariable Long id, Model model) {
        GradeType gradeType = gradeTypeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("نوع التقييم غير موجود"));

        model.addAttribute("gradeType", gradeType);
        return "edit-grade-type";
    }

    @PostMapping("/grade-types/edit/{id}")
    public String updateGradeType(@PathVariable Long id,
                                  @Valid @ModelAttribute GradeType gradeType,
                                  BindingResult result,
                                  RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "edit-grade-type";
        }

        gradeType.setId(id);
        gradeTypeRepository.save(gradeType);
        redirectAttributes.addFlashAttribute("successMessage", "تم تحديث نوع التقييم بنجاح");
        return "redirect:/admin/dashboard#grading-section";
    }

    @GetMapping("/grade-types/delete/{id}")
    public String deleteGradeType(@PathVariable Long id,
                                  RedirectAttributes redirectAttributes) {
        boolean hasGrades= gradeRepository.existsByGradeTypeId(id);
        if(hasGrades){
            redirectAttributes.addFlashAttribute("errorMessage", "لا يمكن حذفها لأنها مرتبطة بجدول العلامات.");
            return "redirect:/admin/dashboard#grading-section";
        }
        gradeTypeRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "تم حذف نوع التقييم بنجاح");
        return "redirect:/admin/dashboard#grading-section";
    }
    @GetMapping("/subscriptions")
    public String listSubscriptions(Model model) {
        model.addAttribute("subscriptions", subscriptionRepository.findAll());
        return "admin-dashboard";
    }

    @PostMapping("/add-subscription")
    public String addSubscription(@RequestParam String email, RedirectAttributes redirectAttributes) {
        if (email == null || email.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "البريد الإلكتروني مطلوب");
            return "redirect:/admin/dashboard#subscriptions-section";
        }

        if (subscriptionRepository.existsByEmail(email)) {
            redirectAttributes.addFlashAttribute("errorMessage", "هذا البريد الإلكتروني مشترك مسبقاً");
            return "redirect:/admin/dashboard#subscriptions-section";
        }

        Subscription subscription = new Subscription(email);
        subscriptionRepository.save(subscription);
        redirectAttributes.addFlashAttribute("successMessage", "تمت إضافة البريد الإلكتروني بنجاح");
        return "redirect:/admin/dashboard#subscriptions-section";
    }

    @GetMapping("/delete-subscription/{id}")
    public String deleteSubscription(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Subscription> subscription = subscriptionRepository.findById(id);
        if (subscription.isPresent()) {
            subscriptionRepository.delete(subscription.get());
            redirectAttributes.addFlashAttribute("successMessage", "تم حذف البريد الإلكتروني من القائمة");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "لم يتم العثور على البريد الإلكتروني");
        }
        return "redirect:/admin/dashboard#subscriptions-section";
    }
    @PostMapping("/mark-admin-notification-read/{id}")
    @ResponseBody
    public ResponseEntity<?> markAdminNotificationRead(@PathVariable Long id) {
        notificationRepository.findById(id).ifPresent(notification -> {
            notification.setRead(true);
            notificationRepository.save(notification);
        });
        return ResponseEntity.ok().build();
    }

    @PostMapping("/mark-all-admin-notifications-read")
    @ResponseBody
    public ResponseEntity<?> markAllAdminNotificationsRead() {
        List<Notification> unreadNotifications = notificationRepository.findByTypeAndReadFalse("ADMIN");
        unreadNotifications.forEach(notification -> notification.setRead(true));
        notificationRepository.saveAll(unreadNotifications);
        return ResponseEntity.ok().build();
    }
    @PostMapping("/admin/send-email")
    public String sendEmail(
            @RequestParam String subject,
            @RequestParam String content,
            @RequestParam(value = "recipients", required = false) List<String> recipients,
            @RequestParam(value = "emails", required = false) String customEmail,
            @RequestParam(value = "attachment", required = false) MultipartFile[] attachments,
            RedirectAttributes redirectAttributes) {

        if (recipients == null || recipients.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "الرجاء تحديد مستلم واحد على الأقل");
            return "redirect:/admin/dashboard#email-section";
        }

        Set<String> allEmails = new HashSet<>();

        // Collect emails based on selected options
        if (recipients.contains("students")) {
            List<String> studentEmails = studentRepository.findAll()
                    .stream()
                    .filter(s -> s.getUser() != null && s.getUser().getEmail() != null)
                    .map(s -> s.getUser().getEmail())
                    .collect(Collectors.toList());
            allEmails.addAll(studentEmails);
        }

        if (recipients.contains("teachers")) {
            List<String> teacherEmails = teacherRepository.findAll()
                    .stream()
                    .filter(t -> t.getUser() != null && t.getUser().getEmail() != null)
                    .map(t -> t.getUser().getEmail())
                    .collect(Collectors.toList());
            allEmails.addAll(teacherEmails);
        }

        if (recipients.contains("admins")) {
            List<String> adminEmails = userRepository.findByRoles_Name("Admin")
                    .stream()
                    .filter(u -> u.getEmail() != null)
                    .map(User::getEmail)
                    .collect(Collectors.toList());
            allEmails.addAll(adminEmails);
        }

        if (recipients.contains("users")) {
            List<String> userEmails = userRepository.findAll()
                    .stream()
                    .filter(u -> u.getEmail() != null)
                    .map(User::getEmail)
                    .collect(Collectors.toList());
            allEmails.addAll(userEmails);
        }

        if (recipients.contains("subscribers")) {
            List<String> subscriberEmails = subscriptionRepository.findAll()
                    .stream()
                    .filter(s -> s.getEmail() != null)
                    .map(Subscription::getEmail)
                    .collect(Collectors.toList());
            allEmails.addAll(subscriberEmails);
        }

        if (recipients.contains("custom") && customEmail != null && !customEmail.isBlank()) {
            allEmails.add(customEmail.trim());
        }

        // Remove any null or empty values
        allEmails.removeIf(email -> email == null || email.isBlank());

        if (allEmails.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "لم يتم العثور على عناوين بريد إلكتروني صالحة");
            return "redirect:/admin/dashboard#email-section";
        }

        try {
            // Process attachments
            List<EmailAttachment> emailAttachments = Collections.emptyList();
            if (attachments != null && attachments.length > 0) {
                emailAttachments = emailService.processAttachments(attachments);
            }

            // Send emails with attachments
            for (String email : allEmails) {
                emailService.sendEmail(email, subject, content, emailAttachments);
            }

            redirectAttributes.addFlashAttribute("successMessage",
                    "تم إرسال البريد الإلكتروني بنجاح إلى " + allEmails.size() + " مستلم");
        } catch (MessagingException e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "حدث خطأ أثناء إرسال البريد: " + e.getMessage());
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "حدث خطأ أثناء معالجة المرفقات: " + e.getMessage());
        }

        return "redirect:/admin/dashboard#email-section";
    }
    // Statistics endpoints

    // Student statistics endpoints
    @GetMapping("/admin/statistics/students-moammam")
    @ResponseBody
    public Map<String, Long> getStudentsMoammamStats() {
        Map<String, Long> result = new HashMap<>();
        result.put("moammam", studentRepository.countByMoammam("نعم"));
        result.put("nonMoammam", studentRepository.countByMoammam("لا"));
        return result;
    }

    @GetMapping("/admin/statistics/students-marital")
    @ResponseBody
    public Map<String, Long> getStudentsMaritalStats() {
        return studentRepository.countByMaritalStatus()
                .stream()
                .collect(Collectors.toMap(
                        obj -> (String) obj[0],
                        obj -> (Long) obj[1]
                ));
    }

    @GetMapping("/admin/statistics/students-residence")
    @ResponseBody
    public Map<String, Long> getStudentsResidenceStats() {
        return studentRepository.countByResidence()
                .stream()
                .collect(Collectors.toMap(
                        obj -> (String) obj[0],
                        obj -> (Long) obj[1]
                ));
    }

    @GetMapping("/admin/statistics/students-newold")
    @ResponseBody
    public Map<String, Long> getStudentsNewOldStats() {
        return studentRepository.countByNewOrOld()
                .stream()
                .collect(Collectors.toMap(
                        obj -> (String) obj[0],
                        obj -> (Long) obj[1]
                ));
    }


    // Teacher statistics endpoints
    @GetMapping("/admin/statistics/teachers-gender")
    @ResponseBody
    public Map<String, Long> getTeachersGenderStats() {
        return teacherRepository.countByGender()
                .stream()
                .collect(Collectors.toMap(
                        obj -> (String) obj[0],
                        obj -> (Long) obj[1]
                ));
    }

    @GetMapping("/admin/statistics/teachers-moammam")
    @ResponseBody
    public Map<String, Long> getTeachersMoammamStats() {
        return teacherRepository.countByMoammam()
                .stream()
                .collect(Collectors.toMap(
                        obj -> (String) obj[0],
                        obj -> (Long) obj[1]
                ));
    }

    @GetMapping("/admin/statistics/teachers-marital")
    @ResponseBody
    public Map<String, Long> getTeachersMaritalStats() {
        return teacherRepository.countByMaritalStatus()
                .stream()
                .collect(Collectors.toMap(
                        obj -> (String) obj[0],
                        obj -> (Long) obj[1]
                ));
    }

    @GetMapping("/admin/statistics/teachers-residence")
    @ResponseBody
    public Map<String, Long> getTeachersResidenceStats() {
        return teacherRepository.countByResidence()
                .stream()
                .collect(Collectors.toMap(
                        obj -> (String) obj[0],
                        obj -> (Long) obj[1]
                ));
    }




}
package com.example.hawza.service;
import com.example.hawza.model.Class;
import com.example.hawza.model.Student;
import com.example.hawza.repository.ClassRepository;
import com.example.hawza.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ClassService {

    @Autowired
    private ClassRepository classRepository;

    @Autowired
    private StudentRepository studentRepository;


    public Class findById(Long id) {
        return classRepository.findById(id).orElse(null);
    }
    public void removeStudentFromClass(Long classId, Long studentId) {
        Class classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("الشعبة غير موجودة"));
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("الطالب غير موجود"));

        classEntity.removeStudent(student);
        classRepository.save(classEntity);
    }

}

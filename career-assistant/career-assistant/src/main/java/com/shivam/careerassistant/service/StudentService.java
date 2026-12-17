package com.shivam.careerassistant.service;

import com.shivam.careerassistant.entity.Student;
import com.shivam.careerassistant.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // 1. Register Student
    public Student registerStudent(Student student) {
        return studentRepository.save(student);
    }

    // 2. Get All Students
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    // 3. Get Student By ID
    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Student not found with ID: " + id));
    }

    // 4. Search Student By Email
    public Student getStudentByEmail(String email) {
        return studentRepository.findByEmail(email)
                .orElseThrow(() ->
                    new RuntimeException("Student not found with email: " + email));
    }

    // 5. Update Student
    public Student updateStudent(Long id, Student updatedStudent) {

        Student existingStudent = getStudentById(id);

        existingStudent.setFullName(updatedStudent.getFullName());
        existingStudent.setCareerGoal(updatedStudent.getCareerGoal());

        return studentRepository.save(existingStudent);
    }

    // 6. Delete Student
    public String deleteStudent(Long id) {

        Student student = getStudentById(id);

        studentRepository.delete(student);

        return "Student deleted successfully!";
    }
}
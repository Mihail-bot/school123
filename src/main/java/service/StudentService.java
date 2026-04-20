package ru.hogwarts.school123.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.hogwarts.school123.repository.StudentRepository;
import ru.hogwarts.school123.model.Student;

@Service
public class StudentService {

    @Autowired
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student addStudent(Student student) {
        return studentRepository.save(student);
    }

    public Student findStudent(long id) {
        return studentRepository.getById(id);
    }

    public Student editStudent(Student student) {

            return studentRepository.save(student);
    }

    public void deleteStudent(long id) {

                studentRepository.deleteById(id);
    }

    public Collection<Student>getStudentByAgeRange(int ageMin, int ageMax) {

        return studentRepository.findByAgeBetween(ageMin, ageMax);
    }


    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }
}
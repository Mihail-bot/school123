package ru.hogwarts.school123.service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import ru.hogwarts.school123.repository.StudentRepository;
import ru.hogwarts.school123.model.Student;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student addStudent(Student student) {
        if (student.getName() == null || student.getName().isBlank()) {
            throw new IllegalArgumentException("Student name cannot be empty");
        }
        if (student.getAge() < 0 || student.getAge() > 100) {
            throw new IllegalArgumentException("Student age must be between 0 and 100");
        }
        return studentRepository.save(student);
    }

    public Optional<Student> findStudent(long id) {
        return studentRepository.findById(id);
    }

    public Student editStudent(Student student) {
        if (student.getId() == null) {
            throw new IllegalArgumentException("Student ID cannot be null for update");
        }

        return studentRepository.findById(student.getId())
                .map(existingStudent -> {
                    // Обновляем только переданные поля
                    if (student.getName() != null) {
                        existingStudent.setName(student.getName());
                    }
                    if (student.getAge() > 0) {
                        existingStudent.setAge(student.getAge());
                    }
                    return studentRepository.save(existingStudent);
                })
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + student.getId()));
    }

    public void deleteStudent(long id) {
        if (!studentRepository.existsById(id)) {
            throw new RuntimeException("Student not found with id: " + id);
        }
        studentRepository.deleteById(id);
    }

    public Collection<Student> getStudentByAgeRange(int ageMin, int ageMax) {
        if (ageMin > ageMax) {
            throw new IllegalArgumentException("ageMin cannot be greater than ageMax");
        }
        if (ageMin < 0 || ageMax < 0) {
            throw new IllegalArgumentException("Age cannot be negative");
        }
        return studentRepository.findByAgeBetween(ageMin, ageMax);
    }

    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }

    public Collection<Student> findByAge(int age) {
        if (age < 0 || age > 100) {
            throw new IllegalArgumentException("Age must be between 0 and 100");
        }
        return studentRepository.findByAge(age);
    }
    public Optional getFacultyOfStudent(Long id) {
        Student student = studentRepository.findById(id).get();
        if (student != null) {
            return Optional.ofNullable(student.getFaculty());
        }
        return null;
    }


    public long getStudentsCount() {
        return studentRepository.getTotalStudentsCount();
    }

    public Double getAverageAge() {
        return studentRepository.getAverageAge(); // может быть null
    }

    public List<Student> getLastFiveStudents() {
        return studentRepository.findTop5ByOrderByIdDesc();
        // или return studentRepository.findLastFiveStudents(PageRequest.of(0, 5));
    }
}
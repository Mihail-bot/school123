package ru.hogwarts.school123.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.hogwarts.school123.exception.InvalidStudentDataException;
import ru.hogwarts.school123.exception.StudentNotFoundException;
import ru.hogwarts.school123.model.Faculty;
import ru.hogwarts.school123.model.Student;
import ru.hogwarts.school123.repository.StudentRepository;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentService.class);
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional
    public Student addStudent(Student student) {
        log.info("Creating student: {}", student.getName());
        validateStudent(student);
        return studentRepository.save(student);
    }

    public Student findStudentOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }

    public Optional<Student> findStudent(Long id) {
        return studentRepository.findById(id);
    }

    @Transactional
    public Student editStudent(Student student) {
        if (student.getId() == null) {
            throw new InvalidStudentDataException("Student ID cannot be null for update");
        }
        Student existing = findStudentOrThrow(student.getId());
        if (student.getName() != null && !student.getName().isBlank()) {
            existing.setName(student.getName());
        }
        if (student.getAge() > 0) {
            validateAge(student.getAge());
            existing.setAge(student.getAge());
        }
        log.info("Updating student with id: {}", student.getId());
        return studentRepository.save(existing);
    }

    @Transactional
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new StudentNotFoundException(id);
        }
        studentRepository.deleteById(id);
        log.info("Deleted student with id: {}", id);
    }

    public List<Student> findByAge(int age) {
        validateAge(age);
        log.info("Searching students by age: {}", age);
        return studentRepository.findByAge(age);
    }

    public List<Student> getStudentByAgeRange(int ageMin, int ageMax) {
        if (ageMin > ageMax) {
            throw new InvalidStudentDataException("ageMin cannot be greater than ageMax");
        }
        if (ageMin < 0 || ageMax < 0) {
            throw new InvalidStudentDataException("Age cannot be negative");
        }
        log.info("Searching students by age range: {} - {}", ageMin, ageMax);
        return studentRepository.findByAgeBetween(ageMin, ageMax);
    }

    public Optional<Faculty> getFacultyOfStudent(Long studentId) {
        return studentRepository.findById(studentId)
                .map(Student::getFaculty);
    }

    public long getStudentsCount() {
        return studentRepository.count();
    }

    public Double getAverageAge() {
        log.info("GET /student/avg-age");
        return studentRepository.getAverageAge().orElse(0.0); // double автоматически упакуется в Double
    }

    public List<Student> getLastFiveStudents() {
        return studentRepository.findTop5ByOrderByIdDesc();
    }

    private void validateStudent(Student student) {
        if (student == null) {
            throw new InvalidStudentDataException("Student cannot be null");
        }
        if (student.getName() == null || student.getName().isBlank()) {
            throw new InvalidStudentDataException("Student name cannot be empty");
        }
        validateAge(student.getAge());
    }

    private void validateAge(int age) {
        if (age < 0 || age > 100) {
            throw new InvalidStudentDataException("Student age must be between 0 and 100");
        }
    }
}
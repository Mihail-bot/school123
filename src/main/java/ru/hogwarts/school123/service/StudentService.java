package ru.hogwarts.school123.service;

import lombok.extern.slf4j.Slf4j;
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
@Slf4j
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional
    public Student addStudent(Student student) {
        log.info("Was invoked method for add student");
        log.debug("Adding student with data: {}", student);
        try {
            validateStudent(student);
        } catch (InvalidStudentDataException e) {
            log.error("Validation failed for student: {}", student, e);
            throw e;
        }
        Student saved = studentRepository.save(student);
        log.info("Student created successfully with id: {}", saved.getId());
        return saved;
    }

    public Student findStudentOrThrow(Long id) {
        log.info("Was invoked method for find student by id and throw if not found");
        log.debug("Looking for student with id: {}", id);
        return studentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Student with id {} not found", id);
                    return new StudentNotFoundException(id);
                });
    }

    public Optional<Student> findStudent(Long id) {
        log.info("Was invoked method for find student by id (optional)");
        log.debug("Looking for student with id: {}", id);
        Optional<Student> student = studentRepository.findById(id);
        if (student.isEmpty()) {
            log.warn("Student with id {} not found, returning empty optional", id);
        } else {
            log.debug("Found student: {}", student.get());
        }
        return student;
    }

    @Transactional
    public Student editStudent(Student student) {
        log.info("Was invoked method for edit student");
        log.debug("Editing student with data: {}", student);
        if (student.getId() == null) {
            log.error("Student ID is null, cannot update");
            throw new InvalidStudentDataException("Student ID cannot be null for update");
        }
        Student existing = findStudentOrThrow(student.getId());
        if (student.getName() != null && !student.getName().isBlank()) {
            existing.setName(student.getName());
        }
        if (student.getAge() > 0) {
            try {
                validateAge(student.getAge());
            } catch (InvalidStudentDataException e) {
                log.error("Invalid age {} for student id {}", student.getAge(), student.getId(), e);
                throw e;
            }
            existing.setAge(student.getAge());
        }
        Student updated = studentRepository.save(existing);
        log.info("Student with id {} updated successfully", updated.getId());
        return updated;
    }

    @Transactional
    public void deleteStudent(Long id) {
        log.info("Was invoked method for delete student by id");
        log.debug("Attempting to delete student with id: {}", id);
        if (!studentRepository.existsById(id)) {
            log.error("Student with id {} does not exist, cannot delete", id);
            throw new StudentNotFoundException(id);
        }
        studentRepository.deleteById(id);
        log.info("Student with id {} deleted successfully", id);
    }

    public List<Student> findByAge(int age) {
        log.info("Was invoked method for find students by age");
        log.debug("Searching students with age: {}", age);
        try {
            validateAge(age);
        } catch (InvalidStudentDataException e) {
            log.error("Invalid age provided: {}", age, e);
            throw e;
        }
        List<Student> students = studentRepository.findByAge(age);
        log.debug("Found {} students with age {}", students.size(), age);
        return students;
    }

    public List<Student> getStudentByAgeRange(int ageMin, int ageMax) {
        log.info("Was invoked method for get students by age range");
        log.debug("Searching students with age between {} and {}", ageMin, ageMax);
        if (ageMin > ageMax) {
            log.error("ageMin ({}) is greater than ageMax ({})", ageMin, ageMax);
            throw new InvalidStudentDataException("ageMin cannot be greater than ageMax");
        }
        if (ageMin < 0 || ageMax < 0) {
            log.error("Negative age values: ageMin={}, ageMax={}", ageMin, ageMax);
            throw new InvalidStudentDataException("Age cannot be negative");
        }
        List<Student> students = studentRepository.findByAgeBetween(ageMin, ageMax);
        log.debug("Found {} students in age range", students.size());
        return students;
    }

    public Optional<Faculty> getFacultyOfStudent(Long studentId) {
        log.info("Was invoked method for get faculty of student");
        log.debug("Looking for faculty of student with id: {}", studentId);
        Optional<Faculty> faculty = studentRepository.findById(studentId)
                .map(Student::getFaculty);
        if (faculty.isEmpty()) {
            log.warn("No faculty found for student id {} (student may not exist or has no faculty)", studentId);
        } else {
            log.debug("Found faculty: {}", faculty.get());
        }
        return faculty;
    }

    public long getStudentsCount() {
        log.info("Was invoked method for get students count");
        long count = studentRepository.count();
        log.debug("Total students count: {}", count);
        return count;
    }

    public Double getAverageAge() {
        log.info("Was invoked method for get average age of students");
        Double avg = studentRepository.getAverageAge().orElse(0.0);
        log.debug("Average age: {}", avg);
        return avg;
    }

    public List<Student> getLastFiveStudents() {
        log.info("Was invoked method for get last five students");
        List<Student> students = studentRepository.findTop5ByOrderByIdDesc();
        log.debug("Retrieved {} last students", students.size());
        return students;
    }

    private void validateStudent(Student student) {
        if (student == null) {
            log.error("Student is null");
            throw new InvalidStudentDataException("Student cannot be null");
        }
        if (student.getName() == null || student.getName().isBlank()) {
            log.error("Student name is empty or null");
            throw new InvalidStudentDataException("Student name cannot be empty");
        }
        validateAge(student.getAge());
    }

    private void validateAge(int age) {
        if (age < 0 || age > 100) {
            log.error("Invalid age: {}", age);
            throw new InvalidStudentDataException("Student age must be between 0 and 100");
        }
    }
    public List<Student> getAllStudents() {
        return studentRepository.findAll(); // если используется репозиторий
    }
}
package ru.hogwarts.school123.controller;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.hogwarts.school123.model.Faculty;
import ru.hogwarts.school123.model.Student;
import ru.hogwarts.school123.repository.StudentRepository;
import ru.hogwarts.school123.service.StudentService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/student")
@Validated
public class StudentController {

    private final StudentRepository studentRepository;
    private final StudentService studentService;
    private static final Logger log = LoggerFactory.getLogger(StudentController.class);

    // Исправленный конструктор
    public StudentController(StudentRepository studentRepository, StudentService studentService) {
        this.studentRepository = studentRepository;
        this.studentService = studentService;
    }

    @GetMapping("/{id}")
    public Student getStudent(@PathVariable Long id) {
        log.info("GET /student/{}", id);
        return studentService.findStudentOrThrow(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Student createStudent(@Valid @RequestBody Student student) {
        log.info("POST /student, name: {}", student.getName());
        return studentService.addStudent(student);
    }

    @PutMapping("/{id}")
    public Student updateStudent(@PathVariable Long id, @Valid @RequestBody Student student) {
        log.info("PUT /student/{}", id);
        student.setId(id);
        return studentService.editStudent(student);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStudent(@PathVariable Long id) {
        log.info("DELETE /student/{}", id);
        studentService.deleteStudent(id);
    }

    @GetMapping("/age")
    public List<Student> findStudentsByAge(@RequestParam int age) {
        log.info("GET /student/age?age={}", age);
        return studentService.findByAge(age);
    }

    @GetMapping("/age-range")
    public List<Student> getStudentsByAgeRange(@RequestParam int ageMin, @RequestParam int ageMax) {
        log.info("GET /student/age-range?min={}&max={}", ageMin, ageMax);
        return studentService.getStudentByAgeRange(ageMin, ageMax);
    }

    @GetMapping("/{id}/faculty")
    public Faculty getStudentFaculty(@PathVariable Long id) {
        log.info("GET /student/{}/faculty", id);
        return studentService.getFacultyOfStudent(id).orElse(null);
    }

    @GetMapping("/count")
    public long getCount() {
        log.info("GET /student/count");
        return studentService.getStudentsCount();
    }

    // Закомментированный эндпоинт – если нужен, раскомментируйте и используйте сервис
    // @GetMapping("/avg-age")
    // public Double getAverageAge() {
    //     log.info("GET /student/avg-age");
    //     return studentService.getAverageAge();
    // }

    @GetMapping("/last-five")
    public List<Student> getLastFive() {
        log.info("GET /student/last-five");
        return studentService.getLastFiveStudents();
    }

    @GetMapping("/names-starting-with-a")
    public List<String> getStudentNamesStartingWithA() {
        return studentRepository.findAll().stream()
                .map(Student::getName)
                .filter(name -> name != null && name.toUpperCase().startsWith("А"))
                .map(String::toUpperCase)
                .sorted()
                .collect(Collectors.toList());
    }

    @GetMapping("/average-age")
    public double getAverageAge() {
        return studentRepository.findAll().stream()
                .mapToInt(Student::getAge)
                .average()
                .orElse(0.0);
    }
}
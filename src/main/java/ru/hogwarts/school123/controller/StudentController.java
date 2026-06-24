package ru.hogwarts.school123.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.hogwarts.school123.model.Faculty;
import ru.hogwarts.school123.model.Student;
import ru.hogwarts.school123.service.StudentService;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/student")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // Получение студента по ID
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudent(@PathVariable Long id) {
        return studentService.getStudentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Создание студента
    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        Student createdStudent = studentService.addStudent(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdStudent);
    }

    // Редактирование студента
    @PutMapping
    public ResponseEntity<Student> editStudent(@RequestBody Student student) {
        Student foundStudent = studentService.editStudent(student);
        if (foundStudent == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        return ResponseEntity.ok(foundStudent);
    }

    // Удаление студента
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    // Поиск студентов по возрасту
    @GetMapping("/age")
    public ResponseEntity<Collection<Student>> findStudentsByAge(@RequestParam int age) {
        if (age <= 0) {
            return ResponseEntity.badRequest().build();
        }
        Collection<Student> students = studentService.findByAge(age);
        return ResponseEntity.ok(students);
    }

    // Поиск студентов по диапазону возраста
    @GetMapping("/age-range")
    public ResponseEntity<Collection<Student>> getStudentsByAgeRange(
            @RequestParam int ageMin,
            @RequestParam int ageMax) {
        if (ageMin < 0 || ageMax < 0 || ageMin > ageMax) {
            return ResponseEntity.badRequest().build();
        }
        Collection<Student> students = studentService.getStudentByAgeRange(ageMin, ageMax);
        return ResponseEntity.ok(students);
    }

    // Получение факультета студента
    @GetMapping("/{id}/faculty")
    public ResponseEntity<Faculty> getStudentFaculty(@PathVariable Long id) {
        return (ResponseEntity<Faculty>) studentService.getFacultyOfStudent(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok(studentService.getStudentsCount());
    }

    @GetMapping("/avg-age")
    public ResponseEntity<Double> getAverageAge() {
        return ResponseEntity.ok(studentService.getAverageAge());
    }

    @GetMapping("/last-five")
    public ResponseEntity<List<Student>> getLastFive() {
        return ResponseEntity.ok(studentService.getLastFiveStudents());
    }
}
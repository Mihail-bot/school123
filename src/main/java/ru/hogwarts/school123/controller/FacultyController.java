package ru.hogwarts.school123.controller;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.hogwarts.school123.model.Faculty;
import ru.hogwarts.school123.model.Student;
import ru.hogwarts.school123.service.FacultyService;

import java.util.List;

@RestController
@RequestMapping("/faculty")
@Validated
public class FacultyController {

    private static final Logger log = LoggerFactory.getLogger(FacultyController.class);
    private final FacultyService facultyService;

    public FacultyController(FacultyService facultyService) {
        this.facultyService = facultyService;
    }

    @GetMapping("/{id}")
    public Faculty getFaculty(@PathVariable Long id) {
        log.info("GET /faculty/{}", id);
        return facultyService.findFaculty(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Faculty createFaculty(@Valid @RequestBody Faculty faculty) {
        log.info("POST /faculty, name: {}", faculty.getName());
        return facultyService.addFaculty(faculty);
    }

    @PutMapping("/{id}")
    public Faculty updateFaculty(@PathVariable Long id, @Valid @RequestBody Faculty faculty) {
        log.info("PUT /faculty/{}", id);
        faculty.setId(id);
        return facultyService.editFaculty(faculty);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFaculty(@PathVariable Long id) {
        log.info("DELETE /faculty/{}", id);
        facultyService.deleteFaculty(id);
    }

    @GetMapping
    public List<Faculty> getFaculties(@RequestParam(required = false) String color) {
        log.info("GET /faculty, color: {}", color);
        return facultyService.findFaculties(color);
    }

    @GetMapping("/search")
    public List<Faculty> searchFaculties(@RequestParam String query) {
        log.info("GET /faculty/search?query={}", query);
        return facultyService.searchFaculties(query);
    }

    @GetMapping("/{id}/students")
    public List<Student> getFacultyStudents(@PathVariable Long id) {
        log.info("GET /faculty/{}/students", id);
        return facultyService.getStudentsByFacultyId(id);
    }

    @GetMapping("/count")
    public long getCount() {
        log.info("GET /faculty/count");
        return facultyService.countFaculties();
    }

    @GetMapping("/{id}/students/count")
    public long countStudentsOnFaculty(@PathVariable Long id) {
        log.info("GET /faculty/{}/students/count", id);
        return facultyService.countStudentsOnFaculty(id);
    }
}
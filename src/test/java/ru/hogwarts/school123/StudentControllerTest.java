package ru.hogwarts.school123.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.annotation.DirtiesContext;
import ru.hogwarts.school123.model.Faculty;
import ru.hogwarts.school123.model.Student;
import ru.hogwarts.school123.repository.FacultyRepository;
import ru.hogwarts.school123.repository.StudentRepository;

import java.util.Arrays;
import java.util.Collection;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class StudentControllerTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private FacultyRepository facultyRepository;

    private final String BASE_URL = "/student";

    // Тестовые данные
    private Student createTestStudent() {
        Student student = new Student();
        student.setName("Harry Potter");
        student.setAge(15);
        return student;
    }

    private Student createSavedStudent() {
        Student student = createTestStudent();
        return studentRepository.save(student);
    }

    private Faculty createTestFaculty() {
        Faculty faculty = new Faculty();
        faculty.setName("Gryffindor");
        faculty.setColor("Red and Gold");
        return faculty;
    }

    private Faculty createSavedFaculty() {
        Faculty faculty = createTestFaculty();
        return facultyRepository.save(faculty);
    }

    // 1. Тест для GET /student/{id} - получение студента по ID
    @Test
    void getStudentById_ShouldReturnStudent_WhenStudentExists() {
        // Given
        Student savedStudent = createSavedStudent();

        // When
        ResponseEntity<Student> response = restTemplate.getForEntity(
                BASE_URL + "/" + savedStudent.getId(),
                Student.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(savedStudent.getId());
        assertThat(response.getBody().getName()).isEqualTo(savedStudent.getName());
        assertThat(response.getBody().getAge()).isEqualTo(savedStudent.getAge());
    }

    // 2. Тест для POST /student - создание студента
    @Test
    void createStudent_ShouldReturnCreatedStudent_WhenStudentIsValid() {
        // Given
        Student newStudent = createTestStudent();

        // When
        ResponseEntity<Student> response = restTemplate.postForEntity(
                BASE_URL,
                newStudent,
                Student.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo(newStudent.getName());
        assertThat(response.getBody().getAge()).isEqualTo(newStudent.getAge());

        // Проверяем, что студент действительно сохранен в БД
        assertTrue(studentRepository.findById(response.getBody().getId()).isPresent());
    }

    // 3. Тест для PUT /student - редактирование студента
    @Test
    void editStudent_ShouldReturnUpdatedStudent_WhenStudentExists() {
        // Given
        Student savedStudent = createSavedStudent();
        savedStudent.setName("Hermione Granger");
        savedStudent.setAge(16);

        // When
        HttpEntity<Student> requestEntity = new HttpEntity<>(savedStudent);
        ResponseEntity<Student> response = restTemplate.exchange(
                BASE_URL,
                HttpMethod.PUT,
                requestEntity,
                Student.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(savedStudent.getId());
        assertThat(response.getBody().getName()).isEqualTo("Hermione Granger");
        assertThat(response.getBody().getAge()).isEqualTo(16);

        // Проверяем обновление в БД
        Student updatedFromDb = studentRepository.findById(savedStudent.getId()).orElse(null);
        assertThat(updatedFromDb).isNotNull();
        assertThat(updatedFromDb.getName()).isEqualTo("Hermione Granger");
    }

    // 4. Тест для DELETE /student/{id} - удаление студента
    @Test
    void deleteStudent_ShouldReturnNoContent_WhenStudentExists() {
        // Given
        Student savedStudent = createSavedStudent();

        // When
        ResponseEntity<Void> response = restTemplate.exchange(
                BASE_URL + "/" + savedStudent.getId(),
                HttpMethod.DELETE,
                null,
                Void.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        // Проверяем, что студент удален из БД
        assertFalse(studentRepository.findById(savedStudent.getId()).isPresent());
    }

    // 5. Тест для GET /student/age - поиск студентов по возрасту
    @Test
    void findStudentsByAge_ShouldReturnStudents_WhenAgeIsValid() {
        // Given
        Student student1 = new Student();
        student1.setName("Ron Weasley");
        student1.setAge(14);
        studentRepository.save(student1);

        Student student2 = new Student();
        student2.setName("Draco Malfoy");
        student2.setAge(14);
        studentRepository.save(student2);

        Student student3 = new Student();
        student3.setName("Cedric Diggory");
        student3.setAge(17);
        studentRepository.save(student3);

        // When
        ResponseEntity<Student[]> response = restTemplate.getForEntity(
                BASE_URL + "/age?age=14",
                Student[].class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();

        Collection<Student> students = Arrays.asList(Objects.requireNonNull(response.getBody()));
        assertThat(students).hasSize(2);
        assertThat(students).extracting(Student::getName)
                .containsExactlyInAnyOrder("Ron Weasley", "Draco Malfoy");
        assertThat(students).allMatch(student -> student.getAge() == 14);
    }

    // 6. Тест для GET /student/age-range - поиск студентов по диапазону возраста
    @Test
    void getStudentsByAgeRange_ShouldReturnStudents_WhenAgeRangeIsValid() {
        // Given
        Student student1 = new Student();
        student1.setName("Harry Potter");
        student1.setAge(15);
        studentRepository.save(student1);

        Student student2 = new Student();
        student2.setName("Hermione Granger");
        student2.setAge(16);
        studentRepository.save(student2);

        Student student3 = new Student();
        student3.setName("Luna Lovegood");
        student3.setAge(14);
        studentRepository.save(student3);

        Student student4 = new Student();
        student4.setName("Neville Longbottom");
        student4.setAge(17);
        studentRepository.save(student4);

        // When
        ResponseEntity<Student[]> response = restTemplate.getForEntity(
                BASE_URL + "/age-range?ageMin=15&ageMax=16",
                Student[].class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();

        Collection<Student> students = Arrays.asList(Objects.requireNonNull(response.getBody()));
        assertThat(students).hasSize(2);
        assertThat(students).extracting(Student::getName)
                .containsExactlyInAnyOrder("Harry Potter", "Hermione Granger");
        assertThat(students).allMatch(student ->
                student.getAge() >= 15 && student.getAge() <= 16);
    }

    // 7. Тест для GET /student/{id}/faculty - получение факультета студента
    @Test
    void getStudentFaculty_ShouldReturnFaculty_WhenStudentHasFaculty() {
        // Given
        Student student = createSavedStudent();
        Faculty faculty = createSavedFaculty();


        faculty.setName("Gryffindor");

        facultyRepository.save(faculty);

        student.setFaculty(faculty);
        studentRepository.save(student);

        // When
        ResponseEntity<Faculty> response = restTemplate.getForEntity(
                BASE_URL + "/" + student.getId() + "/faculty",
                Faculty.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Gryffindor");
        assertThat(response.getBody().getColor()).isEqualTo("Red and Gold");
    }

    // Дополнительные тесты для проверки граничных случаев:

    @Test
    void getStudentById_ShouldReturnNotFound_WhenStudentDoesNotExist() {
        // When
        ResponseEntity<Student> response = restTemplate.getForEntity(
                BASE_URL + "/99999",
                Student.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void findStudentsByAge_ShouldReturnBadRequest_WhenAgeIsInvalid() {
        // When
        ResponseEntity<Student[]> response = restTemplate.getForEntity(
                BASE_URL + "/age?age=-5",
                Student[].class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void getStudentsByAgeRange_ShouldReturnBadRequest_WhenAgeRangeIsInvalid() {
        // When
        ResponseEntity<Student[]> response = restTemplate.getForEntity(
                BASE_URL + "/age-range?ageMin=20&ageMax=10",
                Student[].class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
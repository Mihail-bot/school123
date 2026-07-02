package ru.hogwarts.school123.repository;

import ru.hogwarts.school123.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // Поиск по имени
    List<Student> findByName(String name);

    // Поиск по точному возрасту
    List<Student> findByAge(int age);

    // Поиск по диапазону возрастов
    List<Student> findByAgeBetween(int minAge, int maxAge);

    // Подсчёт студентов на факультете
    long countByFacultyId(Long facultyId);

    // Средний возраст студентов
    @Query("SELECT AVG(s.age) FROM Student s")
    Optional<Double> getAverageAge();

    // Получение последних 5 добавленных студентов (по убыванию ID)
    List<Student> findTop5ByOrderByIdDesc();
}

package ru.hogwarts.school123.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.hogwarts.school123.model.Student;

import java.awt.print.Pageable;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // Необходимые методы для StudentService
    Collection<Student> findByAgeBetween(int ageMin, int ageMax);

    Collection<Student> findByAge(int age);

    // Дополнительные полезные методы
    Optional<Student> findById(Long id);

    List<Student> findAll();

    List<Student> findTop5ByOrderByIdDesc();

    void deleteById(Long id);

    boolean existsById(Long id);

    // Дополнительные запросы для расширения функциональности
    @Query("SELECT s FROM Student s WHERE s.age >= :minAge ORDER BY s.age")
    List<Student> findStudentsByMinAge(@org.springframework.data.repository.query.Param("minAge") int minAge);

    @Query("SELECT s FROM Student s WHERE s.age <= :maxAge ORDER BY s.age DESC")
    List<Student> findStudentsByMaxAge(@org.springframework.data.repository.query.Param("maxAge") int maxAge);

    @Query("SELECT COUNT(s) FROM Student s")
    long getTotalStudentsCount();

    @Query("SELECT AVG(s.age) FROM Student s")
    Double getAverageAge();

    @Query("SELECT s FROM Student s ORDER BY s.id DESC")
    List<Student> findLastFiveStudents(Pageable pageable);
}
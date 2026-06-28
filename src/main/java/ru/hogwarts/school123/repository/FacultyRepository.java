package ru.hogwarts.school123.repository;

import ru.hogwarts.school123.model.Faculty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FacultyRepository extends JpaRepository<Faculty, Long> {

    // Все эти методы возвращают List<Faculty> (так как наследуем JpaRepository)
    List<Faculty> findByColorContainingIgnoreCase(String color);

    List<Faculty> findByNameContainingIgnoreCaseOrColorContainingIgnoreCase(String name, String color);

    Optional<Faculty> findByNameIgnoreCase(String name);
}

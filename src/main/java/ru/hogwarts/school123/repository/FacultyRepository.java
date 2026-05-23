package ru.hogwarts.school123.repository;



import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;

@Repository
public interface FacultyRepository extends JpaRepository<ru.hogwarts.school123.model.Faculty, Long> {

    Collection<ru.hogwarts.school123.model.Faculty> findByNameContainingIgnoreCaseOrColorContainingIgnoreCase(String name, String color);
}

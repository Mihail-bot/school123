package ru.hogwarts.school123.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.hogwarts.school123.model.Faculty;

import java.util.Collection;
import java.util.List;

@Repository
public interface FacultyRepository extends JpaRepository<Faculty, Long> {

    // Вариант 1: Использование производного запроса (как у вас, но с импортом)
    Collection<Faculty> findByNameContainingIgnoreCaseOrColorContainingIgnoreCase(String name, String color);

    // Вариант 2: Более гибкий поиск с несколькими параметрами
    @Query("SELECT f FROM Faculty f WHERE " +
            "(:name IS NULL OR LOWER(f.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
            "(:color IS NULL OR LOWER(f.color) LIKE LOWER(CONCAT('%', :color, '%')))")
    List<Faculty> searchFaculties(@Param("name") String name,
                                  @Param("color") String color);

    // Вариант 3: Поиск только по имени
    Collection<Faculty> findByNameContainingIgnoreCase(String name);

    // Вариант 4: Поиск только по цвету
    Collection<Faculty> findByColorContainingIgnoreCase(String color);

    // Поиск с сортировкой
    Collection<Faculty> findByNameContainingIgnoreCaseOrderByNameAsc(String name);

    // Проверка существования
    boolean existsByNameIgnoreCase(String name);

    // Удаление по имени
    void deleteByName(String name);

    // Подсчет факультетов по цвету
    long countByColor(String color);
}

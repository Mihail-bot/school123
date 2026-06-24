package ru.hogwarts.school123.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.hogwarts.school123.model.Avatar;

import java.util.Optional;

/**
 * Репозиторий для работы с сущностью {@link Avatar}.
 * Предоставляет методы для пагинации и оптимизированной загрузки.
 */
@Repository
public interface AvatarRepository extends JpaRepository<Avatar, Long> {

    // ---------- Стандартная пагинация (без JOIN FETCH) ----------
    // Метод findAll(Pageable) уже доступен от JpaRepository.
    // Используйте его, если не нужна подгрузка связанных сущностей.

    // ---------- Пагинация с сортировкой по ID (по убыванию) ----------
    // Производный метод – сортировка по полю id в порядке убывания
    Page<Avatar> findAllByOrderByIdDesc(Pageable pageable);

    // ---------- Пагинация с сортировкой по ID (по возрастанию) ----------
    Page<Avatar> findAllByOrderById(Pageable pageable);

    // ---------- Оптимизированная пагинация с JOIN FETCH (избегает N+1) ----------
    // Если Avatar имеет связь @ManyToOne или @OneToOne со Student,
    // этот метод подгрузит студента одним запросом.
    @Query("SELECT a FROM Avatar a JOIN FETCH a.student ORDER BY a.id DESC")
    Page<Avatar> findAllWithStudent(Pageable pageable);

    Optional<Avatar> findByStudentId(Long studentId);

    // Альтернативный вариант с @EntityGraph (если предпочитаете аннотации)
    // @EntityGraph(attributePaths = "student")
    // Page<Avatar> findAll(Pageable pageable);
}

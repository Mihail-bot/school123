package ru.hogwarts.school123.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.hogwarts.school123.model.Faculty;
import ru.hogwarts.school123.repository.FacultyRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Service
public class FacultyService {

    private final FacultyRepository facultyRepository;

    @Autowired
    public FacultyService(FacultyRepository facultyRepository) {
        this.facultyRepository = facultyRepository;
    }

    @Transactional
    public Faculty addFaculty(Faculty faculty) {
        validateFaculty(faculty);
        return facultyRepository.save(faculty);
    }

    @Transactional
    public Faculty editFaculty(Faculty faculty) {
        validateFaculty(faculty);
        if (faculty.getId() == null || !facultyRepository.existsById(faculty.getId())) {
            throw new IllegalArgumentException("Faculty with id " + faculty.getId() + " does not exist");
        }
        return facultyRepository.save(faculty);
    }

    @Transactional(readOnly = true)
    public Faculty findFaculty(Long id) {
        return facultyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Faculty with id " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public Optional<Faculty> getFacultyById(Long id) {
        return facultyRepository.findById(id);
    }

    @Transactional
    public void deleteFaculty(Long id) {
        if (!facultyRepository.existsById(id)) {
            throw new IllegalArgumentException("Faculty with id " + id + " does not exist");
        }
        facultyRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Collection<Faculty> findByColor(String color) {
        if (color == null || color.trim().isEmpty()) {
            return List.of(); // или throw new IllegalArgumentException("Color cannot be empty");
        }
        // Используем метод репозитория вместо ручной фильтрации
        return facultyRepository.findByColorContainingIgnoreCase(color);
    }

    @Transactional(readOnly = true)
    public Collection<Faculty> searchFaculties(String query) {
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }
        return facultyRepository.findByNameContainingIgnoreCaseOrColorContainingIgnoreCase(query, query);
    }

    @Transactional(readOnly = true)
    public List<Faculty> findAllFaculties() {
        return facultyRepository.findAll();
    }

    @Transactional(readOnly = true)
    public long countFaculties() {
        return facultyRepository.count();
    }

    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return facultyRepository.existsById(id);
    }

    // Вспомогательные методы

    private void validateFaculty(Faculty faculty) {
        if (faculty == null) {
            throw new IllegalArgumentException("Faculty cannot be null");
        }
        if (faculty.getName() == null || faculty.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Faculty name cannot be empty");
        }
        if (faculty.getColor() == null || faculty.getColor().trim().isEmpty()) {
            throw new IllegalArgumentException("Faculty color cannot be empty");
        }
    }

    // Методы для работы со студентами факультета

    @Transactional(readOnly = true)
    public Collection<ru.hogwarts.school123.model.Student> getStudentsByFacultyId(Long facultyId) {
        Faculty faculty = findFaculty(facultyId);
        return faculty.getStudents();
    }

    @Transactional(readOnly = true)
    public long countStudentsOnFaculty(Long facultyId) {
        Faculty faculty = findFaculty(facultyId);
        return faculty.getStudents().size();
    }
}
package ru.hogwarts.school123.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.hogwarts.school123.exception.FacultyAlreadyExistsException;
import ru.hogwarts.school123.exception.FacultyNotFoundException;
import ru.hogwarts.school123.exception.InvalidFacultyDataException;
import ru.hogwarts.school123.model.Faculty;
import ru.hogwarts.school123.model.Student;
import ru.hogwarts.school123.repository.FacultyRepository;
import ru.hogwarts.school123.repository.StudentRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
@Transactional(readOnly = true)
public class FacultyService {

    private static final Logger log = LoggerFactory.getLogger(FacultyService.class);
    private final FacultyRepository facultyRepository;
    private final StudentRepository studentRepository;

    public List<Faculty> getAllFaculties() {
        // Способ 1: через StreamSupport
        return StreamSupport.stream(facultyRepository.findAll().spliterator(), false)
                .collect(Collectors.toList());


    }


    public FacultyService(FacultyRepository facultyRepository, StudentRepository studentRepository) {
        this.facultyRepository = facultyRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional
    public Faculty addFaculty(Faculty faculty) {
        log.info("Creating faculty: {}", faculty.getName());
        validateFaculty(faculty);
        checkNameUniqueness(faculty.getName(), null);
        return facultyRepository.save(faculty);
    }

    public Faculty findFaculty(Long id) {
        return facultyRepository.findById(id)
                .orElseThrow(() -> new FacultyNotFoundException(id));
    }

    public Optional<Faculty> getFacultyById(Long id) {
        return facultyRepository.findById(id);
    }

    @Transactional
    public Faculty editFaculty(Faculty faculty) {
        if (faculty.getId() == null) {
            throw new InvalidFacultyDataException("Faculty ID cannot be null for update");
        }
        Faculty existing = findFaculty(faculty.getId());
        validateFaculty(faculty);
        checkNameUniqueness(faculty.getName(), faculty.getId());
        existing.setName(faculty.getName());
        existing.setColor(faculty.getColor());
        log.info("Updating faculty with id: {}", faculty.getId());
        return facultyRepository.save(existing);
    }

    @Transactional
    public void deleteFaculty(Long id) {
        if (!facultyRepository.existsById(id)) {
            throw new FacultyNotFoundException(id);
        }
        facultyRepository.deleteById(id);
        log.info("Deleted faculty with id: {}", id);
    }

    public List<Faculty> findFaculties(String color) {
        if (color != null && !color.isBlank()) {
            log.info("Searching faculties by color: {}", color);
            return facultyRepository.findByColorContainingIgnoreCase(color);
        }
        log.info("Returning all faculties");
        return facultyRepository.findAll();
    }

    public List<Faculty> searchFaculties(String query) {
        if (query == null || query.isBlank()) {
            log.info("Empty query, returning all faculties");
            return facultyRepository.findAll();
        }
        log.info("Searching faculties by query: {}", query);
        return facultyRepository.findByNameContainingIgnoreCaseOrColorContainingIgnoreCase(query, query);
    }

    public List<Student> getStudentsByFacultyId(Long facultyId) {
        Faculty faculty = findFaculty(facultyId);
        return List.copyOf(faculty.getStudents());
    }

    public long countStudentsOnFaculty(Long facultyId) {
        findFaculty(facultyId);
        return studentRepository.countByFacultyId(facultyId);
    }

    public long countFaculties() {
        return facultyRepository.count();
    }

    public boolean existsById(Long id) {
        return facultyRepository.existsById(id);
    }

    private void validateFaculty(Faculty faculty) {
        if (faculty == null) {
            throw new InvalidFacultyDataException("Faculty cannot be null");
        }
        if (faculty.getName() == null || faculty.getName().isBlank()) {
            throw new InvalidFacultyDataException("Faculty name cannot be empty");
        }
        if (faculty.getColor() == null || faculty.getColor().isBlank()) {
            throw new InvalidFacultyDataException("Faculty color cannot be empty");
        }
        if (faculty.getName().length() > 100) {
            throw new InvalidFacultyDataException("Faculty name is too long (max 100 characters)");
        }
        if (faculty.getColor().length() > 50) {
            throw new InvalidFacultyDataException("Faculty color is too long (max 50 characters)");
        }
    }

    private void checkNameUniqueness(String name, Long excludeId) {
        Optional<Faculty> existing = facultyRepository.findByNameIgnoreCase(name);
        if (existing.isPresent() && !existing.get().getId().equals(excludeId)) {
            throw new FacultyAlreadyExistsException("Faculty with name '" + name + "' already exists");
        }
    }
}
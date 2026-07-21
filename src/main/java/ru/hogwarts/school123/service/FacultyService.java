package ru.hogwarts.school123.service;

import lombok.extern.slf4j.Slf4j;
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

@Service
@Transactional(readOnly = true)
@Slf4j
public class FacultyService {

    private final FacultyRepository facultyRepository;
    private final StudentRepository studentRepository;

    public FacultyService(FacultyRepository facultyRepository, StudentRepository studentRepository) {
        this.facultyRepository = facultyRepository;
        this.studentRepository = studentRepository;
    }

    public List<Faculty> getAllFaculties() {
        log.info("Was invoked method for get all faculties");
        List<Faculty> faculties = facultyRepository.findAll();
        log.debug("Found {} faculties", faculties.size());
        return faculties;
    }

    @Transactional
    public Faculty addFaculty(Faculty faculty) {
        log.info("Was invoked method for add faculty");
        log.debug("Adding faculty with data: {}", faculty);
        try {
            validateFaculty(faculty);
            checkNameUniqueness(faculty.getName(), null);
        } catch (InvalidFacultyDataException | FacultyAlreadyExistsException e) {
            log.error("Validation failed for faculty: {}", faculty, e);
            throw e;
        }
        Faculty saved = facultyRepository.save(faculty);
        log.info("Faculty created successfully with id: {}", saved.getId());
        return saved;
    }

    public Faculty findFaculty(Long id) {
        log.info("Was invoked method for find faculty by id and throw if not found");
        log.debug("Looking for faculty with id: {}", id);
        return facultyRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Faculty with id {} not found", id);
                    return new FacultyNotFoundException(id);
                });
    }

    public Optional<Faculty> getFacultyById(Long id) {
        log.info("Was invoked method for get faculty by id (optional)");
        log.debug("Looking for faculty with id: {}", id);
        Optional<Faculty> faculty = facultyRepository.findById(id);
        if (faculty.isEmpty()) {
            log.warn("Faculty with id {} not found, returning empty optional", id);
        } else {
            log.debug("Found faculty: {}", faculty.get());
        }
        return faculty;
    }

    @Transactional
    public Faculty editFaculty(Faculty faculty) {
        log.info("Was invoked method for edit faculty");
        log.debug("Editing faculty with data: {}", faculty);
        if (faculty.getId() == null) {
            log.error("Faculty ID is null, cannot update");
            throw new InvalidFacultyDataException("Faculty ID cannot be null for update");
        }
        Faculty existing = findFaculty(faculty.getId());
        try {
            validateFaculty(faculty);
            checkNameUniqueness(faculty.getName(), faculty.getId());
        } catch (InvalidFacultyDataException | FacultyAlreadyExistsException e) {
            log.error("Validation failed for faculty update: {}", faculty, e);
            throw e;
        }
        existing.setName(faculty.getName());
        existing.setColor(faculty.getColor());
        Faculty updated = facultyRepository.save(existing);
        log.info("Faculty with id {} updated successfully", updated.getId());
        return updated;
    }

    @Transactional
    public void deleteFaculty(Long id) {
        log.info("Was invoked method for delete faculty by id");
        log.debug("Attempting to delete faculty with id: {}", id);
        if (!facultyRepository.existsById(id)) {
            log.error("Faculty with id {} does not exist, cannot delete", id);
            throw new FacultyNotFoundException(id);
        }
        facultyRepository.deleteById(id);
        log.info("Faculty with id {} deleted successfully", id);
    }

    public List<Faculty> findFaculties(String color) {
        log.info("Was invoked method for find faculties by color");
        log.debug("Searching with color: {}", color);
        List<Faculty> faculties;
        if (color != null && !color.isBlank()) {
            faculties = facultyRepository.findByColorContainingIgnoreCase(color);
        } else {
            log.warn("Color is empty or null, returning all faculties");
            faculties = facultyRepository.findAll();
        }
        log.debug("Found {} faculties", faculties.size());
        return faculties;
    }

    public List<Faculty> searchFaculties(String query) {
        log.info("Was invoked method for search faculties by query");
        log.debug("Searching with query: {}", query);
        List<Faculty> faculties;
        if (query == null || query.isBlank()) {
            log.warn("Query is empty, returning all faculties");
            faculties = facultyRepository.findAll();
        } else {
            faculties = facultyRepository.findByNameContainingIgnoreCaseOrColorContainingIgnoreCase(query, query);
        }
        log.debug("Found {} faculties", faculties.size());
        return faculties;
    }

    public List<Student> getStudentsByFacultyId(Long facultyId) {
        log.info("Was invoked method for get students by faculty id");
        log.debug("Looking for faculty with id: {}", facultyId);
        Faculty faculty = findFaculty(facultyId); // уже логгирует внутри
        List<Student> students = List.copyOf(faculty.getStudents());
        log.debug("Found {} students on faculty", students.size());
        return students;
    }

    public long countStudentsOnFaculty(Long facultyId) {
        log.info("Was invoked method for count students on faculty");
        log.debug("Counting students for faculty id: {}", facultyId);
        findFaculty(facultyId); // проверяем существование
        long count = studentRepository.countByFacultyId(facultyId);
        log.debug("Faculty {} has {} students", facultyId, count);
        return count;
    }

    public long countFaculties() {
        log.info("Was invoked method for count faculties");
        long count = facultyRepository.count();
        log.debug("Total faculties count: {}", count);
        return count;
    }

    public boolean existsById(Long id) {
        log.info("Was invoked method for check faculty existence by id");
        log.debug("Checking existence for id: {}", id);
        boolean exists = facultyRepository.existsById(id);
        log.debug("Faculty with id {} exists: {}", id, exists);
        return exists;
    }

    private void validateFaculty(Faculty faculty) {
        log.debug("Validating faculty: {}", faculty);
        if (faculty == null) {
            log.error("Faculty is null");
            throw new InvalidFacultyDataException("Faculty cannot be null");
        }
        if (faculty.getName() == null || faculty.getName().isBlank()) {
            log.error("Faculty name is empty or null");
            throw new InvalidFacultyDataException("Faculty name cannot be empty");
        }
        if (faculty.getColor() == null || faculty.getColor().isBlank()) {
            log.error("Faculty color is empty or null");
            throw new InvalidFacultyDataException("Faculty color cannot be empty");
        }
        if (faculty.getName().length() > 100) {
            log.error("Faculty name is too long: {}", faculty.getName().length());
            throw new InvalidFacultyDataException("Faculty name is too long (max 100 characters)");
        }
        if (faculty.getColor().length() > 50) {
            log.error("Faculty color is too long: {}", faculty.getColor().length());
            throw new InvalidFacultyDataException("Faculty color is too long (max 50 characters)");
        }
        log.debug("Faculty validation passed");
    }

    private void checkNameUniqueness(String name, Long excludeId) {
        log.debug("Checking name uniqueness for: {}, excluding id: {}", name, excludeId);
        Optional<Faculty> existing = facultyRepository.findByNameIgnoreCase(name);
        if (existing.isPresent() && !existing.get().getId().equals(excludeId)) {
            log.error("Faculty with name '{}' already exists (id: {})", name, existing.get().getId());
            throw new FacultyAlreadyExistsException("Faculty with name '" + name + "' already exists");
        }
        log.debug("Name uniqueness check passed");
    }
}
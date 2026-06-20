package ru.hogwarts.school123.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.hogwarts.school123.model.Faculty;
import ru.hogwarts.school123.model.Student;
import ru.hogwarts.school123.service.FacultyService;

import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FacultyController.class)
class FacultyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FacultyService facultyService;

    private Faculty gryffindor;
    private Faculty slytherin;
    private Student harry;

    @BeforeEach
    void setUp() {
        gryffindor = new Faculty(1L, "Gryffindor", "Red");
        slytherin = new Faculty(2L, "Slytherin", "Green");
        harry = new Student();
        harry.setId(1L);
        harry.setName("Harry Potter");
        harry.setFaculty(gryffindor);
    }

    @Test
    void testCreateFaculty() throws Exception {
        when(facultyService.addFaculty(any(Faculty.class))).thenReturn(gryffindor);

        mockMvc.perform(post("/faculty")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(gryffindor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("Gryffindor")))
                .andExpect(jsonPath("$.color", is("Red")));

        verify(facultyService, times(1)).addFaculty(any(Faculty.class));
    }

    @Test
    void testGetFaculty() throws Exception {
        when(facultyService.findFaculty(1L)).thenReturn(gryffindor);

        mockMvc.perform(get("/faculty/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("Gryffindor")))
                .andExpect(jsonPath("$.color", is("Red")));

        verify(facultyService, times(1)).findFaculty(1L);
    }

    @Test
    void testGetFacultyNotFound() throws Exception {
        when(facultyService.findFaculty(999L))
                .thenThrow(new IllegalArgumentException("Faculty not found"));

        mockMvc.perform(get("/faculty/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateFaculty() throws Exception {
        Faculty updated = new Faculty(1L, "Gryffindor Updated", "Gold");
        when(facultyService.editFaculty(any(Faculty.class))).thenReturn(updated);

        mockMvc.perform(put("/faculty")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Gryffindor Updated")))
                .andExpect(jsonPath("$.color", is("Gold")));

        verify(facultyService, times(1)).editFaculty(any(Faculty.class));
    }

    @Test
    void testDeleteFaculty() throws Exception {
        doNothing().when(facultyService).deleteFaculty(1L);

        mockMvc.perform(delete("/faculty/1"))
                .andExpect(status().isOk());

        verify(facultyService, times(1)).deleteFaculty(1L);
    }

    @Test
    void testGetFacultiesByColor() throws Exception {
        Collection<Faculty> faculties = Arrays.asList(gryffindor);
        when(facultyService.findByColor("Red")).thenReturn(faculties);

        mockMvc.perform(get("/faculty/color/Red"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Gryffindor")));

        verify(facultyService, times(1)).findByColor("Red");
    }

    @Test
    void testSearchFaculties() throws Exception {
        Collection<Faculty> faculties = Arrays.asList(gryffindor, slytherin);
        when(facultyService.searchFaculties("Gryffindor")).thenReturn(faculties);

        mockMvc.perform(get("/faculty/search")
                        .param("query", "Gryffindor"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        verify(facultyService, times(1)).searchFaculties("Gryffindor");
    }

    @Test
    void testGetFacultyStudents() throws Exception {
        Collection<Student> students = Arrays.asList(harry);
        when(facultyService.getStudentsByFacultyId(1L)).thenReturn(students);

        mockMvc.perform(get("/faculty/1/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Harry Potter")));

        verify(facultyService, times(1)).getStudentsByFacultyId(1L);
    }

    @Test
    void testGetAllFaculties() throws Exception {
        Collection<Faculty> faculties = Arrays.asList(gryffindor, slytherin);
        when(facultyService.findAllFaculties()).thenReturn(Arrays.asList(gryffindor, slytherin));

        mockMvc.perform(get("/faculty/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        verify(facultyService, times(1)).findAllFaculties();
    }
}

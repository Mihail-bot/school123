package ru.hogwarts.school123;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.hogwarts.school123.controller.FacultyController;
import ru.hogwarts.school123.model.Faculty;
import ru.hogwarts.school123.model.Student;
import ru.hogwarts.school123.service.FacultyService;

import java.util.Arrays;
import java.util.Collections;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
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

        reset(facultyService);
    }

    // ... существующие тесты ...

    @Test
    void testSearchFacultiesWithEmptyQuery() throws Exception {
        when(facultyService.searchFaculties("")).thenReturn(Arrays.asList(gryffindor, slytherin));

        mockMvc.perform(get("/faculty/search")
                        .param("query", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        verify(facultyService, times(1)).searchFaculties("");
    }

    @Test
    void testSearchFacultiesWithNullQuery() throws Exception {
        mockMvc.perform(get("/faculty/search"))
                .andExpect(status().isBadRequest());

        verify(facultyService, never()).searchFaculties(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Red", "Green", "Blue"})
    void testGetFacultiesByColorParameterized(String color) throws Exception {
        when(facultyService.findByColor(color)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/faculty/color/" + color))
                .andExpect(status().isOk());

        verify(facultyService, times(1)).findByColor(color);
    }

    @Test
    void testCreateDuplicateFaculty() throws Exception {
        when(facultyService.addFaculty(any(Faculty.class)))
                .thenThrow(new IllegalArgumentException("Faculty already exists"));

        mockMvc.perform(post("/faculty")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(gryffindor)))
                .andExpect(status().isConflict())
                .andExpect(content().string(containsString("Faculty already exists")));

        verify(facultyService, times(1)).addFaculty(any(Faculty.class));
    }

    @Test
    void testDeleteFacultyReturnsNoContent() throws Exception {
        doNothing().when(facultyService).deleteFaculty(1L);

        mockMvc.perform(delete("/faculty/1"))
                .andExpect(status().isNoContent());
    }
}
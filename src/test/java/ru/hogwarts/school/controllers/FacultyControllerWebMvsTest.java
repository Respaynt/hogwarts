package ru.hogwarts.school.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.service.FacultyService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FacultyController.class)
class FacultyControllerWebMvsTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper; // For JSON serialization

    @MockBean
    private FacultyService facultyService;

    @Test
    void testGetFacultyInfo_found() throws Exception {
        Faculty faculty = new Faculty();
        faculty.setId(1L);
        faculty.setName("Пуффендуй");
        faculty.setColor("Жёлтый");

        Mockito.when(facultyService.findFaculty(1L)).thenReturn(faculty);

        mockMvc.perform(get("/faculties/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Пуффендуй"))
                .andExpect(jsonPath("$.color").value("Жёлтый"));
    }

    @Test
    void testGetFacultyInfo_notFound() throws Exception {
        Mockito.when(facultyService.findFaculty(999L)).thenReturn(null);

        mockMvc.perform(get("/faculties/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateFaculty_success() throws Exception {
        Faculty faculty = new Faculty();
        faculty.setName("Слизерин");
        faculty.setColor("Зеленый");

        Faculty savedFaculty = new Faculty();
        savedFaculty.setId(2L);
        savedFaculty.setName("Слизерин");
        savedFaculty.setColor("Зеленый");

        Mockito.when(facultyService.addFaculty(any(Faculty.class))).thenReturn(savedFaculty);

        mockMvc.perform(post("/faculties")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(faculty)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.name").value("Слизерин"))
                .andExpect(jsonPath("$.color").value("Зеленый"));
    }

    @Test
    void testGetStudentsOfFaculty() throws Exception {
        Faculty faculty = new Faculty();
        faculty.setId(1L);

        Student student = new Student();
        student.setId(10L);
        student.setName("student one");

        faculty.setStudents(List.of(student));

        Mockito.when(facultyService.findFaculty(1L)).thenReturn(faculty);

        mockMvc.perform(get("/faculties/1/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("student one"));
    }

    @Test
    void testGetStudentsOfFaculty_notFound() throws Exception {
        Mockito.when(facultyService.findFaculty(999L)).thenReturn(null);

        mockMvc.perform(get("/faculties/999/students"))
                .andExpect(status().isNotFound());
    }
}

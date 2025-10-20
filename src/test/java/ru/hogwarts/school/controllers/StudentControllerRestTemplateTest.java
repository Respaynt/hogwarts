package ru.hogwarts.school.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;

import ru.hogwarts.school.model.Student;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class StudentControllerRestTemplateTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String url(String path) {
        return "http://localhost:" + port + "/students" + path;
    }

    @Test
    void testCreateStudent() {
        Student student = new Student(1, "student one", 18);

        ResponseEntity<Student> response = restTemplate.postForEntity(
                url(""), student, Student.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("student one");
    }

    @Test
    void testGetAllStudents() {
        ResponseEntity<Student[]> response =
                restTemplate.getForEntity(url(""), Student[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void testGetStudentById() {
        ResponseEntity<Student> response =
                restTemplate.getForEntity(url("/1"), Student.class);

        assertThat(response.getStatusCode()).isIn(HttpStatus.OK, HttpStatus.NOT_FOUND);
    }

    @Test
    void testDeleteStudent() {
        restTemplate.delete(url("/1"));
    }
}


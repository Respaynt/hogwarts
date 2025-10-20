package ru.hogwarts.school.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import ru.hogwarts.school.model.Faculty;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class FacultyControllerRestTemplateTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String url(String path) {
        return "http://localhost:" + port + "/faculties" + path;
    }

    @Test
    void testCreateAndGetFaculty() {
        Faculty faculty = new Faculty();
        faculty.setName("Слизерин");
        faculty.setColor("Зеленый");

        ResponseEntity<Faculty> postResponse =
                restTemplate.postForEntity(url(""), faculty, Faculty.class);

        assertThat(postResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Faculty created = postResponse.getBody();
        assertThat(created).isNotNull();
        assertThat(created.getId()).isNotNull();
        assertThat(created.getName()).isEqualTo("Слизерин");
        assertThat(created.getColor()).isEqualTo("Зеленый");

        ResponseEntity<Faculty> getResponse =
                restTemplate.getForEntity(url("/" + created.getId()), Faculty.class);

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        Faculty fetched = getResponse.getBody();
        assertThat(fetched).isNotNull();
        assertThat(fetched.getName()).isEqualTo("Слизерин");
        assertThat(fetched.getColor()).isEqualTo("Зеленый");
    }

    @Test
    void testGetNonExistingFaculty_returnsNotFound() {
        ResponseEntity<Faculty> response =
                restTemplate.getForEntity(url("/9999"), Faculty.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void testEditFaculty() {
        Faculty faculty = new Faculty();
        faculty.setName("Гриффиндор");
        faculty.setColor("Красный");

        Faculty created = restTemplate.postForObject(url(""), faculty, Faculty.class);
        assertThat(created).isNotNull();

        created.setColor("Золотой");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Faculty> request = new HttpEntity<>(created, headers);

        ResponseEntity<Faculty> response =
                restTemplate.exchange(url("/" + created.getId()), HttpMethod.PUT, request, Faculty.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Faculty updated = response.getBody();
        assertThat(updated).isNotNull();
        assertThat(updated.getColor()).isEqualTo("Золотой");
    }

    @Test
    void testDeleteFaculty() {
        Faculty faculty = new Faculty();
        faculty.setName("Пуффендуй");
        faculty.setColor("Жёлтый");

        Faculty created = restTemplate.postForObject(url(""), faculty, Faculty.class);
        assertThat(created).isNotNull();

        restTemplate.delete(url("/" + created.getId()));

        ResponseEntity<Faculty> getResponse =
                restTemplate.getForEntity(url("/" + created.getId()), Faculty.class);
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
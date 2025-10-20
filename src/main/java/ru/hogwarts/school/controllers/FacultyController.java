package ru.hogwarts.school.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.service.FacultyService;

import jakarta.validation.Valid;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@RestController
@RequestMapping("/faculties")
public class FacultyController {

    private final FacultyService facultyService;

    public FacultyController(FacultyService facultyService) {
        this.facultyService = facultyService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Faculty> getFacultyInfo(@PathVariable Long id) {
        return respondIfFacultyExists(id, Function.identity());
    }

    @PostMapping
    public ResponseEntity<Faculty> createFaculty(@Valid @RequestBody Faculty faculty) {
        try {
            Faculty createdFaculty = facultyService.addFaculty(faculty);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdFaculty);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Faculty> editFaculty(@PathVariable Long id, @Valid @RequestBody Faculty faculty) {
        faculty.setId(id); // ensure path ID is used
        return Optional.ofNullable(facultyService.editFaculty(faculty))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFaculty(@PathVariable Long id) {
        boolean deleted = facultyService.deleteFaculty(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @GetMapping
    public ResponseEntity<Collection<Faculty>> findFaculties(@RequestParam(required = false) String color) {
        Collection<Faculty> faculties = (color != null && !color.isBlank())
                ? facultyService.findByColor(color)
                : facultyService.getAllFaculties();
        return ResponseEntity.ok(faculties);
    }

    @GetMapping("/{id}/students")
    public ResponseEntity<List<Student>> getStudentsOfFaculty(@PathVariable Long id) {
        return respondIfFacultyExists(id, Faculty::getStudents);
    }

    private <T> ResponseEntity<T> respondIfFacultyExists(Long id, Function<Faculty, T> mapper) {
        return Optional.ofNullable(facultyService.findFaculty(id))
                .map(mapper)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}

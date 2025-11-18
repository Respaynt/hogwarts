package ru.hogwarts.school.controllers;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repositories.StudentRepository;
import ru.hogwarts.school.service.StudentService;
import org.springframework.data.domain.Pageable;


import java.util.Collection;
import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;
    private final StudentRepository studentRepository;

    public StudentController(StudentService studentService, StudentRepository studentRepository) {
        this.studentService = studentService;
        this.studentRepository = studentRepository;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentInfo(@PathVariable Long id) {
        Student student = studentService.findStudent(id);
        if (student == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(student);
    }

    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        Student saved = studentService.addStudent(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> editStudent(@PathVariable Long id, @RequestBody Student student) {
        student.setId(id);
        Student updatedStudent = studentService.editStudent(student);
        if (updatedStudent == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updatedStudent);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        boolean deleted = studentService.deleteStudent(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping
    public ResponseEntity<Collection<Student>> findStudents(@RequestParam(required = false) Integer age) {
        if (age != null) {
            return ResponseEntity.ok(studentService.findByAge(age));
        }
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    @GetMapping("/by-age")
    public ResponseEntity<List<Student>> getStudentsByAgeRange(
            @RequestParam int min,
            @RequestParam int max) {
        return ResponseEntity.ok(studentService.findByAgeBetween(min, max));
    }

    @GetMapping("/{id}/faculty")
    public ResponseEntity<Faculty> getFacultyOfStudent(@PathVariable Long id) {
        Student student = studentService.findStudent(id);
        if (student == null || student.getFaculty() == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(student.getFaculty());
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok(studentRepository.count());
    }

    @GetMapping("/average-age")
    public ResponseEntity<Double> getAverageAge() {
        Double avgAge = studentRepository.getAverageAge();
        if (avgAge == null) {
            avgAge = 0.0;
        }
        return ResponseEntity.ok(avgAge);
    }

    @GetMapping("/latest")
    public ResponseEntity<List<Student>> getLastFiveStudents() {
        Pageable pageable = PageRequest.of(0, 5);
        List<Student> students = studentRepository.findTop5LatestStudents(pageable);
        return ResponseEntity.ok(students);
    }

    @GetMapping("/names-starting-with-a")
    public ResponseEntity<List<String>> getNamesStartingWithA() {
        return ResponseEntity.ok(studentService.getNamesStartingWithA());
    }

    @GetMapping("/longest-faculty-name")
    public ResponseEntity<String> getLongestFacultyName() {
        return ResponseEntity.ok(studentService.getLongestFacultyName());
    }

    @GetMapping("/sum")
    public ResponseEntity<Long> getSum() {
        long n = 1_000_000L;
        long sum = n * (n + 1) / 2;
        return ResponseEntity.ok(sum);
    }

    @GetMapping("/print-parallel")
    public ResponseEntity<String> printParallel() {
        List<Student> students = studentService.getAllStudents();
        if (students.size() < 6) {
            return ResponseEntity.badRequest().body("Недостаточно студентов");
        }
        studentService.printStudentsParallel(students);
        return ResponseEntity.ok("Параллельный вывод запущен");
    }

    @GetMapping("/print-synchronized")
    public ResponseEntity<String> printSynchronized() {
        List<Student> students = studentService.getAllStudents();
        if (students.size() < 6) {
            return ResponseEntity.badRequest().body("Недостаточно студентов");
        }
        studentService.printStudentsSynchronized(students);
        return ResponseEntity.ok("Синхронный вывод завершен");
    }
}
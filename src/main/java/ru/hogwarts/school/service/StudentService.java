package ru.hogwarts.school.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repositories.StudentRepository;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


@Service
public class StudentService {
    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student addStudent(Student student) {
        logger.info("Вызван метод addStudent");
        return studentRepository.save(student);
    }

    public Student findStudent(long id) {
        logger.info("Вызван метод findStudent");
        Student student = studentRepository.findById(id).orElse(null);
        if (student == null) {
            logger.warn("Студент {} не найден", id);
        }
        return student;
    }

    public Student editStudent(Student student) {
        logger.info("Вызван метод editStudent");
        if (studentRepository.existsById(student.getId())) {
            return studentRepository.save(student);
        } else {
            logger.warn("Попытка редактировать несуществующего студента id = {}", student.getId());
            return null;
        }
    }

    public boolean deleteStudent(long id) {
        logger.info("Вызван метод deleteStudent");
        if (studentRepository.existsById(id)) {
            studentRepository.deleteById(id);
            logger.debug("Студент с id = {}, удален", id);
            return true;
        } else {
            logger.warn("Попытка удалить несуществующего студента с id = {}", id);
            return false;
        }
    }

    public List<Student> findByAge(int age) {
        logger.info("Вызван метод findByAge");
        return studentRepository.findByAge(age);
    }

    public List<Student> getAllStudents() {
        logger.info("Вызван метод getAllStudents");
        return studentRepository.findAll();
    }

    public List<Student> findByAgeBetween(int min, int max) {
        logger.info("Вызван метод findByAgeBetween");
        return studentRepository.findByAgeBetween(min, max);
    }

    public List<String> getNamesStartingWithA() {
        List<Student> students = studentRepository.findAll();
        return students.stream()
                .map(Student::getName)
                .filter(name -> name != null && name.trim().toUpperCase().startsWith("А"))
                .map(String::toUpperCase)
                .sorted()
                .collect(Collectors.toList());
    }

    public String getLongestFacultyName() {
        List<Student> students = studentRepository.findAll();
        return students.stream()
                .map(Student::getFaculty)
                .filter(faculty -> faculty != null && faculty.getName() != null)
                .max(Comparator.comparingInt(f -> f.getName().length()))
                .map(Faculty::getName)
                .orElse("Нет факультетов");
    }

    public void printStudentsParallel(List<Student> students) {
        if (students == null || students.size() < 6) {
            logger.warn("Недостаточно студентов для параллельной печати");
            return;
        }

        ExecutorService executor = Executors.newFixedThreadPool(3);

        executor.submit(() -> {
            System.out.println("Thread 1:");
            printNameSafe(students.get(0).getName());
            printNameSafe(students.get(1).getName());
        });

        executor.submit(() -> {
            System.out.println("Thread 2:");
            printNameSafe(students.get(2).getName());
            printNameSafe(students.get(3).getName());
        });

        executor.submit(() -> {
            System.out.println("Thread 3:");
            printNameSafe(students.get(4).getName());
            printNameSafe(students.get(5).getName());
        });

        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
            logger.error("Потоки прерваны", e);
        }
    }

    public void printStudentsSynchronized(List<Student> students) {
        if (students == null || students.size() < 6) {
            logger.warn("Недостаточно студентов для синхронной печати");
            return;
        }
        synchronized (this) {
            for (int i = 0; i < 6; i++) {
                System.out.println(students.get(i).getName());
            }
        }
    }

    private void printNameSafe(String name) {
        if (name != null) {
            System.out.println(name);
        } else {
            System.out.println("Имя отсутствует");
        }
    }

}
package ru.hogwarts.school.service;

import org.springframework.stereotype.Service;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.repositories.FacultyRepository;

import java.util.List;

@Service
public class FacultyService {

    private final FacultyRepository facultyRepository;

    public FacultyService(FacultyRepository facultyRepository) {
        this.facultyRepository = facultyRepository;
    }

    public Faculty addFaculty(Faculty faculty) {
        return facultyRepository.save(faculty);
    }

    public Faculty findFaculty(long id) {
        return facultyRepository.findById(id).orElse(null);
    }

    public Faculty editFaculty(Faculty faculty) {
        if (faculty.getId() == null) {
            return null;
        }

        return facultyRepository.findById(faculty.getId())
                .map(existingFaculty -> {
                    existingFaculty.setName(faculty.getName());
                    existingFaculty.setColor(faculty.getColor());
                    return facultyRepository.save(existingFaculty);
                })
                .orElse(null);
    }

    public boolean deleteFaculty(Long id) {
        if (facultyRepository.existsById(id)) {
            facultyRepository.deleteById(id);
            return true;
        } else {
            return false;
        }
    }

    public List<Faculty> findByColor(String color) {
        return facultyRepository.findByColorIgnoreCase(color);
    }


    public List<Faculty> getAllFaculties() {
        return facultyRepository.findAll();
    }
}
package ru.hogwarts.school.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.repositories.FacultyRepository;

import java.util.List;

@Service
public class FacultyService {
    private static final Logger logger = LoggerFactory.getLogger(FacultyService.class);

    private final FacultyRepository facultyRepository;

    public FacultyService(FacultyRepository facultyRepository) {
        this.facultyRepository = facultyRepository;
    }

    public Faculty addFaculty(Faculty faculty) {
        logger.info("Добавление нового факультета");
        return facultyRepository.save(faculty);
    }

    public Faculty findFaculty(long id) {
        logger.info("Поиск факультета с id = {}", id);
        Faculty faculty = facultyRepository.findById(id).orElse(null);
        if (faculty == null) {
            logger.warn("Факультет с id = {} не найден", id);
        }
        return faculty;
    }

    public Faculty editFaculty(Faculty faculty) {
        logger.info("Редактироварие факультета с id = {}", faculty.getId());
        if (faculty.getId() == null) {
            logger.warn("Попытка редактировать факультет с нулевым id");
            return null;
        }

        return facultyRepository.findById(faculty.getId())
                .map(existingFaculty -> {
                    existingFaculty.setName(faculty.getName());
                    existingFaculty.setColor(faculty.getColor());
                    logger.debug("Факультет с id = {} был обновлен", faculty.getId());
                    return facultyRepository.save(existingFaculty);
                })
                .orElse(null);
    }

    public boolean deleteFaculty(Long id) {
        logger.info("Удаление факультета с id = {}", id);
        if (facultyRepository.existsById(id)) {
            facultyRepository.deleteById(id);
            logger.debug("Факультет с id = {} был удален", id);
            return true;
        } else {
            logger.warn("Попытка удалить несуществующий факультет id = {}", id);
            return false;
        }
    }

    public List<Faculty> findByColor(String color) {
        logger.info("Поиск по цвету");
        return facultyRepository.findByColorIgnoreCase(color);
    }


    public List<Faculty> getAllFaculties() {
        logger.info("Всего факультетов");
        return facultyRepository.findAll();
    }
}
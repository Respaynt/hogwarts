package ru.hogwarts.school.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.hogwarts.school.model.Avatar;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repositories.AvatarRepository;
import ru.hogwarts.school.repositories.StudentRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class AvatarService {
    private static final Logger logger = LoggerFactory.getLogger(AvatarService.class);

    private final AvatarRepository avatarRepository;
    private final StudentRepository studentRepository;

    private final Path avatarsDir = Path.of("avatars");

    public AvatarService(AvatarRepository avatarRepository, StudentRepository studentRepository) throws IOException {
        this.avatarRepository = avatarRepository;
        this.studentRepository = studentRepository;
        Files.createDirectories(avatarsDir);
        logger.debug("Каталог аватаров создан {}", avatarsDir);
    }

    public void uploadAvatar(Long studentId, MultipartFile file) throws IOException {
        logger.info("Вызван метод uploadAvatar studentId={}", studentId);

        Student student;
        try {
            student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new IllegalArgumentException("Студент не найден"));
        } catch (Exception e) {
            logger.error("Ошибка поиска студента с id={}", studentId, e);
            throw e;
        }
        String extension = getExtension(file.getOriginalFilename());
        Path filePath = avatarsDir.resolve(studentId + "." + extension);
        try {
            Files.write(filePath, file.getBytes());
            logger.debug("Аватар сохран на диске {}", filePath);
        } catch (IOException e) {
            logger.error("Не удалось записать файл аватара studentId={}", studentId, e);
            throw e;
        }

        Avatar avatar = avatarRepository.findByStudentId(studentId);
        if (avatar == null) {
            avatar = new Avatar();
            logger.info("Создание новой записи аватара для studentId={}", studentId);
        } else {
            logger.info("Обновление существующей записи для studentId={}", studentId);
        }

        avatar.setStudent(student);
        avatar.setFilePath(filePath.toString());
        avatar.setFileSize(file.getSize());
        avatar.setMediaType(file.getContentType());
        avatar.setData(file.getBytes());

        avatarRepository.save(avatar);
        logger.info("Аватар сохранен в БД для studentId={}", studentId);
    }

    public Avatar getAvatarFromDb(Long studentId) {
        logger.info("Вызван метод getAvatarFromDb с studentId={}", studentId);
        Avatar avatar = avatarRepository.findByStudentId(studentId);
        if (avatar == null) {
            logger.warn("В БД аватар не найден studentId={}", studentId);
        }
        return avatar;
    }

    public byte[] getAvatarFromDisk(Long studentId) throws IOException {
        logger.info("Вызван метод getAvatarFromDisk для studentId={}", studentId);
        Avatar avatar = avatarRepository.findByStudentId(studentId);
        if (avatar == null || avatar.getFilePath() == null) {
            logger.error("Аватар в БД не найден для studentId={}", studentId);
            throw new IllegalArgumentException("Аватар не найден");
        }
        try {
            byte[] data = Files.readAllBytes(Path.of(avatar.getFilePath()));
            logger.debug("Прочитать байты аватара с диска по адресу {}", avatar.getFilePath());
            return data;
        } catch (IOException e) {
            logger.error("Не удалось прочитать файл аватара с диска {}", avatar.getFilePath(), e);
            throw e;
        }
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            logger.warn("Имя файла {} по умолчанию пустая строка", filename);
            return "";
        }
        String extension = filename.substring(filename.lastIndexOf('.') + 1);
        logger.debug("Извлеченное расширение: {}", extension);
        return extension;
    }
}
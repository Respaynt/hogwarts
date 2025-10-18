package ru.hogwarts.school.service;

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
    private final AvatarRepository avatarRepository;
    private final StudentRepository studentRepository;

    private final Path avatarsDir = Path.of("avatars");

    public AvatarService(AvatarRepository avatarRepository,StudentRepository studentRepository)throws IOException{
        this.avatarRepository = avatarRepository;
        this.studentRepository =studentRepository;
        Files.createDirectories(avatarsDir);
    }
    public void uploadAvatar(Long studentId, MultipartFile file)throws IOException{
        Student student= studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Студент не найден"));

        Path filePath = avatarsDir.resolve(studentId + "." + getExtension(file.getOriginalFilename()));

        Files.write(filePath, file.getBytes());

        Avatar avatar = avatarRepository.findByStudentId(studentId);
        if (avatar == null) avatar = new Avatar();

        avatar.setStudent(student);
        avatar.setFilePath(filePath.toString());
        avatar.setFileSize(file.getSize());
        avatar.setMediaType(file.getContentType());
        avatar.setData(file.getBytes());

        avatarRepository.save(avatar);
    }
    public Avatar getAvatarFromDb(Long studentId) {
        return avatarRepository.findByStudentId(studentId);
    }

    public byte[] getAvatarFromDisk(Long studentId) throws IOException {
        Avatar avatar = avatarRepository.findByStudentId(studentId);
        return Files.readAllBytes(Path.of(avatar.getFilePath()));
    }

    private String getExtension(String filename) {
        return filename.substring(filename.lastIndexOf('.') + 1);
    }

}

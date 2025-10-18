package ru.hogwarts.school.controllers;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.hogwarts.school.model.Avatar;
import ru.hogwarts.school.service.AvatarService;

@RestController
@RequestMapping("/avatars")
public class AvatarController {

    private final AvatarService avatarService;

    public AvatarController(AvatarService avatarService) {
        this.avatarService = avatarService;
    }

    @PostMapping("/{studentId}")
    public ResponseEntity<String> uploadAvatar(@PathVariable Long studentId,
                                               @RequestParam("file") MultipartFile file) throws Exception {
        avatarService.uploadAvatar(studentId, file);
        return ResponseEntity.ok("Аватар успешно загружен!");
    }

    @GetMapping("/db/{studentId}")
    public ResponseEntity<byte[]> getFromDb(@PathVariable Long studentId) {
        Avatar avatar = avatarService.getAvatarFromDb(studentId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, avatar.getMediaType())
                .body(avatar.getData());
    }

    @GetMapping("/file/{studentId}")
    public ResponseEntity<byte[]> getFromFile(@PathVariable Long studentId) throws Exception {
        Avatar avatar = avatarService.getAvatarFromDb(studentId);
        byte[] data = avatarService.getAvatarFromDisk(studentId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, avatar.getMediaType())
                .body(data);
    }
}
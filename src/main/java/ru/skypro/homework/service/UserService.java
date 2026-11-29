package ru.skypro.homework.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.exception.ResourceNotFoundException;
import ru.skypro.homework.mapper.UserMapper;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.security.CustomUserDetailsManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final CustomUserDetailsManager userDetailsManager;
    @Value("${path.to.images.folder}")
    private String imagesDir;

    @Transactional
    public void setPassword(NewPassword newPassword) {
        userDetailsManager.changePassword(newPassword.getCurrentPassword(), newPassword.getNewPassword());
    }

    @Transactional(readOnly = true)
    public User getCurrentUser(Authentication authentication) {
        UserEntity user = getUserEntityByEmail(authentication.getName());
        return userMapper.toDto(user);
    }

    @Transactional
    public UpdateUser updateUser(UpdateUser updateUser, Authentication authentication) {
        UserEntity user = getUserEntityByEmail(authentication.getName());
        userMapper.updateEntityFromDto(updateUser, user);
        userRepository.save(user);
        return updateUser;
    }

    @Transactional
    public void updateUserImage(MultipartFile image, Authentication authentication) {
        UserEntity user = getUserEntityByEmail(authentication.getName());
        String fileName = saveImageToDisk(image, "user_" + user.getId());
        user.setImage("/users/me/image/" + fileName);
        userRepository.save(user);
    }

    public UserEntity getUserEntityByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден: " + email));
    }

    private String saveImageToDisk(MultipartFile file, String prefix) {
        try {
            Path uploadPath = Paths.get(imagesDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            String originalName = file.getOriginalFilename();
            String extension = (originalName != null && originalName.contains("."))
                    ? originalName.substring(originalName.lastIndexOf("."))
                    : ".jpg";
            String fileName = prefix + "_" + UUID.randomUUID() + extension;
            Files.write(uploadPath.resolve(fileName), file.getBytes());
            return fileName;
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при сохранении изображения", e);
        }
    }
}

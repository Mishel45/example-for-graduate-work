package ru.skypro.homework.service;

import lombok.RequiredArgsConstructor;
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

/**
 * Сервис для управления профилем пользователя, смены пароля и обновления аватара.
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final CustomUserDetailsManager userDetailsManager;
    private final ImageService imageService;

    /**
     * Изменяет пароль текущего авторизованного пользователя.
     *
     * @param newPassword DTO со старым и новым паролем
     */

    @Transactional
    public void setPassword(NewPassword newPassword) {
        userDetailsManager.changePassword(newPassword.getCurrentPassword(), newPassword.getNewPassword());
    }

    /**
     * Возвращает информацию о текущем авторизованном пользователе.
     *
     * @param authentication данные аутентификации текущего пользователя
     * @return DTO {@link User} с данными профиля
     */

    @Transactional(readOnly = true)
    public User getCurrentUser(Authentication authentication) {
        UserEntity user = getUserEntityByEmail(authentication.getName());
        return userMapper.toDto(user);
    }

    /**
     * Обновляет имя, фамилию и телефон текущего авторизованного пользователя.
     *
     * @param updateUser     DTO с обновлёнными данными профиля
     * @param authentication данные аутентификации текущего пользователя
     * @return обновлённый объект {@link UpdateUser}
     */

    @Transactional
    public UpdateUser updateUser(UpdateUser updateUser, Authentication authentication) {
        UserEntity user = getUserEntityByEmail(authentication.getName());
        userMapper.updateEntityFromDto(updateUser, user);
        userRepository.save(user);
        return updateUser;
    }

    /**
     * Обновляет изображение аватара текущего авторизованного пользователя.
     *
     * @param image          файл нового изображения
     * @param authentication данные аутентификации текущего пользователя
     */

    @Transactional
    public void updateUserImage(MultipartFile image, Authentication authentication) {
        UserEntity user = getUserEntityByEmail(authentication.getName());
        imageService.deleteImageIfExists(user.getImage());
        String fileName = imageService.saveImage(image, "user_" + user.getId());
        user.setImage("/users/image/" + fileName);
        userRepository.save(user);
    }

    /**
     * Находит сущность пользователя по его email (логину).
     *
     * @param email логин пользователя
     * @return найденная сущность {@link UserEntity}
     */

    public UserEntity getUserEntityByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден: " + email));
    }
}

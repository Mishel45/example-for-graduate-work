package ru.skypro.homework.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.constant.AppConstants;
import ru.skypro.homework.dto.*;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.exception.ResourceNotFoundException;
import ru.skypro.homework.mapper.AdMapper;
import ru.skypro.homework.repository.AdRepository;

import java.io.IOException;
import java.util.List;

/**
 * Сервис для управления объявлениями: создание, получение, обновление, удаление и работа с изображениями.
 */
@Service
@RequiredArgsConstructor
public class AdService {

    private final AdRepository adRepository;
    private final AdMapper adMapper;
    private final UserService userService;
    private final ImageService imageService;

    /**
     * Возвращает список всех объявлений в системе.
     *
     * @return объект {@link Ads} с общим количеством и списком объявлений
     */
    @Transactional(readOnly = true)
    public Ads getAllAds() {
        List<Ad> adsList = adMapper.toDtoList(adRepository.findAll());
        Ads ads = new Ads();
        ads.setCount(adsList.size());
        ads.setResults(adsList);
        return ads;
    }

    /**
     * Создаёт новое объявление и сохраняет его изображение на диск.
     *
     * @param properties     данные нового объявления
     * @param image          файл изображения объявления
     * @param authentication данные текущего авторизованного пользователя
     * @return созданное объявление в формате {@link Ad}
     */
    @Transactional
    public Ad addAd(CreateOrUpdateAd properties, MultipartFile image, Authentication authentication) {
        UserEntity author = userService.getUserEntityByEmail(authentication.getName());
        AdEntity ad = adMapper.toEntity(properties);
        ad.setAuthor(author);
        AdEntity savedAd = adRepository.save(ad);
        if (image != null && !image.isEmpty()) {
            String fileName = imageService.saveImage(image, "ad_" + savedAd.getId());
            savedAd.setImage("/ads/image/" + fileName);
            savedAd = adRepository.save(savedAd);
        }
        return adMapper.toDto(savedAd);
    }

    /**
     * Возвращает подробную информацию об объявлении по его идентификатору.
     *
     * @param id идентификатор объявления
     * @return расширенное DTO {@link ExtendedAd}
     */

    @Transactional(readOnly = true)
    public ExtendedAd getAdById(Integer id) {
        AdEntity ad = getAdEntityById(id);
        return adMapper.toExtendedDto(ad);
    }

    /**
     * Удаляет объявление и связанное с ним изображение при наличии прав автора или администратора.
     *
     * @param id             идентификатор объявления
     * @param authentication данные аутентификации текущего пользователя
     */

    @Transactional
    public void removeAd(Integer id, Authentication authentication) {
        AdEntity ad = getAdEntityById(id);
        checkAccess(ad, authentication);
        imageService.deleteImageIfExists(ad.getImage());
        adRepository.delete(ad);
    }

    /**
     * Обновляет текстовые данные объявления при наличии прав автора или администратора.
     *
     * @param id             идентификатор объявления
     * @param dto            DTO с новыми данными объявления
     * @param authentication данные аутентификации текущего пользователя
     * @return обновлённое объявление в формате {@link Ad}
     */

    @Transactional
    public Ad updateAd(Integer id, CreateOrUpdateAd dto, Authentication authentication) {
        AdEntity ad = getAdEntityById(id);
        checkAccess(ad, authentication);
        adMapper.updateEntityFromDto(dto, ad);
        return adMapper.toDto(adRepository.save(ad));
    }

    /**
     * Возвращает список объявлений, созданных текущим авторизованным пользователем.
     *
     * @param authentication данные аутентификации текущего пользователя
     * @return обёртка {@link Ads} со списком объявлений пользователя
     */

    @Transactional(readOnly = true)
    public Ads getMyAds(Authentication authentication) {
        UserEntity user = userService.getUserEntityByEmail(authentication.getName());
        List<Ad> adsList = adMapper.toDtoList(adRepository.findAllByAuthorId(user.getId()));
        Ads ads = new Ads();
        ads.setCount(adsList.size());
        ads.setResults(adsList);
        return ads;
    }

    /**
     * Обновляет фотографию объявления при наличии прав автора или администратора.
     *
     * @param id             идентификатор объявления
     * @param image          новый файл изображения
     * @param authentication данные аутентификации текущего пользователя
     * @return массив байтов сохранённого изображения
     */

    @Transactional
    public byte[] updateImage(Integer id, MultipartFile image, Authentication authentication) {
        AdEntity ad = getAdEntityById(id);
        checkAccess(ad, authentication);
        try {
            byte[] bytes = image.getBytes();
            imageService.deleteImageIfExists(ad.getImage());
            String fileName = imageService.saveImage(image, "ad_" + ad.getId());
            ad.setImage("/ads/image/" + fileName);
            adRepository.save(ad);
            return bytes;
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при обновлении изображения объявления", e);
        }
    }

    /**
     * Находит сущность объявления по идентификатору или выбрасывает исключение, если оно не найдено.
     *
     * @param id идентификатор объявления
     * @return сущность {@link AdEntity}
     */

    public AdEntity getAdEntityById(Integer id) {
        return adRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Объявление не найдено: " + id));
    }

    private void checkAccess(AdEntity ad, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals(AppConstants.ROLE_PREFIX + Role.ADMIN.name()));
        UserEntity currentUser = userService.getUserEntityByEmail(authentication.getName());
        boolean isAuthor = ad.getAuthor().getId().equals(currentUser.getId());
        if (!isAdmin && !isAuthor) {
            throw new AccessDeniedException("Недостаточно прав для изменения или удаления объявления");
        }
    }
}

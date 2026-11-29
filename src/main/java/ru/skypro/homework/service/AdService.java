package ru.skypro.homework.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdService {

    private final AdRepository adRepository;
    private final AdMapper adMapper;
    private final UserService userService;
    @Value("${path.to.images.folder}")
    private String imagesDir;

    @Transactional(readOnly = true)
    public Ads getAllAds() {
        List<Ad> adsList = adMapper.toDtoList(adRepository.findAll());
        Ads ads = new Ads();
        ads.setCount(adsList.size());
        ads.setResults(adsList);
        return ads;
    }

    @Transactional
    public Ad addAd(CreateOrUpdateAd properties, MultipartFile image, Authentication authentication) {
        UserEntity author = userService.getUserEntityByEmail(authentication.getName());
        AdEntity ad = adMapper.toEntity(properties);
        ad.setAuthor(author);
        AdEntity savedAd = adRepository.save(ad);
        if (image != null && !image.isEmpty()) {
            String fileName = saveImageToDisk(image, "ad_" + savedAd.getId());
            savedAd.setImage("/ads/" + savedAd.getId() + "/image/" + fileName);
            savedAd = adRepository.save(savedAd);
        }
        return adMapper.toDto(savedAd);
    }

    @Transactional(readOnly = true)
    public ExtendedAd getAdById(Integer id) {
        AdEntity ad = getAdEntityById(id);
        return adMapper.toExtendedDto(ad);
    }

    @Transactional
    public void removeAd(Integer id, Authentication authentication) {
        AdEntity ad = getAdEntityById(id);
        checkAccess(ad, authentication);
        adRepository.delete(ad);
    }

    @Transactional
    public Ad updateAd(Integer id, CreateOrUpdateAd dto, Authentication authentication) {
        AdEntity ad = getAdEntityById(id);
        checkAccess(ad, authentication);
        adMapper.updateEntityFromDto(dto, ad);
        return adMapper.toDto(adRepository.save(ad));
    }

    @Transactional(readOnly = true)
    public Ads getMyAds(Authentication authentication) {
        UserEntity user = userService.getUserEntityByEmail(authentication.getName());
        List<Ad> adsList = adMapper.toDtoList(adRepository.findAllByAuthorId(user.getId()));
        Ads ads = new Ads();
        ads.setCount(adsList.size());
        ads.setResults(adsList);
        return ads;
    }

    @Transactional
    public byte[] updateImage(Integer id, MultipartFile image, Authentication authentication) {
        AdEntity ad = getAdEntityById(id);
        checkAccess(ad, authentication);
        try {
            byte[] bytes = image.getBytes();
            String fileName = saveImageToDisk(image, "ad_" + ad.getId());
            ad.setImage("/ads/" + ad.getId() + "/image/" + fileName);
            adRepository.save(ad);
            return bytes;
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при обновлении изображения объявления", e);
        }
    }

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

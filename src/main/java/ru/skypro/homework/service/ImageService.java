package ru.skypro.homework.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.exception.ResourceNotFoundException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Сервис для сохранения, чтения и удаления файлов изображений в файловой системе.
 */
@Service
public class ImageService {
    @Value("${path.to.images.folder}")
    private String imagesDir;

    /**
     * Сохраняет загруженный файл изображения на диск с уникальным именем.
     *
     * @param file   файл изображения из HTTP-запроса
     * @param prefix префикс имени файла (например, идентификатор пользователя или объявления)
     * @return имя сохранённого файла на диске
     */

    public String saveImage(MultipartFile file, String prefix) {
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

    /**
     * Загружает байты изображения с диска по имени файла.
     *
     * @param fileName имя файла изображения
     * @return массив байтов изображения
     */

    public byte[] loadImage(String fileName) {
        try {
            Path filePath = Paths.get(imagesDir).resolve(fileName);
            if (!Files.exists(filePath)) {
                throw new ResourceNotFoundException("Изображение не найдено: " + fileName);
            }
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при чтении изображения", e);
        }
    }

    /**
     * Удаляет файл изображения с диска по его относительной URL-ссылке, если файл существует.
     *
     * @param imageUrl относительный URL изображения (например, {@code /ads/image/file.jpg})
     */

    public void deleteImageIfExists(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            return;
        }
        try {
            String fileName = imageUrl.substring(imageUrl.lastIndexOf("/") + 1);
            Files.deleteIfExists(Paths.get(imagesDir).resolve(fileName));
        } catch (IOException ignored) {
        }
    }
}

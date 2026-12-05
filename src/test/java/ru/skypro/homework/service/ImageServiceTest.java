package ru.skypro.homework.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import ru.skypro.homework.exception.ResourceNotFoundException;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ImageServiceTest {

    private ImageService imageService;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        imageService = new ImageService();
        ReflectionTestUtils.setField(imageService, "imagesDir", tempDir.toString());
    }

    @Test
    void saveAndLoadImage_success() {
        byte[] content = "test-image-bytes".getBytes();
        MockMultipartFile file = new MockMultipartFile("image", "photo.png", "image/png", content);

        String savedFileName = imageService.saveImage(file, "ad_1");
        byte[] loadedBytes = imageService.loadImage(savedFileName);

        assertTrue(savedFileName.startsWith("ad_1_"));
        assertTrue(savedFileName.endsWith(".png"));
        assertArrayEquals(content, loadedBytes);
    }

    @Test
    void loadImage_whenFileDoesNotExist_throwsNotFound() {
        assertThrows(ResourceNotFoundException.class,
                () -> imageService.loadImage("non_existent_file.jpg"));
    }

    @Test
    void deleteImageIfExists_removesFile() {
        MockMultipartFile file = new MockMultipartFile("image", "avatar.jpg", "image/jpeg", new byte[]{1, 2, 3});
        String savedFileName = imageService.saveImage(file, "user_1");

        imageService.deleteImageIfExists("/users/image/" + savedFileName);

        assertThrows(ResourceNotFoundException.class,
                () -> imageService.loadImage(savedFileName));
    }
}

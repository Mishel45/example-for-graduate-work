package ru.skypro.homework.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.dto.Role;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.CommentEntity;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.CommentRepository;
import ru.skypro.homework.repository.UserRepository;

import java.time.Instant;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdsPlatformIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private AdRepository adRepository;
    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private UserEntity owner;
    private UserEntity otherUser;
    private UserEntity adminUser;

    @BeforeEach
    void setUp() {
        commentRepository.deleteAll();
        adRepository.deleteAll();
        userRepository.deleteAll();

        owner = createUser("owner@mail.ru", "password123", Role.USER);
        otherUser = createUser("other@mail.ru", "password123", Role.USER);
        adminUser = createUser("admin@mail.ru", "password123", Role.ADMIN);
    }

    private UserEntity createUser(String email, String rawPassword, Role role) {
        UserEntity user = new UserEntity();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setFirstName("Иван");
        user.setLastName("Иванов");
        user.setPhone("+7 (999) 123-45-67");
        user.setRole(role);
        return userRepository.save(user);
    }

    @Test
    void getAllAds_withoutAuth_returns200() throws Exception {
        mockMvc.perform(get("/ads"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(0));
    }

    @Test
    void getCurrentUser_withoutAuth_returns401() throws Exception {
        mockMvc.perform(get("/users/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getCurrentUser_withWrongPassword_returns401() throws Exception {
        mockMvc.perform(get("/users/me")
                        .with(httpBasic("owner@mail.ru", "wrongpass")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getAdById_whenNotFound_returns404() throws Exception {
        mockMvc.perform(get("/ads/99999")
                        .with(httpBasic("owner@mail.ru", "password123")))
                .andExpect(status().isNotFound());
    }

    @Test
    void addAdWithImage_andGetImage_returns201And200() throws Exception {
        CreateOrUpdateAd dto = new CreateOrUpdateAd();
        dto.setTitle("Горный велосипед");
        dto.setPrice(15000);
        dto.setDescription("Отличное состояние, почти новый");

        MockMultipartFile propertiesPart = new MockMultipartFile(
                "properties", "", MediaType.APPLICATION_JSON_VALUE, objectMapper.writeValueAsBytes(dto));
        byte[] imageBytes = "fake-jpeg-content".getBytes();
        MockMultipartFile imagePart = new MockMultipartFile(
                "image", "bike.jpg", MediaType.IMAGE_JPEG_VALUE, imageBytes);

        String responseJson = mockMvc.perform(multipart("/ads")
                        .file(propertiesPart)
                        .file(imagePart)
                        .with(httpBasic("owner@mail.ru", "password123")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Горный велосипед"))
                .andExpect(jsonPath("$.image").isNotEmpty())
                .andReturn().getResponse().getContentAsString();

        String imageUrl = objectMapper.readTree(responseJson).get("image").asText();

        mockMvc.perform(get(imageUrl))
                .andExpect(status().isOk())
                .andExpect(content().bytes(imageBytes));
    }

    @Test
    void deleteAndUpdateForeignAd_asUserReturns403_asAdminReturns204() throws Exception {
        AdEntity ad = new AdEntity();
        ad.setTitle("Ноутбук");
        ad.setPrice(45000);
        ad.setDescription("Рабочий ноутбук для учебы");
        ad.setAuthor(owner);
        ad = adRepository.save(ad);

        CreateOrUpdateAd updateDto = new CreateOrUpdateAd();
        updateDto.setTitle("Взломанный заголовок");
        updateDto.setPrice(100);
        updateDto.setDescription("Попытка изменить чужое объявление");

        // Чужой пользователь (USER) пытается обновить объявление -> 403
        mockMvc.perform(patch("/ads/" + ad.getId())
                        .with(httpBasic("other@mail.ru", "password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isForbidden());

        // Чужой пользователь (USER) пытается удалить объявление -> 403
        mockMvc.perform(delete("/ads/" + ad.getId())
                        .with(httpBasic("other@mail.ru", "password123")))
                .andExpect(status().isForbidden());

        // Администратор (ADMIN) удаляет объявление -> 204
        mockMvc.perform(delete("/ads/" + ad.getId())
                        .with(httpBasic("admin@mail.ru", "password123")))
                .andExpect(status().isNoContent());
    }

    @Test
    void updateAndDeleteForeignComment_asUserReturns403_asAdminReturns200() throws Exception {
        AdEntity ad = new AdEntity();
        ad.setTitle("Смартфон");
        ad.setPrice(20000);
        ad.setDescription("Хороший телефон в чехле");
        ad.setAuthor(owner);
        ad = adRepository.save(ad);

        CommentEntity comment = new CommentEntity();
        comment.setText("Отличный товар, рекомендую!");
        comment.setCreatedAt(Instant.now().toEpochMilli());
        comment.setAuthor(owner);
        comment.setAd(ad);
        comment = commentRepository.save(comment);

        CreateOrUpdateComment updateComment = new CreateOrUpdateComment();
        updateComment.setText("Чужой измененный текст комментария");

        // Чужой пользователь (USER) -> 403
        mockMvc.perform(patch("/ads/" + ad.getId() + "/comments/" + comment.getId())
                        .with(httpBasic("other@mail.ru", "password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateComment)))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/ads/" + ad.getId() + "/comments/" + comment.getId())
                        .with(httpBasic("other@mail.ru", "password123")))
                .andExpect(status().isForbidden());

        // Администратор (ADMIN) -> 200
        mockMvc.perform(delete("/ads/" + ad.getId() + "/comments/" + comment.getId())
                        .with(httpBasic("admin@mail.ru", "password123")))
                .andExpect(status().isOk());
    }
}

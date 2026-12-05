package ru.skypro.homework.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.Role;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.exception.ResourceNotFoundException;
import ru.skypro.homework.mapper.AdMapper;
import ru.skypro.homework.repository.AdRepository;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdServiceTest {

    @Mock
    private AdRepository adRepository;
    @Mock
    private AdMapper adMapper;
    @Mock
    private UserService userService;
    @Mock
    private ImageService imageService;
    @Mock
    private Authentication authentication;

    @InjectMocks
    private AdService adService;

    @Test
    void removeAd_whenNotAuthorAndRoleUser_throwsAccessDenied() {
        UserEntity author = new UserEntity();
        author.setId(1);

        UserEntity stranger = new UserEntity();
        stranger.setId(2);
        stranger.setRole(Role.USER);

        AdEntity ad = new AdEntity();
        ad.setId(10);
        ad.setAuthor(author);

        when(adRepository.findById(10)).thenReturn(Optional.of(ad));
        when(authentication.getName()).thenReturn("stranger@mail.ru");
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")))
                .when(authentication).getAuthorities();
        when(userService.getUserEntityByEmail("stranger@mail.ru")).thenReturn(stranger);

        assertThrows(AccessDeniedException.class, () -> adService.removeAd(10, authentication));
        verify(adRepository, never()).delete(any());
    }

    @Test
    void removeAd_whenRoleAdmin_deletesSuccessfully() {
        UserEntity author = new UserEntity();
        author.setId(1);

        UserEntity admin = new UserEntity();
        admin.setId(99);
        admin.setRole(Role.ADMIN);

        AdEntity ad = new AdEntity();
        ad.setId(10);
        ad.setAuthor(author);
        ad.setImage("/ads/image/test.jpg");

        when(adRepository.findById(10)).thenReturn(Optional.of(ad));
        when(authentication.getName()).thenReturn("admin@mail.ru");
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .when(authentication).getAuthorities();
        when(userService.getUserEntityByEmail("admin@mail.ru")).thenReturn(admin);

        adService.removeAd(10, authentication);

        verify(imageService).deleteImageIfExists("/ads/image/test.jpg");
        verify(adRepository).delete(ad);
    }

    @Test
    void getAdById_whenNotFound_throwsResourceNotFoundException() {
        when(adRepository.findById(404)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> adService.getAdById(404));
    }

    @Test
    void updateAd_whenNotAuthor_throwsAccessDenied() {
        UserEntity author = new UserEntity();
        author.setId(1);

        UserEntity stranger = new UserEntity();
        stranger.setId(2);

        AdEntity ad = new AdEntity();
        ad.setId(10);
        ad.setAuthor(author);

        when(adRepository.findById(10)).thenReturn(Optional.of(ad));
        when(authentication.getName()).thenReturn("stranger@mail.ru");
        when(authentication.getAuthorities()).thenReturn(Collections.emptyList());
        when(userService.getUserEntityByEmail("stranger@mail.ru")).thenReturn(stranger);

        assertThrows(AccessDeniedException.class,
                () -> adService.updateAd(10, new CreateOrUpdateAd(), authentication));
    }
}

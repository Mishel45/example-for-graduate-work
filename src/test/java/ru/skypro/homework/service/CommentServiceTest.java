package ru.skypro.homework.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import ru.skypro.homework.dto.Role;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.CommentEntity;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.mapper.CommentMapper;
import ru.skypro.homework.repository.CommentRepository;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;
    @Mock
    private CommentMapper commentMapper;
    @Mock
    private AdService adService;
    @Mock
    private UserService userService;
    @Mock
    private Authentication authentication;

    @InjectMocks
    private CommentService commentService;

    @Test
    void deleteComment_whenNotAuthorAndNotAdmin_throwsAccessDeniedException() {
        UserEntity author = new UserEntity();
        author.setId(1);

        UserEntity anotherUser = new UserEntity();
        anotherUser.setId(2);
        anotherUser.setRole(Role.USER);

        AdEntity ad = new AdEntity();
        ad.setId(10);

        CommentEntity comment = new CommentEntity();
        comment.setId(100);
        comment.setAuthor(author);
        comment.setAd(ad);

        when(adService.getAdEntityById(10)).thenReturn(ad);
        when(commentRepository.findById(100)).thenReturn(Optional.of(comment));
        when(authentication.getName()).thenReturn("other@mail.ru");
        when(authentication.getAuthorities()).thenReturn(Collections.emptyList());
        when(userService.getUserEntityByEmail("other@mail.ru")).thenReturn(anotherUser);

        assertThrows(AccessDeniedException.class,
                () -> commentService.deleteComment(10, 100, authentication));
        verify(commentRepository, never()).delete(any());
    }
}

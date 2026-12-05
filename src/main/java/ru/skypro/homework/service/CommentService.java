package ru.skypro.homework.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skypro.homework.constant.AppConstants;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.dto.Role;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.CommentEntity;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.exception.ResourceNotFoundException;
import ru.skypro.homework.mapper.CommentMapper;
import ru.skypro.homework.repository.CommentRepository;

import java.time.Instant;
import java.util.List;

/**
 * Сервис для управления комментариями к объявлениям.
 */

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final CommentMapper commentMapper;
    private final AdService adService;
    private final UserService userService;

    /**
     * Возвращает список всех комментариев к указанному объявлению.
     *
     * @param adId идентификатор объявления
     * @return обёртка {@link Comments} с количеством и списком комментариев
     */

    @Transactional(readOnly = true)
    public Comments getComments(Integer adId) {
        adService.getAdEntityById(adId);
        List<Comment> commentList = commentMapper.toDtoList(commentRepository.findAllByAdId(adId));
        Comments comments = new Comments();
        comments.setCount(commentList.size());
        comments.setResults(commentList);
        return comments;
    }

    /**
     * Добавляет новый комментарий к объявлению от имени текущего пользователя.
     *
     * @param adId           идентификатор объявления
     * @param dto            DTO с текстом комментария
     * @param authentication данные аутентификации автора комментария
     * @return созданный комментарий в формате {@link Comment}
     */

    @Transactional
    public Comment addComment(Integer adId, CreateOrUpdateComment dto, Authentication authentication) {
        AdEntity ad = adService.getAdEntityById(adId);
        UserEntity author = userService.getUserEntityByEmail(authentication.getName());

        CommentEntity comment = commentMapper.toEntity(dto);
        comment.setAd(ad);
        comment.setAuthor(author);
        comment.setCreatedAt(Instant.now().toEpochMilli());

        return commentMapper.toDto(commentRepository.save(comment));
    }

    /**
     * Удаляет комментарий при наличии прав автора комментария или администратора.
     *
     * @param adId           идентификатор объявления
     * @param commentId      идентификатор комментария
     * @param authentication данные аутентификации текущего пользователя
     */

    @Transactional
    public void deleteComment(Integer adId, Integer commentId, Authentication authentication) {
        CommentEntity comment = getCommentEntity(adId, commentId);
        checkAccess(comment, authentication);
        commentRepository.delete(comment);
    }

    /**
     * Изменяет текст комментария при наличии прав автора комментария или администратора.
     *
     * @param adId           идентификатор объявления
     * @param commentId      идентификатор комментария
     * @param dto            DTO с обновлённым текстом комментария
     * @param authentication данные аутентификации текущего пользователя
     * @return обновлённый комментарий в формате {@link Comment}
     */

    @Transactional
    public Comment updateComment(Integer adId, Integer commentId, CreateOrUpdateComment dto, Authentication authentication) {
        CommentEntity comment = getCommentEntity(adId, commentId);
        checkAccess(comment, authentication);
        comment.setText(dto.getText());
        return commentMapper.toDto(commentRepository.save(comment));
    }

    private CommentEntity getCommentEntity(Integer adId, Integer commentId) {
        adService.getAdEntityById(adId);
        CommentEntity comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Комментарий не найден: " + commentId));
        if (!comment.getAd().getId().equals(adId)) {
            throw new ResourceNotFoundException("Комментарий не относится к указанному объявлению");
        }
        return comment;
    }

    private void checkAccess(CommentEntity comment, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals(AppConstants.ROLE_PREFIX + Role.ADMIN.name()));
        UserEntity currentUser = userService.getUserEntityByEmail(authentication.getName());
        boolean isAuthor = comment.getAuthor().getId().equals(currentUser.getId());
        if (!isAdmin && !isAuthor) {
            throw new AccessDeniedException("Недостаточно прав для изменения или удаления комментария");
        }
    }
}
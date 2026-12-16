package ru.urfu.media_portal.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.urfu.media_portal.document.Comment;
import ru.urfu.media_portal.document.ContentType;
import ru.urfu.media_portal.repository.CommentRepository;

import java.util.List;

/**
 * Сервис для управления комментариями в MongoDB.
 */
@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;

    /**
     * Создаёт корневой комментарий.
     *
     * @param comment комментарий без parentId
     * @return сохранённый комментарий с присвоенным ID
     */
    @Transactional
    public Comment createComment(Comment comment) {
        comment.setParentId(null);
        return commentRepository.save(comment);
    }

    /**
     * Создаёт ответ на существующий комментарий.
     *
     * @param parentId ID родительского комментария
     * @param reply ответный комментарий
     * @return сохранённый ответ с присвоенным ID
     * @throws RuntimeException если родительский комментарий не найден
     */
    @Transactional
    public Comment addReply(String parentId, Comment reply) {
        reply.setParentId(parentId);
        return commentRepository.save(reply);
    }

    /**
     * Возвращает все комментарии для контента в порядке создания.
     *
     * @param contentType тип контента
     * @param contentId идентификатор контента
     * @return плоский список комментариев
     */
    @Transactional(readOnly = true)
    public List<Comment> getCommentTree(ContentType contentType, Long contentId) {
        return commentRepository.findByContentTypeAndContentIdOrderByCreatedAtAsc(contentType, contentId);
    }
}

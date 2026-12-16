package ru.urfu.media_portal.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import ru.urfu.media_portal.document.Comment;
import ru.urfu.media_portal.document.ContentType;

import java.util.List;

/**
 * Репозиторий для работы с комментариями в MongoDB.
 */
public interface CommentRepository extends MongoRepository<Comment, String> {

    /**
     * Находит все комментарии для контента указанного типа.
     *
     * @param contentType тип контента
     * @param contentId идентификатор контента
     * @return список комментариев
     */
    List<Comment> findByContentTypeAndContentIdOrderByCreatedAtAsc(ContentType contentType, Long contentId);
}

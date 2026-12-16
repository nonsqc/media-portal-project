package ru.urfu.media_portal.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Документ комментария в MongoDB.
 * <p>
 * Комментарии привязываются к контенту (статьям, видео, подкастам)
 * через contentId и contentType. Поддерживаются вложенные ответы через parentId.
 */
@Document(collection = "comments")
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Comment {

    @Id
    private String id;

    /**
     * Идентификатор контента (статьи, видео или подкаста).
     */
    private Long contentId;

    /**
     * Тип контента.
     */
    private ContentType contentType;

    /**
     * Автор комментария.
     */
    private String author;

    /**
     * Текст комментария.
     */
    private String text;

    /**
     * ID родительского комментария. Null для корневых комментариев.
     */
    private String parentId;

    /**
     * Дата создания комментария.
     */
    @CreatedDate
    private LocalDateTime createdAt;

    /**
     * Дополнительные метаданные для гибкой схемы.
     */
    private Map<String, Object> metadata;
}

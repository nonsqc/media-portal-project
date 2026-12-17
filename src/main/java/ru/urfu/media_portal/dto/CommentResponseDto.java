package ru.urfu.media_portal.dto;

import lombok.*;
import ru.urfu.media_portal.document.ContentType;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentResponseDto {
    private String id;
    private Long contentId;
    private ContentType contentType;
    private String author;
    private String text;
    private String parentId;
    private LocalDateTime createdAt;
    private Map<String, Object> metadata;
}

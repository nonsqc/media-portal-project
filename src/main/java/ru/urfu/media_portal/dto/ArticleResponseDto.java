package ru.urfu.media_portal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO для ответа с данными статьи.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArticleResponseDto {

    private Long id;
    private String title;
    private String text;
    private String author;
    private LocalDateTime publishedAt;
}

package ru.urfu.media_portal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO для создания и обновления статьи.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArticleRequestDto {

    @NotBlank(message = "Title must not be blank")
    private String title;

    @NotBlank(message = "Text must not be blank")
    private String text;

    @NotBlank(message = "Author must not be blank")
    private String author;

    @NotNull(message = "Published date must not be null")
    private LocalDateTime publishedAt;
}

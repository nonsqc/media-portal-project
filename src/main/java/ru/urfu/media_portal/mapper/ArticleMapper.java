package ru.urfu.media_portal.mapper;

import org.springframework.stereotype.Component;
import ru.urfu.media_portal.dto.ArticleRequestDto;
import ru.urfu.media_portal.dto.ArticleResponseDto;
import ru.urfu.media_portal.entity.Article;

/**
 * Маппер для преобразования между Article и DTO.
 */
@Component
public class ArticleMapper {

    /**
     * Преобразует ArticleRequestDto в сущность Article.
     */
    public Article toEntity(ArticleRequestDto dto) {
        return Article.builder()
                .title(dto.getTitle())
                .text(dto.getText())
                .author(dto.getAuthor())
                .publishedAt(dto.getPublishedAt())
                .build();
    }

    /**
     * Преобразует сущность Article в ArticleResponseDto.
     */
    public ArticleResponseDto toDto(Article article) {
        return ArticleResponseDto.builder()
                .id(article.getId())
                .title(article.getTitle())
                .text(article.getText())
                .author(article.getAuthor())
                .publishedAt(article.getPublishedAt())
                .build();
    }

    /**
     * Обновляет поля сущности Article данными из ArticleRequestDto.
     */
    public void updateEntityFromDto(ArticleRequestDto dto, Article article) {
        article.setTitle(dto.getTitle());
        article.setText(dto.getText());
        article.setAuthor(dto.getAuthor());
        article.setPublishedAt(dto.getPublishedAt());
    }
}

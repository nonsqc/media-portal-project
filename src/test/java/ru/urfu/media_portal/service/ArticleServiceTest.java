package ru.urfu.media_portal.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.urfu.media_portal.dto.ArticleRequestDto;
import ru.urfu.media_portal.dto.ArticleResponseDto;
import ru.urfu.media_portal.entity.Article;
import ru.urfu.media_portal.exception.ResourceNotFoundException;
import ru.urfu.media_portal.mapper.ArticleMapper;
import ru.urfu.media_portal.repository.ArticleRepository;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Модульные тесты для {@link ArticleService}.
 */
@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    @Mock
    private ArticleRepository articleRepository;

    @Mock
    private ArticleMapper articleMapper;

    @InjectMocks
    private ArticleService articleService;

    private static final Long ARTICLE_ID = 1L;

    private ArticleRequestDto createRequestDto() {
        return ArticleRequestDto.builder()
                .title("Test Title")
                .text("Test Text")
                .author("Test Author")
                .publishedAt(LocalDateTime.now())
                .build();
    }

    private Article createArticle() {
        return Article.builder()
                .id(ARTICLE_ID)
                .title("Test Title")
                .text("Test Text")
                .author("Test Author")
                .publishedAt(LocalDateTime.now())
                .build();
    }

    private ArticleResponseDto createResponseDto() {
        return ArticleResponseDto.builder()
                .id(ARTICLE_ID)
                .title("Test Title")
                .text("Test Text")
                .author("Test Author")
                .publishedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void create_shouldReturnResponseDto() {
        ArticleRequestDto dto = createRequestDto();
        Article article = createArticle();
        ArticleResponseDto response = createResponseDto();

        when(articleMapper.toEntity(dto)).thenReturn(article);
        when(articleRepository.save(article)).thenReturn(article);
        when(articleMapper.toDto(article)).thenReturn(response);

        ArticleResponseDto result = articleService.create(dto);

        assertNotNull(result);
        assertEquals(ARTICLE_ID, result.getId());
        assertEquals("Test Title", result.getTitle());
        verify(articleRepository).save(article);
    }

    @Test
    void getById_shouldReturnResponseDto() {
        Article article = createArticle();
        ArticleResponseDto response = createResponseDto();

        when(articleRepository.findById(ARTICLE_ID)).thenReturn(Optional.of(article));
        when(articleMapper.toDto(article)).thenReturn(response);

        ArticleResponseDto result = articleService.getById(ARTICLE_ID);

        assertNotNull(result);
        assertEquals(ARTICLE_ID, result.getId());
    }

    @Test
    void getById_shouldThrowExceptionWhenNotFound() {
        when(articleRepository.findById(ARTICLE_ID)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> articleService.getById(ARTICLE_ID)
        );

        assertEquals("Article not found with id: " + ARTICLE_ID, exception.getMessage());
        verify(articleMapper, never()).toDto(any());
    }

    @Test
    void update_shouldReturnResponseDto() {
        ArticleRequestDto dto = createRequestDto();
        Article article = createArticle();
        ArticleResponseDto response = createResponseDto();

        when(articleRepository.findById(ARTICLE_ID)).thenReturn(Optional.of(article));
        when(articleRepository.save(article)).thenReturn(article);
        when(articleMapper.toDto(article)).thenReturn(response);

        ArticleResponseDto result = articleService.update(ARTICLE_ID, dto);

        assertNotNull(result);
        assertEquals(ARTICLE_ID, result.getId());
        verify(articleMapper).updateEntityFromDto(dto, article);
    }

    @Test
    void update_shouldThrowExceptionWhenNotFound() {
        ArticleRequestDto dto = createRequestDto();

        when(articleRepository.findById(ARTICLE_ID)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> articleService.update(ARTICLE_ID, dto)
        );

        assertEquals("Article not found with id: " + ARTICLE_ID, exception.getMessage());
    }

    @Test
    void delete_shouldDeleteSuccessfully() {
        when(articleRepository.existsById(ARTICLE_ID)).thenReturn(true);

        articleService.delete(ARTICLE_ID);

        verify(articleRepository).deleteById(ARTICLE_ID);
    }

    @Test
    void delete_shouldThrowExceptionWhenNotFound() {
        when(articleRepository.existsById(ARTICLE_ID)).thenReturn(false);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> articleService.delete(ARTICLE_ID)
        );

        assertEquals("Article not found with id: " + ARTICLE_ID, exception.getMessage());
    }
}

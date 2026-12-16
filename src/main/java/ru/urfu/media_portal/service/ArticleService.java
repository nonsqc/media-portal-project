package ru.urfu.media_portal.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.urfu.media_portal.dto.ArticleRequestDto;
import ru.urfu.media_portal.dto.ArticleResponseDto;
import ru.urfu.media_portal.entity.Article;
import ru.urfu.media_portal.exception.ResourceNotFoundException;
import ru.urfu.media_portal.mapper.ArticleMapper;
import ru.urfu.media_portal.repository.ArticleRepository;

/**
 * Сервис для управления статьями.
 */
@Service
@RequiredArgsConstructor
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final ArticleMapper articleMapper;

    /**
     * Создаёт новую статью.
     */
    @Transactional
    public ArticleResponseDto create(ArticleRequestDto dto) {
        Article article = articleMapper.toEntity(dto);
        article = articleRepository.save(article);
        return articleMapper.toDto(article);
    }

    /**
     * Возвращает статью по идентификатору.
     *
     * @throws ResourceNotFoundException если статья не найдена
     */
    @Transactional(readOnly = true)
    public ArticleResponseDto getById(Long id) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found with id: " + id));
        return articleMapper.toDto(article);
    }

    /**
     * Возвращает страницу статей.
     */
    @Transactional(readOnly = true)
    public Page<ArticleResponseDto> getAll(Pageable pageable) {
        return articleRepository.findAll(pageable).map(articleMapper::toDto);
    }

    /**
     * Обновляет существующую статью.
     *
     * @throws ResourceNotFoundException если статья не найдена
     */
    @Transactional
    public ArticleResponseDto update(Long id, ArticleRequestDto dto) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found with id: " + id));
        articleMapper.updateEntityFromDto(dto, article);
        article = articleRepository.save(article);
        return articleMapper.toDto(article);
    }

    /**
     * Удаляет статью по идентификатору.
     *
     * @throws ResourceNotFoundException если статья не найдена
     */
    @Transactional
    public void delete(Long id) {
        if (!articleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Article not found with id: " + id);
        }
        articleRepository.deleteById(id);
    }
}

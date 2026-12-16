package ru.urfu.media_portal.controller;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.urfu.media_portal.dto.ArticleRequestDto;
import ru.urfu.media_portal.dto.ArticleResponseDto;
import ru.urfu.media_portal.service.ArticleService;

/**
 * REST-контроллер для управления статьями.
 */
@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
@Tag(name = "Article", description = "API для управления статьями")
public class ArticleController {

    private final ArticleService articleService;

    /**
     * Создаёт новую статью.
     */
    @PostMapping
    @Operation(summary = "Создать статью", description = "Создаёт новую статью и возвращает её данные")
    @ApiResponse(responseCode = "201", description = "Статья успешно создана")
    public ResponseEntity<ArticleResponseDto> create(
            @Parameter(description = "Данные для создания статьи")
            @Valid @RequestBody ArticleRequestDto dto) {
        ArticleResponseDto response = articleService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Возвращает статью по идентификатору.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Получить статью", description = "Возвращает статью по идентификатору")
    @ApiResponse(responseCode = "200", description = "Статья найдена")
    @ApiResponse(responseCode = "404", description = "Статья не найдена")
    public ResponseEntity<ArticleResponseDto> getById(
            @Parameter(description = "Идентификатор статьи")
            @PathVariable Long id) {
        return ResponseEntity.ok(articleService.getById(id));
    }

    /**
     * Возвращает список статей с пагинацией.
     */
    @GetMapping
    @Operation(summary = "Получить список статей", description = "Возвращает страницу статей")
    @ApiResponse(responseCode = "200", description = "Список статей получен")
    public ResponseEntity<Page<ArticleResponseDto>> getAll(
            @Parameter(description = "Параметры пагинации")
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(articleService.getAll(pageable));
    }

    /**
     * Обновляет существующую статью.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Обновить статью", description = "Обновляет данные существующей статьи")
    @ApiResponse(responseCode = "200", description = "Статья успешно обновлена")
    @ApiResponse(responseCode = "404", description = "Статья не найдена")
    public ResponseEntity<ArticleResponseDto> update(
            @Parameter(description = "Идентификатор статьи")
            @PathVariable Long id,
            @Parameter(description = "Обновлённые данные статьи")
            @Valid @RequestBody ArticleRequestDto dto) {
        return ResponseEntity.ok(articleService.update(id, dto));
    }

    /**
     * Удаляет статью по идентификатору.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить статью", description = "Удаляет статью по идентификатору")
    @ApiResponse(responseCode = "204", description = "Статья успешно удалена")
    @ApiResponse(responseCode = "404", description = "Статья не найдена")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Идентификатор статьи")
            @PathVariable Long id) {
        articleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

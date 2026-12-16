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
import ru.urfu.media_portal.dto.VideoRequestDto;
import ru.urfu.media_portal.dto.VideoResponseDto;
import ru.urfu.media_portal.service.VideoService;

/**
 * REST-контроллер для управления видео.
 */
@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
@Tag(name = "Video", description = "API для управления видео")
public class VideoController {

    private final VideoService videoService;

    /**
     * Создаёт новое видео.
     */
    @PostMapping
    @Operation(summary = "Создать видео", description = "Создаёт новое видео и возвращает его данные")
    @ApiResponse(responseCode = "201", description = "Видео успешно создано")
    public ResponseEntity<VideoResponseDto> create(
            @Parameter(description = "Данные для создания видео")
            @Valid @RequestBody VideoRequestDto dto) {
        VideoResponseDto response = videoService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Возвращает видео по идентификатору.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Получить видео", description = "Возвращает видео по идентификатору")
    @ApiResponse(responseCode = "200", description = "Видео найдено")
    @ApiResponse(responseCode = "404", description = "Видео не найдено")
    public ResponseEntity<VideoResponseDto> getById(
            @Parameter(description = "Идентификатор видео")
            @PathVariable Long id) {
        return ResponseEntity.ok(videoService.getById(id));
    }

    /**
     * Возвращает список видео с пагинацией.
     */
    @GetMapping
    @Operation(summary = "Получить список видео", description = "Возвращает страницу видео")
    @ApiResponse(responseCode = "200", description = "Список видео получен")
    public ResponseEntity<Page<VideoResponseDto>> getAll(
            @Parameter(description = "Параметры пагинации")
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(videoService.getAll(pageable));
    }

    /**
     * Обновляет существующее видео.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Обновить видео", description = "Обновляет данные существующего видео")
    @ApiResponse(responseCode = "200", description = "Видео успешно обновлено")
    @ApiResponse(responseCode = "404", description = "Видео не найдено")
    public ResponseEntity<VideoResponseDto> update(
            @Parameter(description = "Идентификатор видео")
            @PathVariable Long id,
            @Parameter(description = "Обновлённые данные видео")
            @Valid @RequestBody VideoRequestDto dto) {
        return ResponseEntity.ok(videoService.update(id, dto));
    }

    /**
     * Удаляет видео по идентификатору.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить видео", description = "Удаляет видео по идентификатору")
    @ApiResponse(responseCode = "204", description = "Видео успешно удалено")
    @ApiResponse(responseCode = "404", description = "Видео не найдено")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Идентификатор видео")
            @PathVariable Long id) {
        videoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

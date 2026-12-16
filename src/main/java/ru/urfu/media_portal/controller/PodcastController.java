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
import ru.urfu.media_portal.dto.EpisodeRequestDto;
import ru.urfu.media_portal.dto.PodcastRequestDto;
import ru.urfu.media_portal.dto.PodcastResponseDto;
import ru.urfu.media_portal.service.PodcastService;

import java.util.List;

/**
 * REST-контроллер для управления подкастами и их эпизодами.
 */
@RestController
@RequestMapping("/api/podcasts")
@RequiredArgsConstructor
@Tag(name = "Podcast", description = "API для управления подкастами и эпизодами")
public class PodcastController {

    private final PodcastService podcastService;

    /**
     * Создаёт новый подкаст.
     */
    @PostMapping
    @Operation(summary = "Создать подкаст", description = "Создаёт новый подкаст и возвращает его данные")
    @ApiResponse(responseCode = "201", description = "Подкаст успешно создан")
    public ResponseEntity<PodcastResponseDto> create(
            @Parameter(description = "Данные для создания подкаста")
            @Valid @RequestBody PodcastRequestDto dto) {
        PodcastResponseDto response = podcastService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Возвращает подкаст по идентификатору.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Получить подкаст", description = "Возвращает подкаст по идентификатору с эпизодами")
    @ApiResponse(responseCode = "200", description = "Подкаст найден")
    @ApiResponse(responseCode = "404", description = "Подкаст не найден")
    public ResponseEntity<PodcastResponseDto> getById(
            @Parameter(description = "Идентификатор подкаста")
            @PathVariable Long id) {
        return ResponseEntity.ok(podcastService.getById(id));
    }

    /**
     * Возвращает список подкастов с пагинацией.
     */
    @GetMapping
    @Operation(summary = "Получить список подкастов", description = "Возвращает страницу подкастов")
    @ApiResponse(responseCode = "200", description = "Список подкастов получен")
    public ResponseEntity<Page<PodcastResponseDto>> getAll(
            @Parameter(description = "Параметры пагинации")
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(podcastService.getAll(pageable));
    }

    /**
     * Обновляет существующий подкаст.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Обновить подкаст", description = "Обновляет данные существующего подкаста")
    @ApiResponse(responseCode = "200", description = "Подкаст успешно обновлён")
    @ApiResponse(responseCode = "404", description = "Подкаст не найден")
    public ResponseEntity<PodcastResponseDto> update(
            @Parameter(description = "Идентификатор подкаста")
            @PathVariable Long id,
            @Parameter(description = "Обновлённые данные подкаста")
            @Valid @RequestBody PodcastRequestDto dto) {
        return ResponseEntity.ok(podcastService.update(id, dto));
    }

    /**
     * Удаляет подкаст по идентификатору.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить подкаст", description = "Удаляет подкаст по идентификатору")
    @ApiResponse(responseCode = "204", description = "Подкаст успешно удалён")
    @ApiResponse(responseCode = "404", description = "Подкаст не найден")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Идентификатор подкаста")
            @PathVariable Long id) {
        podcastService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Добавляет эпизод к подкасту.
     */
    @PostMapping("/{id}/episodes")
    @Operation(summary = "Добавить эпизод", description = "Создаёт новый эпизод для указанного подкаста")
    @ApiResponse(responseCode = "201", description = "Эпизод успешно создан")
    @ApiResponse(responseCode = "404", description = "Подкаст не найден")
    public ResponseEntity<PodcastResponseDto> addEpisode(
            @Parameter(description = "Идентификатор подкаста")
            @PathVariable Long id,
            @Parameter(description = "Данные для создания эпизода")
            @Valid @RequestBody EpisodeRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(podcastService.addEpisode(id, dto));
    }

    /**
     * Возвращает список эпизодов подкаста.
     */
    @GetMapping("/{id}/episodes")
    @Operation(summary = "Получить эпизоды", description = "Возвращает список эпизодов подкаста")
    @ApiResponse(responseCode = "200", description = "Список эпизодов получен")
    @ApiResponse(responseCode = "404", description = "Подкаст не найден")
    public ResponseEntity<List<ru.urfu.media_portal.dto.EpisodeResponseDto>> getEpisodes(
            @Parameter(description = "Идентификатор подкаста")
            @PathVariable Long id) {
        return ResponseEntity.ok(podcastService.getEpisodes(id));
    }

    /**
     * Обновляет эпизод подкаста.
     */
    @PutMapping("/{podcastId}/episodes/{episodeId}")
    @Operation(summary = "Обновить эпизод", description = "Обновляет данные эпизода подкаста")
    @ApiResponse(responseCode = "200", description = "Эпизод успешно обновлён")
    @ApiResponse(responseCode = "404", description = "Подкаст или эпизод не найден")
    public ResponseEntity<PodcastResponseDto> updateEpisode(
            @Parameter(description = "Идентификатор подкаста")
            @PathVariable Long podcastId,
            @Parameter(description = "Идентификатор ��пизода")
            @PathVariable Long episodeId,
            @Parameter(description = "Обновлённые данные эпизода")
            @Valid @RequestBody EpisodeRequestDto dto) {
        return ResponseEntity.ok(podcastService.updateEpisode(podcastId, episodeId, dto));
    }

    /**
     * Удаляет эпизод из подкаста.
     */
    @DeleteMapping("/{podcastId}/episodes/{episodeId}")
    @Operation(summary = "Удалить эпизод", description = "Удаляет эпизод из подкаста")
    @ApiResponse(responseCode = "200", description = "Эпизод успешно удалён")
    @ApiResponse(responseCode = "404", description = "Подкаст или эпизод не найден")
    public ResponseEntity<PodcastResponseDto> deleteEpisode(
            @Parameter(description = "Идентификатор подкаста")
            @PathVariable Long podcastId,
            @Parameter(description = "Идентификатор эпизода")
            @PathVariable Long episodeId) {
        return ResponseEntity.ok(podcastService.deleteEpisode(podcastId, episodeId));
    }
}

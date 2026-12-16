package ru.urfu.media_portal.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.urfu.media_portal.document.Comment;
import ru.urfu.media_portal.document.ContentType;
import ru.urfu.media_portal.service.CommentService;

import java.util.List;

/**
 * REST-контроллер для управления комментариями.
 */
@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
@Tag(name = "Comment", description = "API для управления комментариями")
public class CommentController {

    private final CommentService commentService;

    /**
     * Создаёт корневой комментарий для контента.
     */
    @PostMapping
    @Operation(summary = "Создать комментарий", description = "Создаёт новый корневой комментарий")
    @ApiResponse(responseCode = "201", description = "Комментарий успешно создан")
    public ResponseEntity<Comment> createComment(
            @Parameter(description = "Данные комментария")
            @RequestBody Comment comment) {
        Comment created = commentService.createComment(comment);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Создаёт ответ на существующий комментарий.
     */
    @PostMapping("/{parentId}/replies")
    @Operation(summary = "Добавить ответ", description = "Создаёт ответ на существующий комментарий")
    @ApiResponse(responseCode = "201", description = "Ответ успешно создан")
    public ResponseEntity<Comment> addReply(
            @Parameter(description = "ID родительского комментария")
            @PathVariable String parentId,
            @Parameter(description = "Данные ответного комментария")
            @RequestBody Comment reply) {
        Comment created = commentService.addReply(parentId, reply);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Возвращает все комментарии для указанного контента.
     */
    @GetMapping
    @Operation(summary = "Получить комментарии", description = "Возвращает список комментариев для контента")
    @ApiResponse(responseCode = "200", description = "Список комментариев получен")
    public ResponseEntity<List<Comment>> getComments(
            @Parameter(description = "Идентификатор контента")
            @RequestParam Long contentId,
            @Parameter(description = "Тип контента (ARTICLE, VIDEO, PODCAST)")
            @RequestParam ContentType contentType) {
        List<Comment> comments = commentService.getCommentTree(contentType, contentId);
        return ResponseEntity.ok(comments);
    }
}

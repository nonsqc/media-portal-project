package ru.urfu.media_portal.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.urfu.media_portal.document.ContentType;
import ru.urfu.media_portal.dto.CommentCreateRequestDto;
import ru.urfu.media_portal.dto.CommentReplyRequestDto;
import ru.urfu.media_portal.dto.CommentResponseDto;
import ru.urfu.media_portal.dto.CommentTreeResponseDto;
import ru.urfu.media_portal.service.CommentService;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
@Tag(name = "Comment", description = "API для управления комментариями")
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    @Operation(summary = "Создать корневой комментарий")
    public ResponseEntity<CommentResponseDto> createComment(
            @Valid @RequestBody CommentCreateRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(commentService.createComment(request));
    }

    @PostMapping("/{parentId}/replies")
    @Operation(summary = "Добавить ответ на комментарий")
    public ResponseEntity<CommentResponseDto> addReply(
            @PathVariable String parentId,
            @Valid @RequestBody CommentReplyRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(commentService.addReply(parentId, request));
    }

    @GetMapping
    @Operation(summary = "Получить дерево комментариев для контента")
    public ResponseEntity<List<CommentTreeResponseDto>> getComments(
            @RequestParam Long contentId,
            @RequestParam ContentType contentType) {
        return ResponseEntity.ok(commentService.getCommentTree(contentType, contentId));
    }
}

package ru.urfu.media_portal.mapper;

import org.springframework.stereotype.Component;
import ru.urfu.media_portal.document.Comment;
import ru.urfu.media_portal.dto.CommentCreateRequestDto;
import ru.urfu.media_portal.dto.CommentReplyRequestDto;
import ru.urfu.media_portal.dto.CommentResponseDto;
import ru.urfu.media_portal.dto.CommentTreeResponseDto;

@Component
public class CommentMapper {

    public Comment toDocument(CommentCreateRequestDto dto) {
        return Comment.builder()
                .contentId(dto.getContentId())
                .contentType(dto.getContentType())
                .author(dto.getAuthor())
                .text(dto.getText())
                .metadata(dto.getMetadata())
                .parentId(null)
                .build();
    }

    public Comment toReply(CommentReplyRequestDto dto, Comment parent) {
        return Comment.builder()
                .contentId(parent.getContentId())
                .contentType(parent.getContentType())
                .author(dto.getAuthor())
                .text(dto.getText())
                .metadata(dto.getMetadata())
                .parentId(parent.getId())
                .build();
    }

    public CommentResponseDto toResponse(Comment comment) {
        return CommentResponseDto.builder()
                .id(comment.getId())
                .contentId(comment.getContentId())
                .contentType(comment.getContentType())
                .author(comment.getAuthor())
                .text(comment.getText())
                .parentId(comment.getParentId())
                .createdAt(comment.getCreatedAt())
                .metadata(comment.getMetadata())
                .build();
    }

    public CommentTreeResponseDto toTreeNode(Comment comment) {
        return CommentTreeResponseDto.builder()
                .id(comment.getId())
                .contentId(comment.getContentId())
                .contentType(comment.getContentType())
                .author(comment.getAuthor())
                .text(comment.getText())
                .parentId(comment.getParentId())
                .createdAt(comment.getCreatedAt())
                .metadata(comment.getMetadata())
                .build();
    }
}

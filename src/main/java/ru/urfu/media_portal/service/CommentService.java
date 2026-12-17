package ru.urfu.media_portal.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.urfu.media_portal.document.Comment;
import ru.urfu.media_portal.document.ContentType;
import ru.urfu.media_portal.dto.CommentCreateRequestDto;
import ru.urfu.media_portal.dto.CommentReplyRequestDto;
import ru.urfu.media_portal.dto.CommentResponseDto;
import ru.urfu.media_portal.dto.CommentTreeResponseDto;
import ru.urfu.media_portal.exception.ResourceNotFoundException;
import ru.urfu.media_portal.mapper.CommentMapper;
import ru.urfu.media_portal.repository.CommentRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final CommentMapper commentMapper;

    // MongoDB single-document writes are atomic; no cross-document transaction is needed here.
    public CommentResponseDto createComment(CommentCreateRequestDto request) {
        Comment saved = commentRepository.save(commentMapper.toDocument(request));
        return commentMapper.toResponse(saved);
    }

    public CommentResponseDto addReply(String parentId, CommentReplyRequestDto request) {
        Comment parent = commentRepository.findById(parentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Parent comment not found with id: " + parentId));

        Comment reply = commentMapper.toReply(request, parent);
        return commentMapper.toResponse(commentRepository.save(reply));
    }

    public List<CommentTreeResponseDto> getCommentTree(ContentType contentType, Long contentId) {
        List<Comment> comments = commentRepository
                .findByContentTypeAndContentIdOrderByCreatedAtAsc(contentType, contentId);

        Map<String, CommentTreeResponseDto> nodes = new LinkedHashMap<>();
        for (Comment comment : comments) {
            nodes.put(comment.getId(), commentMapper.toTreeNode(comment));
        }

        List<CommentTreeResponseDto> roots = new ArrayList<>();
        for (Comment comment : comments) {
            CommentTreeResponseDto node = nodes.get(comment.getId());
            CommentTreeResponseDto parent = comment.getParentId() == null
                    ? null
                    : nodes.get(comment.getParentId());

            // A missing parent can only occur in legacy/corrupt data. Keep the node visible
            // as a root rather than silently dropping it from the API response.
            if (parent == null) {
                roots.add(node);
            } else {
                parent.getReplies().add(node);
            }
        }
        return roots;
    }
}

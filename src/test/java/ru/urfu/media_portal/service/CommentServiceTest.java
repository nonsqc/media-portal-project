package ru.urfu.media_portal.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.urfu.media_portal.document.Comment;
import ru.urfu.media_portal.document.ContentType;
import ru.urfu.media_portal.dto.CommentReplyRequestDto;
import ru.urfu.media_portal.dto.CommentTreeResponseDto;
import ru.urfu.media_portal.exception.ResourceNotFoundException;
import ru.urfu.media_portal.mapper.CommentMapper;
import ru.urfu.media_portal.repository.CommentRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock private CommentRepository commentRepository;
    @Mock private CommentMapper commentMapper;
    @InjectMocks private CommentService commentService;

    @Test
    void addReply_shouldInheritContentReferenceFromParent() {
        Comment parent = Comment.builder()
                .id("parent-1").contentId(42L).contentType(ContentType.ARTICLE)
                .author("Parent author").text("Root").build();
        Comment reply = Comment.builder()
                .id("reply-1").contentId(42L).contentType(ContentType.ARTICLE)
                .parentId("parent-1").author("Reply author").text("Reply").build();

        when(commentRepository.findById("parent-1")).thenReturn(Optional.of(parent));
        when(commentMapper.toReply(any(CommentReplyRequestDto.class), eq(parent))).thenReturn(reply);
        when(commentRepository.save(reply)).thenReturn(reply);
        when(commentMapper.toResponse(reply)).thenReturn(null);

        commentService.addReply("parent-1", CommentReplyRequestDto.builder()
                .author("Reply author").text("Reply").build());

        verify(commentMapper).toReply(any(CommentReplyRequestDto.class), eq(parent));
        verify(commentRepository).save(reply);
        assertEquals(parent.getContentId(), reply.getContentId());
        assertEquals(parent.getContentType(), reply.getContentType());
        assertEquals(parent.getId(), reply.getParentId());
    }

    @Test
    void addReply_shouldFailWhenParentDoesNotExist() {
        when(commentRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> commentService.addReply(
                "missing", CommentReplyRequestDto.builder().author("A").text("B").build()));

        verify(commentRepository, never()).save(any());
    }

    @Test
    void getCommentTree_shouldBuildThreeLevelsAndSeparateRoots() {
        LocalDateTime now = LocalDateTime.now();
        Comment root = comment("root", null, "Root", now);
        Comment child = comment("child", "root", "Child", now.plusSeconds(1));
        Comment grandchild = comment("grandchild", "child", "Grandchild", now.plusSeconds(2));
        Comment secondRoot = comment("root-2", null, "Second root", now.plusSeconds(3));

        when(commentRepository.findByContentTypeAndContentIdOrderByCreatedAtAsc(
                ContentType.ARTICLE, 42L)).thenReturn(List.of(root, child, grandchild, secondRoot));
        when(commentMapper.toTreeNode(any(Comment.class))).thenAnswer(invocation -> {
            Comment c = invocation.getArgument(0);
            return CommentTreeResponseDto.builder().id(c.getId()).text(c.getText()).build();
        });

        List<CommentTreeResponseDto> tree = commentService.getCommentTree(ContentType.ARTICLE, 42L);

        assertEquals(2, tree.size());
        assertEquals("root", tree.get(0).getId());
        assertEquals("child", tree.get(0).getReplies().get(0).getId());
        assertEquals("grandchild", tree.get(0).getReplies().get(0).getReplies().get(0).getId());
        assertEquals("root-2", tree.get(1).getId());
    }

    private Comment comment(String id, String parentId, String text, LocalDateTime createdAt) {
        return Comment.builder().id(id).contentId(42L).contentType(ContentType.ARTICLE)
                .author("Author").text(text).parentId(parentId).createdAt(createdAt)
                .metadata(Map.of("source", "test")).build();
    }
}

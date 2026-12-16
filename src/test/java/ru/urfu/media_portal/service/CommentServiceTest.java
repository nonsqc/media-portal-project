package ru.urfu.media_portal.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.urfu.media_portal.document.Comment;
import ru.urfu.media_portal.document.ContentType;
import ru.urfu.media_portal.repository.CommentRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Модульные тесты для {@link CommentService}.
 */
@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @InjectMocks
    private CommentService commentService;

    private Comment createComment() {
        return Comment.builder()
                .id("comment-1")
                .contentId(1L)
                .contentType(ContentType.ARTICLE)
                .author("Test Author")
                .text("Test comment text")
                .parentId(null)
                .createdAt(LocalDateTime.now())
                .build();
    }

    private Comment createReply() {
        return Comment.builder()
                .id("comment-2")
                .contentId(1L)
                .contentType(ContentType.ARTICLE)
                .author("Reply Author")
                .text("Test reply text")
                .parentId("comment-1")
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createComment_shouldSaveAndReturnComment() {
        Comment comment = createComment();
        Comment saved = Comment.builder()
                .id("saved-id")
                .contentId(1L)
                .contentType(ContentType.ARTICLE)
                .author("Test Author")
                .text("Test comment text")
                .parentId(null)
                .createdAt(LocalDateTime.now())
                .build();

        when(commentRepository.save(any(Comment.class))).thenReturn(saved);

        Comment result = commentService.createComment(comment);

        assertNotNull(result);
        assertEquals("saved-id", result.getId());
        assertEquals(null, result.getParentId());
        verify(commentRepository).save(any(Comment.class));
    }

    @Test
    void addReply_shouldSaveReplyWithParentId() {
        Comment reply = createReply();
        Comment saved = Comment.builder()
                .id("reply-id")
                .contentId(1L)
                .contentType(ContentType.ARTICLE)
                .author("Reply Author")
                .text("Test reply text")
                .parentId("parent-id")
                .createdAt(LocalDateTime.now())
                .build();

        when(commentRepository.save(any(Comment.class))).thenReturn(saved);

        Comment result = commentService.addReply("parent-id", reply);

        assertNotNull(result);
        assertEquals("parent-id", result.getParentId());
        verify(commentRepository).save(any(Comment.class));
    }

    @Test
    void getCommentTree_shouldReturnCommentsForContent() {
        Comment comment1 = createComment();
        Comment comment2 = createReply();
        List<Comment> comments = List.of(comment1, comment2);

        when(commentRepository.findByContentTypeAndContentIdOrderByCreatedAtAsc(
                ContentType.ARTICLE, 1L)).thenReturn(comments);

        List<Comment> result = commentService.getCommentTree(ContentType.ARTICLE, 1L);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("comment-1", result.get(0).getId());
        verify(commentRepository).findByContentTypeAndContentIdOrderByCreatedAtAsc(
                ContentType.ARTICLE, 1L);
    }
}

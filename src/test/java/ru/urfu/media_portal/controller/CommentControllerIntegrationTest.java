package ru.urfu.media_portal.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.urfu.media_portal.MediaPortalApplication;
import ru.urfu.media_portal.TestcontainersConfiguration;
import ru.urfu.media_portal.document.Comment;
import ru.urfu.media_portal.document.ContentType;
import ru.urfu.media_portal.repository.CommentRepository;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Интеграционные тесты для {@link CommentController}.
 * <p>
 * Использует RestClient (из spring-web) и Testcontainers с PostgreSQL и MongoDB.
 * Контейнеры поднимаются через {@link TestcontainersConfiguration} с {@code @ServiceConnection}.
 * При отсутствии Docker тесты пропускаются благодаря
 * аннотации {@code @Testcontainers(disabledWithoutDocker = true)}.
 */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class CommentControllerIntegrationTest {

    @Autowired
    private CommentRepository commentRepository;

    @LocalServerPort
    private int port;

    private RestClient restClient;

    @BeforeEach
    void setUp() {
        restClient = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
        commentRepository.deleteAll();
    }

    @Test
    void createComment_shouldReturn201() {
        Comment comment = Comment.builder()
                .contentId(1L)
                .contentType(ContentType.ARTICLE)
                .author("Test Author")
                .text("Test comment text")
                .build();

        Comment response = restClient.post()
                .uri("/api/comments")
                .body(comment)
                .retrieve()
                .body(Comment.class);

        assertThat(response).isNotNull();
        assertThat(response.getContentId()).isEqualTo(1L);
        assertThat(response.getContentType()).isEqualTo(ContentType.ARTICLE);
        assertThat(response.getAuthor()).isEqualTo("Test Author");
        assertThat(response.getText()).isEqualTo("Test comment text");
        assertThat(response.getParentId()).isNull();
    }

    @Test
    void addReply_shouldReturn201() {
        Comment rootComment = Comment.builder()
                .contentId(1L)
                .contentType(ContentType.ARTICLE)
                .author("Root Author")
                .text("Root comment")
                .build();

        Comment created = restClient.post()
                .uri("/api/comments")
                .body(rootComment)
                .retrieve()
                .body(Comment.class);

        String parentId = created.getId();

        Comment reply = Comment.builder()
                .contentId(1L)
                .contentType(ContentType.ARTICLE)
                .author("Reply Author")
                .text("Reply text")
                .build();

        Comment response = restClient.post()
                .uri("/api/comments/{parentId}/replies", parentId)
                .body(reply)
                .retrieve()
                .body(Comment.class);

        assertThat(response).isNotNull();
        assertThat(response.getParentId()).isEqualTo(parentId);
    }

    @Test
    void getComments_shouldReturn200WithComments() {
        Comment comment1 = Comment.builder()
                .contentId(1L)
                .contentType(ContentType.ARTICLE)
                .author("Author 1")
                .text("Comment 1")
                .build();

        restClient.post()
                .uri("/api/comments")
                .body(comment1)
                .retrieve()
                .body(Comment.class);

        Comment comment2 = Comment.builder()
                .contentId(1L)
                .contentType(ContentType.ARTICLE)
                .author("Author 2")
                .text("Comment 2")
                .build();

        restClient.post()
                .uri("/api/comments")
                .body(comment2)
                .retrieve()
                .body(Comment.class);

        java.util.List<Comment> comments = restClient.get()
                .uri("/api/comments?contentId=1&contentType=ARTICLE")
                .retrieve()
                .body(new org.springframework.core.ParameterizedTypeReference<java.util.List<Comment>>() {});

        assertThat(comments).isNotNull();
        assertThat(comments).hasSize(2);
        assertThat(comments.get(0).getContentId()).isEqualTo(1L);
        assertThat(comments.get(0).getContentType()).isEqualTo(ContentType.ARTICLE);
    }

    @Test
    void getComments_shouldReturnEmptyListForUnknownContent() {
        java.util.List<Comment> comments = restClient.get()
                .uri("/api/comments?contentId=999&contentType=VIDEO")
                .retrieve()
                .body(new org.springframework.core.ParameterizedTypeReference<java.util.List<Comment>>() {});

        assertThat(comments).isNotNull();
        assertThat(comments).isEmpty();
    }
}

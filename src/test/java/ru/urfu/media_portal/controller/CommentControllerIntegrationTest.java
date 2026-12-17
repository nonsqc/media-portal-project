package ru.urfu.media_portal.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.urfu.media_portal.TestcontainersConfiguration;
import ru.urfu.media_portal.document.ContentType;
import ru.urfu.media_portal.dto.CommentCreateRequestDto;
import ru.urfu.media_portal.dto.CommentReplyRequestDto;
import ru.urfu.media_portal.dto.CommentResponseDto;
import ru.urfu.media_portal.dto.CommentTreeResponseDto;
import ru.urfu.media_portal.repository.CommentRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class CommentControllerIntegrationTest {

    @Autowired private CommentRepository commentRepository;
    @LocalServerPort private int port;
    private RestClient client;

    @BeforeEach
    void setUp() {
        client = RestClient.builder().baseUrl("http://localhost:" + port)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE).build();
        commentRepository.deleteAll();
    }

    @Test
    void getComments_shouldReturnNestedTree() {
        CommentResponseDto root = client.post().uri("/api/comments")
                .body(CommentCreateRequestDto.builder().contentId(7L).contentType(ContentType.ARTICLE)
                        .author("A").text("Root").build())
                .retrieve().body(CommentResponseDto.class);
        CommentResponseDto child = client.post().uri("/api/comments/{id}/replies", root.getId())
                .body(CommentReplyRequestDto.builder().author("B").text("Child").build())
                .retrieve().body(CommentResponseDto.class);
        client.post().uri("/api/comments/{id}/replies", child.getId())
                .body(CommentReplyRequestDto.builder().author("C").text("Grandchild").build())
                .retrieve().body(CommentResponseDto.class);

        var tree = client.get().uri("/api/comments?contentId=7&contentType=ARTICLE")
                .retrieve().body(new ParameterizedTypeReference<java.util.List<CommentTreeResponseDto>>() {});

        assertThat(tree).hasSize(1);
        assertThat(tree.get(0).getReplies()).hasSize(1);
        assertThat(tree.get(0).getReplies().get(0).getReplies()).hasSize(1);
        assertThat(tree.get(0).getReplies().get(0).getReplies().get(0).getText())
                .isEqualTo("Grandchild");
    }

    @Test
    void addReply_shouldReturn404WhenParentDoesNotExist() {
        assertThatThrownBy(() -> client.post().uri("/api/comments/{id}/replies", "missing")
                .body(CommentReplyRequestDto.builder().author("A").text("Reply").build())
                .retrieve().toBodilessEntity())
                .isInstanceOf(RestClientResponseException.class)
                .satisfies(ex -> assertThat(((RestClientResponseException) ex).getStatusCode().value())
                        .isEqualTo(404));
    }
}

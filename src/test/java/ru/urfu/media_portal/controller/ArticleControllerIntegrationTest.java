package ru.urfu.media_portal.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.urfu.media_portal.dto.ArticleRequestDto;
import ru.urfu.media_portal.dto.ArticleResponseDto;
import ru.urfu.media_portal.repository.ArticleRepository;

import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Интеграционные тесты для {@link ArticleController}.
 * <p>
 * Использует RestClient (из spring-web) и Testcontainers с PostgreSQL.
 * MongoDB исключена через spring.autoconfigure.exclude.
 * При отсутствии Docker тесты пропускаются благодаря
 * аннотации @Testcontainers(disabledWithoutDocker = true).
 */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.autoconfigure.exclude=" +
                        "org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration," +
                        "org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration"
        }
)
class ArticleControllerIntegrationTest {

    @Autowired
    private tools.jackson.databind.ObjectMapper objectMapper;

    @Autowired
    private ArticleRepository articleRepository;

    @LocalServerPort
    private int port;

    private RestClient restClient;

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @BeforeEach
    void setUp() {
        restClient = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
        articleRepository.deleteAll();
    }

    @Test
    void createArticle_shouldReturn201() {
        ArticleRequestDto dto = ArticleRequestDto.builder()
                .title("Test Article")
                .text("This is a test article content")
                .author("John Doe")
                .publishedAt(LocalDateTime.now())
                .build();

        ArticleResponseDto response = restClient.post()
                .uri("/api/articles")
                .body(dto)
                .retrieve()
                .body(ArticleResponseDto.class);

        assertThat(response).isNotNull();
        assertThat(response.getTitle()).isEqualTo("Test Article");
        assertThat(response.getAuthor()).isEqualTo("John Doe");
        assertThat(response.getId()).isNotNull();
    }

    @Test
    void createArticle_shouldReturn400WhenTitleIsEmpty() {
        ArticleRequestDto dto = ArticleRequestDto.builder()
                .title("")
                .text("This is a test article content")
                .author("John Doe")
                .publishedAt(LocalDateTime.now())
                .build();

        assertThatThrownBy(() -> restClient.post()
                        .uri("/api/articles")
                        .body(dto)
                        .retrieve()
                        .body(ArticleResponseDto.class))
                .isInstanceOf(RestClientResponseException.class)
                .hasFieldOrPropertyWithValue("statusCode", org.springframework.http.HttpStatus.BAD_REQUEST);
    }

    @Test
    void createArticle_shouldReturn400WhenTextIsEmpty() {
        ArticleRequestDto dto = ArticleRequestDto.builder()
                .title("Test Article")
                .text("")
                .author("John Doe")
                .publishedAt(LocalDateTime.now())
                .build();

        assertThatThrownBy(() -> restClient.post()
                        .uri("/api/articles")
                        .body(dto)
                        .retrieve()
                        .body(ArticleResponseDto.class))
                .isInstanceOf(RestClientResponseException.class)
                .hasFieldOrPropertyWithValue("statusCode", org.springframework.http.HttpStatus.BAD_REQUEST);
    }

    @Test
    void createArticle_shouldReturn400WhenPublishedAtIsNull() {
        ArticleRequestDto dto = ArticleRequestDto.builder()
                .title("Test Article")
                .text("This is a test article content")
                .author("John Doe")
                .publishedAt(null)
                .build();

        assertThatThrownBy(() -> restClient.post()
                        .uri("/api/articles")
                        .body(dto)
                        .retrieve()
                        .body(ArticleResponseDto.class))
                .isInstanceOf(RestClientResponseException.class)
                .hasFieldOrPropertyWithValue("statusCode", org.springframework.http.HttpStatus.BAD_REQUEST);
    }

    @Test
    void getArticleById_shouldReturn200WhenFound() {
        ArticleRequestDto createDto = ArticleRequestDto.builder()
                .title("Article for GET")
                .text("Content for GET test")
                .author("Jane Doe")
                .publishedAt(LocalDateTime.now())
                .build();

        ArticleResponseDto created = restClient.post()
                .uri("/api/articles")
                .body(createDto)
                .retrieve()
                .body(ArticleResponseDto.class);

        Long articleId = created.getId();

        ArticleResponseDto article = restClient.get()
                .uri("/api/articles/{id}", articleId)
                .retrieve()
                .body(ArticleResponseDto.class);

        assertThat(article).isNotNull();
        assertThat(article.getTitle()).isEqualTo("Article for GET");
        assertThat(article.getAuthor()).isEqualTo("Jane Doe");
    }

    @Test
    void getArticleById_shouldReturn404WhenNotFound() {
        assertThatThrownBy(() -> restClient.get()
                        .uri("/api/articles/{id}", 999L)
                        .retrieve()
                        .body(ArticleResponseDto.class))
                .isInstanceOf(RestClientResponseException.class)
                .hasFieldOrPropertyWithValue("statusCode", org.springframework.http.HttpStatus.NOT_FOUND);
    }

    @Test
    void getAllArticles_shouldReturn200WithPageStructure() {
        for (int i = 0; i < 3; i++) {
            ArticleRequestDto dto = ArticleRequestDto.builder()
                    .title("Article " + i)
                    .text("Content " + i)
                    .author("Author " + i)
                    .publishedAt(LocalDateTime.now())
                    .build();
            restClient.post()
                    .uri("/api/articles")
                    .body(dto)
                    .retrieve()
                    .body(ArticleResponseDto.class);
        }

        Map<String, Object> page = restClient.get()
                .uri("/api/articles?page=0&size=10")
                .retrieve()
                .body(new org.springframework.core.ParameterizedTypeReference<Map<String, Object>>() {});

        assertThat(page).isNotNull();
        @SuppressWarnings("unchecked")
        java.util.List<Map<String, Object>> content = (java.util.List<Map<String, Object>>) page.get("content");
        assertThat(content).hasSize(3);
        assertThat(content.get(0).get("title")).isEqualTo("Article 0");
    }
}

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
import ru.urfu.media_portal.dto.VideoRequestDto;
import ru.urfu.media_portal.dto.VideoResponseDto;
import ru.urfu.media_portal.repository.VideoRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Интеграционные тесты для {@link VideoController}.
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
class VideoControllerIntegrationTest {

    @Autowired
    private tools.jackson.databind.ObjectMapper objectMapper;

    @Autowired
    private VideoRepository videoRepository;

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
        videoRepository.deleteAll();
    }

    @Test
    void createVideo_shouldReturn201() {
        VideoRequestDto dto = VideoRequestDto.builder()
                .title("Test Video")
                .url("https://example.com/video.mp4")
                .durationSeconds(120)
                .build();

        VideoResponseDto response = restClient.post()
                .uri("/api/videos")
                .body(dto)
                .retrieve()
                .body(VideoResponseDto.class);

        assertThat(response).isNotNull();
        assertThat(response.getTitle()).isEqualTo("Test Video");
        assertThat(response.getUrl()).isEqualTo("https://example.com/video.mp4");
        assertThat(response.getDurationSeconds()).isEqualTo(120);
    }

    @Test
    void createVideo_shouldReturn400WhenTitleIsEmpty() {
        VideoRequestDto dto = VideoRequestDto.builder()
                .title("")
                .url("https://example.com/video.mp4")
                .durationSeconds(120)
                .build();

        assertThatThrownBy(() -> restClient.post()
                        .uri("/api/videos")
                        .body(dto)
                        .retrieve()
                        .body(VideoResponseDto.class))
                .isInstanceOf(RestClientResponseException.class)
                .hasFieldOrPropertyWithValue("statusCode", org.springframework.http.HttpStatus.BAD_REQUEST);
    }

    @Test
    void createVideo_shouldReturn400WhenUrlIsEmpty() {
        VideoRequestDto dto = VideoRequestDto.builder()
                .title("Test Video")
                .url("")
                .durationSeconds(120)
                .build();

        assertThatThrownBy(() -> restClient.post()
                        .uri("/api/videos")
                        .body(dto)
                        .retrieve()
                        .body(VideoResponseDto.class))
                .isInstanceOf(RestClientResponseException.class)
                .hasFieldOrPropertyWithValue("statusCode", org.springframework.http.HttpStatus.BAD_REQUEST);
    }

    @Test
    void createVideo_shouldReturn400WhenDurationIsNegative() {
        VideoRequestDto dto = VideoRequestDto.builder()
                .title("Test Video")
                .url("https://example.com/video.mp4")
                .durationSeconds(-10)
                .build();

        assertThatThrownBy(() -> restClient.post()
                        .uri("/api/videos")
                        .body(dto)
                        .retrieve()
                        .body(VideoResponseDto.class))
                .isInstanceOf(RestClientResponseException.class)
                .hasFieldOrPropertyWithValue("statusCode", org.springframework.http.HttpStatus.BAD_REQUEST);
    }

    @Test
    void createVideo_shouldReturn400WhenDurationIsZero() {
        VideoRequestDto dto = VideoRequestDto.builder()
                .title("Test Video")
                .url("https://example.com/video.mp4")
                .durationSeconds(0)
                .build();

        assertThatThrownBy(() -> restClient.post()
                        .uri("/api/videos")
                        .body(dto)
                        .retrieve()
                        .body(VideoResponseDto.class))
                .isInstanceOf(RestClientResponseException.class)
                .hasFieldOrPropertyWithValue("statusCode", org.springframework.http.HttpStatus.BAD_REQUEST);
    }

    @Test
    void getVideoById_shouldReturn200WhenFound() {
        VideoRequestDto createDto = VideoRequestDto.builder()
                .title("Video for GET")
                .url("https://example.com/get-video.mp4")
                .durationSeconds(300)
                .build();

        VideoResponseDto created = restClient.post()
                .uri("/api/videos")
                .body(createDto)
                .retrieve()
                .body(VideoResponseDto.class);

        Long videoId = created.getId();

        VideoResponseDto video = restClient.get()
                .uri("/api/videos/{id}", videoId)
                .retrieve()
                .body(VideoResponseDto.class);

        assertThat(video).isNotNull();
        assertThat(video.getTitle()).isEqualTo("Video for GET");
        assertThat(video.getUrl()).isEqualTo("https://example.com/get-video.mp4");
    }

    @Test
    void getVideoById_shouldReturn404WhenNotFound() {
        assertThatThrownBy(() -> restClient.get()
                        .uri("/api/videos/{id}", 999L)
                        .retrieve()
                        .body(VideoResponseDto.class))
                .isInstanceOf(RestClientResponseException.class)
                .hasFieldOrPropertyWithValue("statusCode", org.springframework.http.HttpStatus.NOT_FOUND);
    }

    @Test
    void getAllVideos_shouldReturn200WithPageStructure() {
        for (int i = 0; i < 3; i++) {
            VideoRequestDto dto = VideoRequestDto.builder()
                    .title("Video " + i)
                    .url("https://example.com/video" + i + ".mp4")
                    .durationSeconds(60 + i * 30)
                    .build();
            restClient.post()
                    .uri("/api/videos")
                    .body(dto)
                    .retrieve()
                    .body(VideoResponseDto.class);
        }

        java.util.Map<String, Object> page = restClient.get()
                .uri("/api/videos?page=0&size=10")
                .retrieve()
                .body(new org.springframework.core.ParameterizedTypeReference<java.util.Map<String, Object>>() {});

        assertThat(page).isNotNull();
        @SuppressWarnings("unchecked")
        java.util.List<java.util.Map<String, Object>> content = (java.util.List<java.util.Map<String, Object>>) page.get("content");
        assertThat(content).hasSize(3);
        assertThat(content.get(0).get("title")).isEqualTo("Video 0");
    }
}

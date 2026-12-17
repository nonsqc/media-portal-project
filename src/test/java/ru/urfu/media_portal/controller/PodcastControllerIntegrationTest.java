package ru.urfu.media_portal.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.urfu.media_portal.TestcontainersConfiguration;
import ru.urfu.media_portal.dto.EpisodeRequestDto;
import ru.urfu.media_portal.dto.EpisodeResponseDto;
import ru.urfu.media_portal.dto.PodcastRequestDto;
import ru.urfu.media_portal.dto.PodcastResponseDto;
import ru.urfu.media_portal.repository.PodcastRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@org.springframework.context.annotation.Import(TestcontainersConfiguration.class)
class PodcastControllerIntegrationTest {

    @Autowired private PodcastRepository podcastRepository;
    @LocalServerPort private int port;
    private RestClient client;

    @BeforeEach
    void setUp() {
        client = RestClient.builder().baseUrl("http://localhost:" + port)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE).build();
        podcastRepository.deleteAll();
    }

    @Test
    void addEpisode_shouldPersistPodcastForeignKeyAndReturnEpisode() {
        PodcastResponseDto podcast = client.post().uri("/api/podcasts")
                .body(PodcastRequestDto.builder().title("Engineering Talks").build())
                .retrieve().body(PodcastResponseDto.class);

        PodcastResponseDto afterAdd = client.post().uri("/api/podcasts/{id}/episodes", podcast.getId())
                .body(EpisodeRequestDto.builder().number(1).title("Intro")
                        .audioUrl("https://example.org/intro.mp3").durationSeconds(300).build())
                .retrieve().body(PodcastResponseDto.class);

        List<EpisodeResponseDto> episodes = client.get()
                .uri("/api/podcasts/{id}/episodes", podcast.getId())
                .retrieve().body(new ParameterizedTypeReference<>() {});

        assertThat(afterAdd.getEpisodes()).hasSize(1);
        assertThat(episodes).hasSize(1);
        assertThat(episodes.get(0).getNumber()).isEqualTo(1);
        assertThat(episodes.get(0).getTitle()).isEqualTo("Intro");
    }

    @Test
    void addEpisode_shouldReturn400WhenDurationIsMissing() {
        PodcastResponseDto podcast = client.post().uri("/api/podcasts")
                .body(PodcastRequestDto.builder().title("Validation podcast").build())
                .retrieve().body(PodcastResponseDto.class);

        assertThatThrownBy(() -> client.post().uri("/api/podcasts/{id}/episodes", podcast.getId())
                .body(EpisodeRequestDto.builder().number(1).title("No duration")
                        .audioUrl("https://example.org/no-duration.mp3").build())
                .retrieve().toBodilessEntity())
                .isInstanceOf(RestClientResponseException.class)
                .satisfies(ex -> assertThat(((RestClientResponseException) ex).getStatusCode().value())
                        .isEqualTo(400));
    }

    @Test
    void deletePodcast_shouldCascadeDeleteEpisodes() {
        PodcastResponseDto podcast = client.post().uri("/api/podcasts")
                .body(PodcastRequestDto.builder().title("Podcast to delete").build())
                .retrieve().body(PodcastResponseDto.class);
        client.post().uri("/api/podcasts/{id}/episodes", podcast.getId())
                .body(EpisodeRequestDto.builder().number(1).title("Episode")
                        .audioUrl("https://example.org/e.mp3").durationSeconds(120).build())
                .retrieve().toBodilessEntity();

        client.delete().uri("/api/podcasts/{id}", podcast.getId()).retrieve().toBodilessEntity();

        assertThat(podcastRepository.findById(podcast.getId())).isEmpty();
    }
}

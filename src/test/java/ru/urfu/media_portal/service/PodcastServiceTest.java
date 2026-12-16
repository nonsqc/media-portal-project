package ru.urfu.media_portal.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.urfu.media_portal.dto.EpisodeRequestDto;
import ru.urfu.media_portal.dto.PodcastRequestDto;
import ru.urfu.media_portal.dto.PodcastResponseDto;
import ru.urfu.media_portal.entity.Episode;
import ru.urfu.media_portal.entity.Podcast;
import ru.urfu.media_portal.exception.ResourceNotFoundException;
import ru.urfu.media_portal.mapper.EpisodeMapper;
import ru.urfu.media_portal.mapper.PodcastMapper;
import ru.urfu.media_portal.repository.PodcastRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Модульные тесты для {@link PodcastService}.
 */
@ExtendWith(MockitoExtension.class)
class PodcastServiceTest {

    @Mock
    private PodcastRepository podcastRepository;

    @Mock
    private PodcastMapper podcastMapper;

    @Mock
    private EpisodeMapper episodeMapper;

    @InjectMocks
    private PodcastService podcastService;

    private static final Long PODCAST_ID = 1L;
    private static final Long EPISODE_ID = 1L;

    private PodcastRequestDto createRequestDto() {
        return PodcastRequestDto.builder()
                .title("Test Podcast")
                .build();
    }

    private Podcast createPodcast() {
        return Podcast.builder()
                .id(PODCAST_ID)
                .title("Test Podcast")
                .episodes(new ArrayList<>())
                .build();
    }

    private PodcastResponseDto createResponseDto() {
        return PodcastResponseDto.builder()
                .id(PODCAST_ID)
                .title("Test Podcast")
                .episodes(new ArrayList<>())
                .build();
    }

    @Test
    void create_shouldReturnResponseDto() {
        PodcastRequestDto dto = createRequestDto();
        Podcast podcast = createPodcast();
        PodcastResponseDto response = createResponseDto();

        when(podcastMapper.toEntity(dto)).thenReturn(podcast);
        when(podcastRepository.save(podcast)).thenReturn(podcast);
        when(podcastMapper.toDto(podcast)).thenReturn(response);

        PodcastResponseDto result = podcastService.create(dto);

        assertNotNull(result);
        assertEquals(PODCAST_ID, result.getId());
        verify(podcastRepository).save(podcast);
    }

    @Test
    void getById_shouldReturnResponseDto() {
        Podcast podcast = createPodcast();
        PodcastResponseDto response = createResponseDto();

        when(podcastRepository.findWithEpisodesById(PODCAST_ID)).thenReturn(Optional.of(podcast));
        when(podcastMapper.toDto(podcast)).thenReturn(response);

        PodcastResponseDto result = podcastService.getById(PODCAST_ID);

        assertNotNull(result);
        assertEquals(PODCAST_ID, result.getId());
    }

    @Test
    void getById_shouldThrowExceptionWhenNotFound() {
        when(podcastRepository.findWithEpisodesById(PODCAST_ID)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> podcastService.getById(PODCAST_ID)
        );

        assertEquals("Podcast not found with id: " + PODCAST_ID, exception.getMessage());
    }

    @Test
    void update_shouldReturnResponseDto() {
        PodcastRequestDto dto = createRequestDto();
        Podcast podcast = createPodcast();
        PodcastResponseDto response = createResponseDto();

        when(podcastRepository.findById(PODCAST_ID)).thenReturn(Optional.of(podcast));
        when(podcastRepository.save(podcast)).thenReturn(podcast);
        when(podcastMapper.toDto(podcast)).thenReturn(response);

        PodcastResponseDto result = podcastService.update(PODCAST_ID, dto);

        assertNotNull(result);
        assertEquals(PODCAST_ID, result.getId());
        verify(podcastMapper).updateEntityFromDto(dto, podcast);
    }

    @Test
    void update_shouldThrowExceptionWhenNotFound() {
        PodcastRequestDto dto = createRequestDto();

        when(podcastRepository.findById(PODCAST_ID)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> podcastService.update(PODCAST_ID, dto)
        );

        assertEquals("Podcast not found with id: " + PODCAST_ID, exception.getMessage());
    }

    @Test
    void delete_shouldDeleteSuccessfully() {
        when(podcastRepository.existsById(PODCAST_ID)).thenReturn(true);

        podcastService.delete(PODCAST_ID);

        verify(podcastRepository).deleteById(PODCAST_ID);
    }

    @Test
    void delete_shouldThrowExceptionWhenNotFound() {
        when(podcastRepository.existsById(PODCAST_ID)).thenReturn(false);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> podcastService.delete(PODCAST_ID)
        );

        assertEquals("Podcast not found with id: " + PODCAST_ID, exception.getMessage());
    }

    @Test
    void addEpisode_shouldReturnUpdatedPodcast() {
        Podcast podcast = createPodcast();
        Episode episode = Episode.builder()
                .id(EPISODE_ID)
                .number(1)
                .title("Episode 1")
                .audioUrl("https://example.com/audio.mp3")
                .duration(300)
                .build();
        PodcastResponseDto response = PodcastResponseDto.builder()
                .id(PODCAST_ID)
                .title("Test Podcast")
                .episodes(List.of())
                .build();

        when(podcastRepository.findWithEpisodesById(PODCAST_ID)).thenReturn(Optional.of(podcast));
        when(episodeMapper.toEntity(any(EpisodeRequestDto.class))).thenReturn(episode);
        when(podcastRepository.save(podcast)).thenReturn(podcast);
        when(podcastMapper.toDto(podcast)).thenReturn(response);

        EpisodeRequestDto dto = EpisodeRequestDto.builder()
                .number(1)
                .title("Episode 1")
                .audioUrl("https://example.com/audio.mp3")
                .durationSeconds(300)
                .build();

        PodcastResponseDto result = podcastService.addEpisode(PODCAST_ID, dto);

        assertNotNull(result);
        assertEquals(1, podcast.getEpisodes().size());
        verify(podcastRepository).save(podcast);
    }

    @Test
    void addEpisode_shouldThrowExceptionWhenPodcastNotFound() {
        when(podcastRepository.findWithEpisodesById(PODCAST_ID)).thenReturn(Optional.empty());

        EpisodeRequestDto dto = EpisodeRequestDto.builder()
                .number(1)
                .title("Episode 1")
                .audioUrl("https://example.com/audio.mp3")
                .durationSeconds(300)
                .build();

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> podcastService.addEpisode(PODCAST_ID, dto)
        );

        assertEquals("Podcast not found with id: " + PODCAST_ID, exception.getMessage());
    }

    @Test
    void deleteEpisode_shouldRemoveEpisodeSuccessfully() {
        Episode episode = Episode.builder()
                .id(EPISODE_ID)
                .number(1)
                .title("Episode 1")
                .audioUrl("https://example.com/audio.mp3")
                .build();
        Podcast podcast = Podcast.builder()
                .id(PODCAST_ID)
                .title("Test Podcast")
                .episodes(new ArrayList<>(List.of(episode)))
                .build();
        PodcastResponseDto response = PodcastResponseDto.builder()
                .id(PODCAST_ID)
                .title("Test Podcast")
                .episodes(new ArrayList<>())
                .build();

        when(podcastRepository.findWithEpisodesById(PODCAST_ID)).thenReturn(Optional.of(podcast));
        when(podcastRepository.save(podcast)).thenReturn(podcast);
        when(podcastMapper.toDto(podcast)).thenReturn(response);

        PodcastResponseDto result = podcastService.deleteEpisode(PODCAST_ID, EPISODE_ID);

        assertNotNull(result);
        assertEquals(0, podcast.getEpisodes().size());
        verify(podcastRepository).save(podcast);
    }

    @Test
    void deleteEpisode_shouldThrowExceptionWhenPodcastNotFound() {
        when(podcastRepository.findWithEpisodesById(PODCAST_ID)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> podcastService.deleteEpisode(PODCAST_ID, EPISODE_ID)
        );

        assertEquals("Podcast not found with id: " + PODCAST_ID, exception.getMessage());
    }
}

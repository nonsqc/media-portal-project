package ru.urfu.media_portal.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.urfu.media_portal.dto.VideoRequestDto;
import ru.urfu.media_portal.dto.VideoResponseDto;
import ru.urfu.media_portal.entity.Video;
import ru.urfu.media_portal.exception.ResourceNotFoundException;
import ru.urfu.media_portal.mapper.VideoMapper;
import ru.urfu.media_portal.repository.VideoRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Модульные тесты для {@link VideoService}.
 */
@ExtendWith(MockitoExtension.class)
class VideoServiceTest {

    @Mock
    private VideoRepository videoRepository;

    @Mock
    private VideoMapper videoMapper;

    @InjectMocks
    private VideoService videoService;

    private static final Long VIDEO_ID = 1L;

    private VideoRequestDto createRequestDto() {
        return VideoRequestDto.builder()
                .title("Test Video")
                .url("https://example.com/video.mp4")
                .durationSeconds(120)
                .build();
    }

    private Video createVideo() {
        return Video.builder()
                .id(VIDEO_ID)
                .title("Test Video")
                .url("https://example.com/video.mp4")
                .duration(120)
                .build();
    }

    private VideoResponseDto createResponseDto() {
        return VideoResponseDto.builder()
                .id(VIDEO_ID)
                .title("Test Video")
                .url("https://example.com/video.mp4")
                .durationSeconds(120)
                .build();
    }

    @Test
    void create_shouldReturnResponseDto() {
        VideoRequestDto dto = createRequestDto();
        Video video = createVideo();
        VideoResponseDto response = createResponseDto();

        when(videoMapper.toEntity(dto)).thenReturn(video);
        when(videoRepository.save(video)).thenReturn(video);
        when(videoMapper.toDto(video)).thenReturn(response);

        VideoResponseDto result = videoService.create(dto);

        assertNotNull(result);
        assertEquals(VIDEO_ID, result.getId());
        verify(videoRepository).save(video);
    }

    @Test
    void getById_shouldReturnResponseDto() {
        Video video = createVideo();
        VideoResponseDto response = createResponseDto();

        when(videoRepository.findById(VIDEO_ID)).thenReturn(Optional.of(video));
        when(videoMapper.toDto(video)).thenReturn(response);

        VideoResponseDto result = videoService.getById(VIDEO_ID);

        assertNotNull(result);
        assertEquals(VIDEO_ID, result.getId());
    }

    @Test
    void getById_shouldThrowExceptionWhenNotFound() {
        when(videoRepository.findById(VIDEO_ID)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> videoService.getById(VIDEO_ID)
        );

        assertEquals("Video not found with id: " + VIDEO_ID, exception.getMessage());
        verify(videoMapper, never()).toDto(any());
    }

    @Test
    void update_shouldReturnResponseDto() {
        VideoRequestDto dto = createRequestDto();
        Video video = createVideo();
        VideoResponseDto response = createResponseDto();

        when(videoRepository.findById(VIDEO_ID)).thenReturn(Optional.of(video));
        when(videoRepository.save(video)).thenReturn(video);
        when(videoMapper.toDto(video)).thenReturn(response);

        VideoResponseDto result = videoService.update(VIDEO_ID, dto);

        assertNotNull(result);
        assertEquals(VIDEO_ID, result.getId());
        verify(videoMapper).updateEntityFromDto(dto, video);
    }

    @Test
    void update_shouldThrowExceptionWhenNotFound() {
        VideoRequestDto dto = createRequestDto();

        when(videoRepository.findById(VIDEO_ID)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> videoService.update(VIDEO_ID, dto)
        );

        assertEquals("Video not found with id: " + VIDEO_ID, exception.getMessage());
    }

    @Test
    void delete_shouldDeleteSuccessfully() {
        when(videoRepository.existsById(VIDEO_ID)).thenReturn(true);

        videoService.delete(VIDEO_ID);

        verify(videoRepository).deleteById(VIDEO_ID);
    }

    @Test
    void delete_shouldThrowExceptionWhenNotFound() {
        when(videoRepository.existsById(VIDEO_ID)).thenReturn(false);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> videoService.delete(VIDEO_ID)
        );

        assertEquals("Video not found with id: " + VIDEO_ID, exception.getMessage());
    }
}

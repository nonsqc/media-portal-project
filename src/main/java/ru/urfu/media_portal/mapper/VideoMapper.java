package ru.urfu.media_portal.mapper;

import org.springframework.stereotype.Component;
import ru.urfu.media_portal.dto.VideoRequestDto;
import ru.urfu.media_portal.dto.VideoResponseDto;
import ru.urfu.media_portal.entity.Video;

/**
 * Маппер для преобразования между Video и DTO.
 */
@Component
public class VideoMapper {

    /**
     * Преобразует VideoRequestDto в сущность Video.
     */
    public Video toEntity(VideoRequestDto dto) {
        return Video.builder()
                .title(dto.getTitle())
                .url(dto.getUrl())
                .duration(dto.getDurationSeconds())
                .build();
    }

    /**
     * Преобразует сущность Video в VideoResponseDto.
     */
    public VideoResponseDto toDto(Video video) {
        return VideoResponseDto.builder()
                .id(video.getId())
                .title(video.getTitle())
                .url(video.getUrl())
                .durationSeconds(video.getDuration())
                .build();
    }

    /**
     * Обновляет поля сущности Video данными из VideoRequestDto.
     */
    public void updateEntityFromDto(VideoRequestDto dto, Video video) {
        video.setTitle(dto.getTitle());
        video.setUrl(dto.getUrl());
        video.setDuration(dto.getDurationSeconds());
    }
}

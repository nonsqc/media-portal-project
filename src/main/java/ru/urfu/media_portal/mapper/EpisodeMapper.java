package ru.urfu.media_portal.mapper;

import org.springframework.stereotype.Component;
import ru.urfu.media_portal.dto.EpisodeRequestDto;
import ru.urfu.media_portal.dto.EpisodeResponseDto;
import ru.urfu.media_portal.entity.Episode;

/**
 * Маппер для преобразования между Episode и DTO.
 */
@Component
public class EpisodeMapper {

    /**
     * Преобразует EpisodeRequestDto в сущность Episode.
     */
    public Episode toEntity(EpisodeRequestDto dto) {
        return Episode.builder()
                .number(dto.getNumber())
                .title(dto.getTitle())
                .audioUrl(dto.getAudioUrl())
                .duration(dto.getDurationSeconds())
                .build();
    }

    /**
     * Преобразует сущность Episode в EpisodeResponseDto.
     */
    public EpisodeResponseDto toDto(Episode episode) {
        return EpisodeResponseDto.builder()
                .id(episode.getId())
                .number(episode.getNumber())
                .title(episode.getTitle())
                .audioUrl(episode.getAudioUrl())
                .durationSeconds(episode.getDuration())
                .build();
    }

    /**
     * Обновляет поля сущности Episode данными из EpisodeRequestDto.
     */
    public void updateEntityFromDto(EpisodeRequestDto dto, Episode episode) {
        episode.setNumber(dto.getNumber());
        episode.setTitle(dto.getTitle());
        episode.setAudioUrl(dto.getAudioUrl());
        episode.setDuration(dto.getDurationSeconds());
    }
}

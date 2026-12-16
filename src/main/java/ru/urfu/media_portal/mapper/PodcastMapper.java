package ru.urfu.media_portal.mapper;

import org.springframework.stereotype.Component;
import ru.urfu.media_portal.dto.PodcastRequestDto;
import ru.urfu.media_portal.dto.PodcastResponseDto;
import ru.urfu.media_portal.entity.Podcast;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Маппер для преобразования между Podcast и DTO.
 */
@Component
public class PodcastMapper {

    private final EpisodeMapper episodeMapper;

    public PodcastMapper(EpisodeMapper episodeMapper) {
        this.episodeMapper = episodeMapper;
    }

    /**
     * Преобразует PodcastRequestDto в сущность Podcast.
     */
    public Podcast toEntity(PodcastRequestDto dto) {
        return Podcast.builder()
                .title(dto.getTitle())
                .build();
    }

    /**
     * Преобразует сущность Podcast в PodcastResponseDto.
     */
    public PodcastResponseDto toDto(Podcast podcast) {
        List<ru.urfu.media_portal.dto.EpisodeResponseDto> episodeDtos = podcast.getEpisodes().stream()
                .map(episodeMapper::toDto)
                .collect(Collectors.toList());

        return PodcastResponseDto.builder()
                .id(podcast.getId())
                .title(podcast.getTitle())
                .episodes(episodeDtos)
                .build();
    }

    /**
     * Обновляет поля сущности Podcast данными из PodcastRequestDto.
     */
    public void updateEntityFromDto(PodcastRequestDto dto, Podcast podcast) {
        podcast.setTitle(dto.getTitle());
    }
}

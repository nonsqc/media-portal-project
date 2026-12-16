package ru.urfu.media_portal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO для ответа с данными подкаста.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PodcastResponseDto {

    private Long id;
    private String title;
    private List<EpisodeResponseDto> episodes;
}

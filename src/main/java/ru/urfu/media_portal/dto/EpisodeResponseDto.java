package ru.urfu.media_portal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для ответа с данными эпизода.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EpisodeResponseDto {

    private Long id;
    private Integer number;
    private String title;
    private String audioUrl;
    private Integer durationSeconds;
}

package ru.urfu.media_portal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для ответа с данными видео.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VideoResponseDto {

    private Long id;
    private String title;
    private String url;
    private Integer durationSeconds;
}

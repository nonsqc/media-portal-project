package ru.urfu.media_portal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для создания и обновления видео.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VideoRequestDto {

    @NotBlank(message = "Title must not be blank")
    private String title;

    @NotBlank(message = "URL must not be blank")
    private String url;

    @Positive(message = "Duration must be a positive number")
    private Integer durationSeconds;
}

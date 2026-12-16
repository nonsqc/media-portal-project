package ru.urfu.media_portal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для создания и обновления эпизода подкаста.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EpisodeRequestDto {

    @NotNull(message = "Episode number must not be null")
    @Positive(message = "Episode number must be positive")
    private Integer number;

    @NotBlank(message = "Title must not be blank")
    private String title;

    @NotBlank(message = "Audio URL must not be blank")
    private String audioUrl;

    @Positive(message = "Duration must be a positive number")
    private Integer durationSeconds;
}

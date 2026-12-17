package ru.urfu.media_portal.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EpisodeRequestDto {

    @NotNull(message = "Episode number must not be null")
    @Positive(message = "Episode number must be positive")
    private Integer number;

    @NotBlank(message = "Title must not be blank")
    @Size(max = 255)
    private String title;

    @NotBlank(message = "Audio URL must not be blank")
    @Size(max = 512)
    @Pattern(regexp = "https?://.+", message = "Audio URL must be an absolute HTTP(S) URL")
    private String audioUrl;

    @NotNull(message = "Duration must not be null")
    @Positive(message = "Duration must be a positive number")
    private Integer durationSeconds;
}

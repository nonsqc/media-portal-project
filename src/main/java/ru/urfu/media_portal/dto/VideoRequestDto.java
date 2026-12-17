package ru.urfu.media_portal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VideoRequestDto {

    @NotBlank(message = "Title must not be blank")
    @Size(max = 255)
    private String title;

    @NotBlank(message = "URL must not be blank")
    @Size(max = 512)
    @Pattern(regexp = "https?://.+", message = "URL must be an absolute HTTP(S) URL")
    private String url;

    @NotNull(message = "Duration must not be null")
    @Positive(message = "Duration must be a positive number")
    private Integer durationSeconds;
}

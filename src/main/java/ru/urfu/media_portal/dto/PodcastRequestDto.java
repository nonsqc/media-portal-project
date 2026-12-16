package ru.urfu.media_portal.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO для создания и обновления подкаста.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PodcastRequestDto {

    @NotBlank(message = "Title must not be blank")
    private String title;
}

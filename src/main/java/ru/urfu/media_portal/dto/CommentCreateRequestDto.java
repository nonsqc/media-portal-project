package ru.urfu.media_portal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;
import ru.urfu.media_portal.document.ContentType;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentCreateRequestDto {
    @NotNull
    @Positive
    private Long contentId;

    @NotNull
    private ContentType contentType;

    @NotBlank
    @Size(max = 255)
    private String author;

    @NotBlank
    @Size(max = 10_000)
    private String text;

    private Map<String, Object> metadata;
}

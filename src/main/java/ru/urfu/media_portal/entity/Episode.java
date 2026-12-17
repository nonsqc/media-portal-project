package ru.urfu.media_portal.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "episodes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Episode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "episode_number", nullable = false)
    private Integer number;

    @Column(nullable = false)
    private String title;

    @Column(name = "audio_url", nullable = false, length = 512)
    private String audioUrl;

    @Column(name = "duration_seconds", nullable = false)
    private Integer duration;

    // This is the owning side of the relationship and writes episodes.podcast_id.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "podcast_id", nullable = false)
    private Podcast podcast;
}

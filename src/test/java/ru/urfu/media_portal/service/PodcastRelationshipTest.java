package ru.urfu.media_portal.service;

import org.junit.jupiter.api.Test;
import ru.urfu.media_portal.entity.Episode;
import ru.urfu.media_portal.entity.Podcast;

import static org.assertj.core.api.Assertions.assertThat;

class PodcastRelationshipTest {

    @Test
    void addEpisode_shouldSetOwningSideAndUpdateCollection() {
        Podcast podcast = Podcast.builder().id(15L).title("Test").build();
        Episode episode = Episode.builder().number(1).title("First")
                .audioUrl("https://example.org/first.mp3").duration(100).build();

        podcast.addEpisode(episode);

        assertThat(podcast.getEpisodes()).containsExactly(episode);
        assertThat(episode.getPodcast()).isSameAs(podcast);
    }

    @Test
    void removeEpisode_shouldRemoveFromCollectionAndClearOwningSide() {
        Podcast podcast = Podcast.builder().id(15L).title("Test").build();
        Episode episode = Episode.builder().number(1).title("First").build();
        podcast.addEpisode(episode);

        podcast.removeEpisode(episode);

        assertThat(podcast.getEpisodes()).doesNotContain(episode);
        assertThat(episode.getPodcast()).isNull();
    }
}

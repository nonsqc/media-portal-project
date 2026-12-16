package ru.urfu.media_portal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.urfu.media_portal.entity.Podcast;

import java.util.Optional;

/**
 * Репозиторий для работы сущности Podcast с поддержкой загрузки эпизодов.
 */
public interface PodcastRepository extends JpaRepository<Podcast, Long> {

    /**
     * Загружает подкаст с эпизодами в одном запросе.
     */
    @Query("SELECT DISTINCT p FROM Podcast p LEFT JOIN FETCH p.episodes WHERE p.id = :id")
    Optional<Podcast> findWithEpisodesById(Long id);
}

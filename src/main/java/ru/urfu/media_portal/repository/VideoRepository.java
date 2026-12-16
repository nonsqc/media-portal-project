package ru.urfu.media_portal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.urfu.media_portal.entity.Video;

/**
 * Репозиторий для работы сущности Video.
 */
public interface VideoRepository extends JpaRepository<Video, Long> {
}

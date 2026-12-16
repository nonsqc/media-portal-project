package ru.urfu.media_portal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.urfu.media_portal.entity.Article;

/**
 * Репозиторий для работы сущности Article.
 */
public interface ArticleRepository extends JpaRepository<Article, Long> {
}

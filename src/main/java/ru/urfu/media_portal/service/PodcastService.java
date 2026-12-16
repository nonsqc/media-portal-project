package ru.urfu.media_portal.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.urfu.media_portal.dto.EpisodeRequestDto;
import ru.urfu.media_portal.dto.PodcastRequestDto;
import ru.urfu.media_portal.dto.PodcastResponseDto;
import ru.urfu.media_portal.entity.Episode;
import ru.urfu.media_portal.entity.Podcast;
import ru.urfu.media_portal.exception.ResourceNotFoundException;
import ru.urfu.media_portal.mapper.EpisodeMapper;
import ru.urfu.media_portal.mapper.PodcastMapper;
import ru.urfu.media_portal.repository.PodcastRepository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Сервис для управления подкастами и их эпизодами.
 */
@Service
@RequiredArgsConstructor
public class PodcastService {

    private final PodcastRepository podcastRepository;
    private final PodcastMapper podcastMapper;
    private final EpisodeMapper episodeMapper;

    /**
     * Создаёт новый подкаст.
     */
    @Transactional
    public PodcastResponseDto create(PodcastRequestDto dto) {
        Podcast podcast = podcastMapper.toEntity(dto);
        podcast = podcastRepository.save(podcast);
        return podcastMapper.toDto(podcast);
    }

    /**
     * Возвращает подкаст по идентификатору вместе с эпизодами.
     *
     * @throws ResourceNotFoundException если подкаст не найден
     */
    @Transactional(readOnly = true)
    public PodcastResponseDto getById(Long id) {
        Podcast podcast = podcastRepository.findWithEpisodesById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Podcast not found with id: " + id));
        return podcastMapper.toDto(podcast);
    }

    /**
     * Возвращает страницу подкастов.
     */
    @Transactional(readOnly = true)
    public Page<PodcastResponseDto> getAll(Pageable pageable) {
        return podcastRepository.findAll(pageable).map(podcastMapper::toDto);
    }

    /**
     * Обновляет существующий подкаст.
     *
     * @throws ResourceNotFoundException если подкаст не найден
     */
    @Transactional
    public PodcastResponseDto update(Long id, PodcastRequestDto dto) {
        Podcast podcast = podcastRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Podcast not found with id: " + id));
        podcastMapper.updateEntityFromDto(dto, podcast);
        podcast = podcastRepository.save(podcast);
        return podcastMapper.toDto(podcast);
    }

    /**
     * Удаляет подкаст по идентификатору.
     *
     * @throws ResourceNotFoundException если подкаст не найден
     */
    @Transactional
    public void delete(Long id) {
        if (!podcastRepository.existsById(id)) {
            throw new ResourceNotFoundException("Podcast not found with id: " + id);
        }
        podcastRepository.deleteById(id);
    }

    /**
     * Добавляет эпизод к подкасту.
     *
     * @throws ResourceNotFoundException если подкаст не найден
     */
    @Transactional
    public PodcastResponseDto addEpisode(Long podcastId, EpisodeRequestDto dto) {
        Podcast podcast = podcastRepository.findWithEpisodesById(podcastId)
                .orElseThrow(() -> new ResourceNotFoundException("Podcast not found with id: " + podcastId));

        Episode episode = episodeMapper.toEntity(dto);
        podcast.addEpisode(episode);

        podcast = podcastRepository.save(podcast);
        return podcastMapper.toDto(podcast);
    }

    /**
     * Возвращает список эпизодов подкаста.
     *
     * @throws ResourceNotFoundException если подкаст не найден
     */
    @Transactional(readOnly = true)
    public List<ru.urfu.media_portal.dto.EpisodeResponseDto> getEpisodes(Long podcastId) {
        Podcast podcast = podcastRepository.findWithEpisodesById(podcastId)
                .orElseThrow(() -> new ResourceNotFoundException("Podcast not found with id: " + podcastId));

        return podcast.getEpisodes().stream()
                .map(episodeMapper::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Обновляет эпизод подкаста.
     *
     * @throws ResourceNotFoundException если подкаст или эпизод не найден
     */
    @Transactional
    public PodcastResponseDto updateEpisode(Long podcastId, Long episodeId, EpisodeRequestDto dto) {
        Podcast podcast = podcastRepository.findWithEpisodesById(podcastId)
                .orElseThrow(() -> new ResourceNotFoundException("Podcast not found with id: " + podcastId));

        Episode episode = podcast.getEpisodes().stream()
                .filter(e -> e.getId().equals(episodeId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Episode not found with id: " + episodeId));

        episodeMapper.updateEntityFromDto(dto, episode);
        podcast = podcastRepository.save(podcast);
        return podcastMapper.toDto(podcast);
    }

    /**
     * Удаляет эпизод из подкаста.
     *
     * @throws ResourceNotFoundException если подкаст или эпизод не найден
     */
    @Transactional
    public PodcastResponseDto deleteEpisode(Long podcastId, Long episodeId) {
        Podcast podcast = podcastRepository.findWithEpisodesById(podcastId)
                .orElseThrow(() -> new ResourceNotFoundException("Podcast not found with id: " + podcastId));

        Episode episode = podcast.getEpisodes().stream()
                .filter(e -> e.getId().equals(episodeId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Episode not found with id: " + episodeId));

        podcast.removeEpisode(episode);
        podcast = podcastRepository.save(podcast);
        return podcastMapper.toDto(podcast);
    }
}

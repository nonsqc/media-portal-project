package ru.urfu.media_portal.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.urfu.media_portal.dto.VideoRequestDto;
import ru.urfu.media_portal.dto.VideoResponseDto;
import ru.urfu.media_portal.entity.Video;
import ru.urfu.media_portal.exception.ResourceNotFoundException;
import ru.urfu.media_portal.mapper.VideoMapper;
import ru.urfu.media_portal.repository.VideoRepository;

/**
 * Сервис для управления видео.
 */
@Service
@RequiredArgsConstructor
public class VideoService {

    private final VideoRepository videoRepository;
    private final VideoMapper videoMapper;

    /**
     * Создаёт новое видео.
     */
    @Transactional
    public VideoResponseDto create(VideoRequestDto dto) {
        Video video = videoMapper.toEntity(dto);
        video = videoRepository.save(video);
        return videoMapper.toDto(video);
    }

    /**
     * Возвращает видео по идентификатору.
     *
     * @throws ResourceNotFoundException если видео не найдено
     */
    @Transactional(readOnly = true)
    public VideoResponseDto getById(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));
        return videoMapper.toDto(video);
    }

    /**
     * Возвращает страницу видео.
     */
    @Transactional(readOnly = true)
    public Page<VideoResponseDto> getAll(Pageable pageable) {
        return videoRepository.findAll(pageable).map(videoMapper::toDto);
    }

    /**
     * Обновляет существующее видео.
     *
     * @throws ResourceNotFoundException если видео не найдено
     */
    @Transactional
    public VideoResponseDto update(Long id, VideoRequestDto dto) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));
        videoMapper.updateEntityFromDto(dto, video);
        video = videoRepository.save(video);
        return videoMapper.toDto(video);
    }

    /**
     * Удаляет видео по идентификатору.
     *
     * @throws ResourceNotFoundException если видео не найдено
     */
    @Transactional
    public void delete(Long id) {
        if (!videoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Video not found with id: " + id);
        }
        videoRepository.deleteById(id);
    }
}

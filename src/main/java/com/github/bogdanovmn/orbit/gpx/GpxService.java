package com.github.bogdanovmn.orbit.gpx;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class GpxService {

    private static final int MAX_MAP_POINTS = 150;

    private final GpxRepository gpxRepository;

    @Transactional(readOnly = true)
    @Cacheable(value = "gpxFiles", key = "#userId")
    public List<GpxBrief> list(UUID userId) {
        return gpxRepository.listByUser(userId);
    }

    @Transactional
    @CacheEvict(value = "gpxFiles", key = "#userId")
    public GpxBrief upload(MultipartFile file, UUID userId) {
        byte[] content = readBytes(file);
        Track track = new GpxParser().parse(content);
        TrackMetrics metrics = new TrackAnalyzer().analyze(track);
        List<MapPoint> mapPoints = new TrackSimplifier().simplify(track.getPoints(), MAX_MAP_POINTS);
        String trackName = Optional.ofNullable(track.getName())
            .orElseGet(() -> baseName(file.getOriginalFilename()));

        UUID id = gpxRepository.create(
            userId,
            file.getOriginalFilename(),
            trackName,
            content,
            metrics,
            mapPoints
        );

        return GpxBrief.builder()
            .id(id)
            .fileName(file.getOriginalFilename())
            .trackName(trackName)
            .startTime(metrics.getStartTime())
            .distanceM(metrics.getDistanceM())
            .durationSec(metrics.getDurationSec())
            .createdAt(Instant.now())
            .build();
    }

    @Transactional(readOnly = true)
    public GpxDetail get(UUID id, Transport transport, UUID userId) {
        Gpx gpx = requireOwned(id, userId);
        return GpxDetail.builder()
            .id(gpx.getId())
            .fileName(gpx.getFileName())
            .trackName(gpx.getTrackName())
            .startTime(gpx.getStartTime())
            .distanceM(gpx.getDistanceM())
            .ascentM(gpx.getAscentM())
            .descentM(gpx.getDescentM())
            .durationSec(gpx.getDurationSec())
            .pointsCount(gpx.getPointsCount())
            .yandexMapUrl(new YandexMapLink(gpx.getMapPoints(), transport).url())
            .createdAt(gpx.getCreatedAt())
            .build();
    }

    @Transactional
    @CacheEvict(value = "gpxFiles", key = "#userId")
    public void delete(UUID id, UUID userId) {
        requireOwned(id, userId);
        gpxRepository.delete(id, userId);
    }

    private Gpx requireOwned(UUID id, UUID userId) {
        return gpxRepository.findById(id, userId)
            .orElseThrow(() -> new NoSuchElementException("Gpx file not found: " + id));
    }

    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private String baseName(String fileName) {
        if (fileName == null) {
            return "gpx";
        }
        int dot = fileName.lastIndexOf('.');
        return dot > 0 ? fileName.substring(0, dot) : fileName;
    }
}
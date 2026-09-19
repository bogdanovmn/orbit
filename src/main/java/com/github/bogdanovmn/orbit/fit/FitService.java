package com.github.bogdanovmn.orbit.fit;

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
import java.util.UUID;

@Service
@RequiredArgsConstructor
class FitService {

    private final FitRepository fitRepository;

    @Transactional(readOnly = true)
    @Cacheable(value = "fitFiles", key = "#userId")
    public List<FitBrief> list(UUID userId) {
        return fitRepository.listByUser(userId);
    }

    @Transactional
    @CacheEvict(value = "fitFiles", key = "#userId")
    public FitBrief upload(MultipartFile file, UUID userId) {
        byte[] content = readBytes(file);
        FitSummary summary = new FitParser().parse(content);

        UUID id = fitRepository.create(userId, file.getOriginalFilename(), content, summary);

        return FitBrief.builder()
            .id(id)
            .fileName(file.getOriginalFilename())
            .sport(summary.getSport())
            .subSport(summary.getSubSport())
            .startTime(summary.getStartTime())
            .distanceM(summary.getDistanceM())
            .totalElapsedSec(summary.getTotalElapsedSec())
            .totalTimerSec(summary.getTotalTimerSec())
            .avgHeartRate(summary.getAvgHeartRate())
            .maxHeartRate(summary.getMaxHeartRate())
            .avgSpeedKmh(summary.getAvgSpeedKmh())
            .createdAt(Instant.now())
            .build();
    }

    @Transactional(readOnly = true)
    public FitDetail get(UUID id, UUID userId) {
        Fit fit = requireOwned(id, userId);
        return FitDetail.builder()
            .id(fit.getId())
            .fileName(fit.getFileName())
            .sport(fit.getSport())
            .subSport(fit.getSubSport())
            .startTime(fit.getStartTime())
            .distanceM(fit.getDistanceM())
            .totalElapsedSec(fit.getTotalElapsedSec())
            .totalTimerSec(fit.getTotalTimerSec())
            .avgHeartRate(fit.getAvgHeartRate())
            .maxHeartRate(fit.getMaxHeartRate())
            .avgSpeedKmh(fit.getAvgSpeedKmh())
            .maxSpeedKmh(fit.getMaxSpeedKmh())
            .totalAscentM(fit.getTotalAscentM())
            .totalDescentM(fit.getTotalDescentM())
            .calories(fit.getCalories())
            .createdAt(fit.getCreatedAt())
            .laps(fit.getLaps())
            .series(fit.getSeries())
            .build();
    }

    @Transactional
    @CacheEvict(value = "fitFiles", key = "#userId")
    public void delete(UUID id, UUID userId) {
        requireOwned(id, userId);
        fitRepository.delete(id, userId);
    }

    private Fit requireOwned(UUID id, UUID userId) {
        return fitRepository.findById(id, userId)
            .orElseThrow(() -> new NoSuchElementException("Fit file not found: " + id));
    }

    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
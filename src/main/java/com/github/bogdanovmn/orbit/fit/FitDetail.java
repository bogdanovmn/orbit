package com.github.bogdanovmn.orbit.fit;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder
class FitDetail {
    UUID id;
    String fileName;
    String sport;
    String subSport;
    Instant startTime;
    Double distanceM;
    Integer totalElapsedSec;
    Integer totalTimerSec;
    Short avgHeartRate;
    Short maxHeartRate;
    Double avgSpeedKmh;
    Double maxSpeedKmh;
    Integer totalAscentM;
    Integer totalDescentM;
    Integer calories;
    Instant createdAt;
    java.util.List<FitLap> laps;
    java.util.List<SeriesPoint> series;
}
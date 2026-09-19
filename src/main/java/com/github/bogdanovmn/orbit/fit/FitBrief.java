package com.github.bogdanovmn.orbit.fit;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder
class FitBrief {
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
    Instant createdAt;
}
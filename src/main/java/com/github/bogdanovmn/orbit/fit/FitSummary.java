package com.github.bogdanovmn.orbit.fit;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;

@Value
@Builder
class FitSummary {
    Instant startTime;
    String sport;
    String subSport;
    Integer totalElapsedSec;
    Integer totalTimerSec;
    Double distanceM;
    Short avgHeartRate;
    Short maxHeartRate;
    Double avgSpeedKmh;
    Double maxSpeedKmh;
    Integer totalAscentM;
    Integer totalDescentM;
    Integer calories;
    List<FitLap> laps;
    List<SeriesPoint> series;
}
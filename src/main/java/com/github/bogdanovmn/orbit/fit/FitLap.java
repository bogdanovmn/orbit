package com.github.bogdanovmn.orbit.fit;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
class FitLap {
    Instant startTime;
    Integer elapsedSec;
    Double distanceM;
    Short avgHeartRate;
    Short maxHeartRate;
    Double avgSpeedKmh;
    Integer calories;
}
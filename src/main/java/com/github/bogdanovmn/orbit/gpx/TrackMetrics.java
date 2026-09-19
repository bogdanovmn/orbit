package com.github.bogdanovmn.orbit.gpx;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
class TrackMetrics {
    Instant startTime;
    Instant endTime;
    double distanceM;
    double ascentM;
    double descentM;
    Integer durationSec;
    int pointsCount;
}
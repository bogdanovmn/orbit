package com.github.bogdanovmn.orbit.gpx;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Value
@Builder
class GpxBrief {
    UUID id;
    String fileName;
    String trackName;
    Instant startTime;
    double distanceM;
    Integer durationSec;
    Instant createdAt;
}
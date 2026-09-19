package com.github.bogdanovmn.orbit.gpx;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder
class GpxDetail {
    UUID id;
    String fileName;
    String trackName;
    Instant startTime;
    double distanceM;
    double ascentM;
    double descentM;
    Integer durationSec;
    int pointsCount;
    String yandexMapUrl;
    Instant createdAt;
}
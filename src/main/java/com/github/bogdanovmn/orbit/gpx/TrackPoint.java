package com.github.bogdanovmn.orbit.gpx;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
class TrackPoint {
    double latitude;
    double longitude;
    Double elevation;
    Instant time;
}
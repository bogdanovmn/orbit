package com.github.bogdanovmn.orbit.gpx;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
class MapPoint {
    double latitude;
    double longitude;
}
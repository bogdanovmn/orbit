package com.github.bogdanovmn.orbit.gpx;

import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
class Track {
    String name;
    List<TrackPoint> points;
}
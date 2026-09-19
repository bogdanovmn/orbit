package com.github.bogdanovmn.orbit.fit;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
class SeriesPoint {
    int seconds;
    Short heartRate;
    Double speedKmh;
    Double altitudeM;
    Short cadence;
}
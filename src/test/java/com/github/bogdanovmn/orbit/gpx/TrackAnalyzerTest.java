package com.github.bogdanovmn.orbit.gpx;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class TrackAnalyzerTest {

    @Test
    void computesDistanceAscentDescentAndDuration() {
        Track track = new Track(
            "track",
            List.of(
                new TrackPoint(55.0, 37.0, 100.0, Instant.parse("2026-01-01T10:00:00Z")),
                new TrackPoint(55.01, 37.0, 200.0, Instant.parse("2026-01-01T10:01:00Z"))
            )
        );

        TrackMetrics metrics = new TrackAnalyzer().analyze(track);

        assertThat(metrics.getDistanceM()).isEqualTo(1111.95, within(5.0));
        assertThat(metrics.getAscentM()).isEqualTo(100.0);
        assertThat(metrics.getDescentM()).isEqualTo(0.0);
        assertThat(metrics.getDurationSec()).isEqualTo(60);
        assertThat(metrics.getStartTime()).isEqualTo(Instant.parse("2026-01-01T10:00:00Z"));
        assertThat(metrics.getEndTime()).isEqualTo(Instant.parse("2026-01-01T10:01:00Z"));
        assertThat(metrics.getPointsCount()).isEqualTo(2);
    }

    @Test
    void countsDescentSeparately() {
        Track track = new Track(
            "track",
            List.of(
                new TrackPoint(55.0, 37.0, 100.0, null),
                new TrackPoint(55.0, 37.001, 150.0, null),
                new TrackPoint(55.0, 37.002, 60.0, null)
            )
        );

        TrackMetrics metrics = new TrackAnalyzer().analyze(track);

        assertThat(metrics.getAscentM()).isEqualTo(50.0);
        assertThat(metrics.getDescentM()).isEqualTo(90.0);
        assertThat(metrics.getDurationSec()).isNull();
    }
}
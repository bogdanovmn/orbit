package com.github.bogdanovmn.orbit.gpx;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TrackSimplifierTest {

    @Test
    void keepsAllPointsWhenAlreadyCompact() {
        List<TrackPoint> source = List.of(
            new TrackPoint(55.0, 37.0, null, null),
            new TrackPoint(55.001, 37.001, null, null)
        );

        List<MapPoint> result = new TrackSimplifier().simplify(source, 150);

        assertThat(result).hasSize(2);
        assertThat(result.get(1).getLatitude()).isEqualTo(55.001);
    }

    @Test
    void reducesLongStraightTrackBelowLimit() {
        List<TrackPoint> source = new ArrayList<>(1000);
        for (int i = 0; i < 1000; i++) {
            source.add(new TrackPoint(55.0 + i * 0.00001, 37.0 + i * 0.00001, null, null));
        }

        List<MapPoint> result = new TrackSimplifier().simplify(source, 150);

        assertThat(result.size()).isLessThanOrEqualTo(150);
        assertThat(result.get(0).getLatitude()).isEqualTo(55.0);
        boolean last =
            Math.abs(result.get(result.size() - 1).getLatitude() - 55.00999) < 0.0000001;
        assertThat(last).isTrue();
    }

    @Test
    void emptyInputProducesEmptyResult() {
        List<MapPoint> result = new TrackSimplifier().simplify(List.of(), 150);
        assertThat(result).isEmpty();
    }
}
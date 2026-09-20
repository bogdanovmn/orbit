package com.github.bogdanovmn.orbit.gpx;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TrackSimplifierTest {

    private static final int MAX_MAP_POINTS = 20;

    @Test
    void keepsAllPointsWhenAlreadyCompact() {
        List<TrackPoint> source = List.of(
            new TrackPoint(55.0, 37.0, null, null),
            new TrackPoint(55.001, 37.001, null, null)
        );

        List<MapPoint> result = new TrackSimplifier().simplify(source, MAX_MAP_POINTS);

        assertThat(result).hasSize(2);
        assertThat(result.get(1).getLatitude()).isEqualTo(55.001);
    }

    @Test
    void reducesLongStraightTrackBelowLimit() {
        List<TrackPoint> source = new ArrayList<>(1000);
        for (int i = 0; i < 1000; i++) {
            source.add(new TrackPoint(55.0 + i * 0.00001, 37.0 + i * 0.00001, null, null));
        }

        List<MapPoint> result = new TrackSimplifier().simplify(source, MAX_MAP_POINTS);

        assertThat(result.size()).isLessThanOrEqualTo(MAX_MAP_POINTS);
        assertThat(result.get(0).getLatitude()).isEqualTo(55.0);
        boolean last =
            Math.abs(result.get(result.size() - 1).getLatitude() - 55.00999) < 0.0000001;
        assertThat(last).isTrue();
    }

    @Test
    void keepsManyPointsOnTrackWithBigTurnsWithinLimit() {
        List<TrackPoint> source = new ArrayList<>(2000);
        double lat = 55.0;
        double lon = 37.0;
        for (int leg = 0; leg < 7; leg++) {
            int steps = 50;
            for (int i = 0; i < steps; i++) {
                boolean goEast = leg % 2 == 0;
                lat += 0.001 * (goEast ? 1 : 0);
                lon += 0.001 * (goEast ? 0 : 1);
                source.add(new TrackPoint(lat, lon, null, null));
            }
        }

        List<MapPoint> result = new TrackSimplifier().simplify(source, MAX_MAP_POINTS);

        assertThat(result.size()).isLessThanOrEqualTo(MAX_MAP_POINTS);
        assertThat(result.size()).isGreaterThan(2);
        assertThat(result.get(0).getLatitude()).isEqualTo(source.get(0).getLatitude());
        assertThat(result.get(0).getLongitude()).isEqualTo(source.get(0).getLongitude());
        assertThat(result.get(result.size() - 1).getLatitude()).isEqualTo(source.get(source.size() - 1).getLatitude());
        assertThat(result.get(result.size() - 1).getLongitude()).isEqualTo(source.get(source.size() - 1).getLongitude());
    }

    @Test
    void emptyInputProducesEmptyResult() {
        List<MapPoint> result = new TrackSimplifier().simplify(List.of(), MAX_MAP_POINTS);
        assertThat(result).isEmpty();
    }
}
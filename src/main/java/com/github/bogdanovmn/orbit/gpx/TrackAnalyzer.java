package com.github.bogdanovmn.orbit.gpx;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

class TrackAnalyzer {

    TrackMetrics analyze(Track track) {
        List<TrackPoint> points = track.getPoints();

        double distanceM = 0;
        double ascentM = 0;
        double descentM = 0;
        for (int i = 1; i < points.size(); i++) {
            TrackPoint from = points.get(i - 1);
            TrackPoint to = points.get(i);
            distanceM += haversineDistanceM(
                from.getLatitude(), from.getLongitude(),
                to.getLatitude(), to.getLongitude()
            );
            if (from.getElevation() != null && to.getElevation() != null) {
                double delta = to.getElevation() - from.getElevation();
                ascentM += Math.max(delta, 0);
                descentM += Math.max(-delta, 0);
            }
        }

        Instant startTime = firstTime(points);
        Instant endTime = lastTime(points);

        return new TrackMetrics(
            startTime,
            endTime,
            distanceM,
            ascentM,
            descentM,
            (startTime != null && endTime != null)
                ? (int) Duration.between(startTime, endTime).getSeconds()
                : null,
            points.size()
        );
    }

    private Instant firstTime(List<TrackPoint> points) {
        return points.stream()
            .map(TrackPoint::getTime)
            .filter(t -> t != null)
            .findFirst()
            .orElse(null);
    }

    private Instant lastTime(List<TrackPoint> points) {
        for (int i = points.size() - 1; i >= 0; i--) {
            Instant time = points.get(i).getTime();
            if (time != null) {
                return time;
            }
        }
        return null;
    }

    private double haversineDistanceM(double lat1, double lon1, double lat2, double lon2) {
        double earthRadiusM = 6371000;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
            + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
            * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * earthRadiusM * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
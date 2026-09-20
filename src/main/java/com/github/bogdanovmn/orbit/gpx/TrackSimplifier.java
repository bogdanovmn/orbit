package com.github.bogdanovmn.orbit.gpx;

import lombok.Builder;
import lombok.Value;

import java.util.ArrayList;
import java.util.List;

class TrackSimplifier {

    List<MapPoint> simplify(List<TrackPoint> source, int maxPoints) {
        if (source.isEmpty()) {
            return List.of();
        }
        if (source.size() <= maxPoints) {
            return source.stream()
                .map(p -> new MapPoint(p.getLatitude(), p.getLongitude()))
                .toList();
        }

        PlanePoint[] plane = project(source);
        boolean[] keep = new boolean[plane.length];
        keep[0] = true;
        keep[plane.length - 1] = true;

        double toleranceM = 0.5;
        int keptCount = plane.length;
        while (keptCount > maxPoints && toleranceM <= 10_000) {
            clearKeep(keep);
            keep[0] = true;
            keep[plane.length - 1] = true;
            DouglasPeucker.proceed(plane, keep, 0, plane.length - 1, toleranceM);
            keptCount = countKept(keep);
            toleranceM *= 2;
        }

        List<MapPoint> result = new ArrayList<>(keptCount);
        for (int i = 0; i < plane.length; i++) {
            if (keep[i]) {
                TrackPoint point = source.get(i);
                result.add(new MapPoint(point.getLatitude(), point.getLongitude()));
            }
        }
        if (result.size() > maxPoints) {
            result = strideSample(result, maxPoints);
        }
        return List.copyOf(result);
    }

    private PlanePoint[] project(List<TrackPoint> source) {
        double originLat = source.get(0).getLatitude();
        double originLon = source.get(0).getLongitude();
        double metersPerDegreeLat = 110_574;
        double metersPerDegreeLon = 111_320 * Math.cos(Math.toRadians(originLat));

        PlanePoint[] plane = new PlanePoint[source.size()];
        for (int i = 0; i < source.size(); i++) {
            TrackPoint point = source.get(i);
            plane[i] = new PlanePoint(
                (point.getLatitude() - originLat) * metersPerDegreeLat,
                (point.getLongitude() - originLon) * metersPerDegreeLon
            );
        }
        return plane;
    }

    private void clearKeep(boolean[] keep) {
        for (int i = 0; i < keep.length; i++) {
            keep[i] = false;
        }
    }

    private int countKept(boolean[] keep) {
        int count = 0;
        for (boolean isKept : keep) {
            if (isKept) {
                count++;
            }
        }
        return count;
    }

    private List<MapPoint> strideSample(List<MapPoint> source, int maxPoints) {
        double step = (double) (source.size() - 1) / (maxPoints - 1);
        List<MapPoint> result = new ArrayList<>(maxPoints);
        for (int i = 0; i < maxPoints; i++) {
            result.add(source.get((int) Math.round(i * step)));
        }
        return result;
    }

    @Value
    @Builder
    private static final class PlanePoint {
        double x;
        double y;
    }

    private static final class DouglasPeucker {
        static void proceed(PlanePoint[] plane, boolean[] keep, int from, int to, double toleranceM) {
            if (to <= from + 1) {
                return;
            }
            PlanePoint a = plane[from];
            PlanePoint b = plane[to];

            int maxIndex = -1;
            double maxDistance = 0;
            for (int i = from + 1; i < to; i++) {
                double distance = perpendicularDistance(plane[i], a, b);
                if (distance > maxDistance) {
                    maxDistance = distance;
                    maxIndex = i;
                }
            }
            if (maxIndex > 0 && maxDistance > toleranceM) {
                keep[maxIndex] = true;
                proceed(plane, keep, from, maxIndex, toleranceM);
                proceed(plane, keep, maxIndex, to, toleranceM);
            }
        }

        private static double perpendicularDistance(PlanePoint p, PlanePoint a, PlanePoint b) {
            double dx = b.getX() - a.getX();
            double dy = b.getY() - a.getY();
            if (dx == 0 && dy == 0) {
                return Math.hypot(p.getX() - a.getX(), p.getY() - a.getY());
            }
            return Math.abs(dy * p.getX() - dx * p.getY() + b.getX() * a.getY() - b.getY() * a.getX())
                / Math.hypot(dx, dy);
        }
    }
}
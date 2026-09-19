package com.github.bogdanovmn.orbit.gpx;

import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Value
@Builder
class YandexMapLink {
    List<MapPoint> points;
    Transport transport;

    String url() {
        if (points.isEmpty()) {
            return null;
        }
        return "https://yandex.ru/maps/?rtext=%s&rtt=%s".formatted(
            points.stream()
                .map(p -> coordinate(p.getLatitude()) + "," + coordinate(p.getLongitude()))
                .collect(Collectors.joining("~")),
            transport.yandexParam()
        );
    }

    private String coordinate(double value) {
        return String.format(Locale.ROOT, "%.6f", value);
    }
}
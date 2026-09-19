package com.github.bogdanovmn.orbit.gpx;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class YandexMapLinkTest {

    @Test
    void buildsAutoLink() {
        YandexMapLink link = new YandexMapLink(
            List.of(new MapPoint(55.0, 37.0), new MapPoint(55.001, 37.001)),
            Transport.AUTO
        );

        assertThat(link.url())
            .isEqualTo("https://yandex.ru/maps/?rtext=55.000000,37.000000~55.001000,37.001000&rtt=auto");
    }

    @Test
    void buildsPedestrianLink() {
        YandexMapLink link = new YandexMapLink(
            List.of(new MapPoint(55.0, 37.0)),
            Transport.PEDESTRIAN
        );

        assertThat(link.url()).contains("&rtt=pd");
    }

    @Test
    void nullUrlForEmptyPoints() {
        YandexMapLink link = new YandexMapLink(List.of(), Transport.AUTO);
        assertThat(link.url()).isNull();
    }
}
package com.github.bogdanovmn.orbit.gpx;

enum Transport {
    AUTO("auto"),
    PEDESTRIAN("pd");

    private final String yandexParam;

    Transport(String yandexParam) {
        this.yandexParam = yandexParam;
    }

    String yandexParam() {
        return yandexParam;
    }

    static Transport byUrlParam(String value) {
        for (Transport transport : values()) {
            if (transport.yandexParam.equalsIgnoreCase(value)) {
                return transport;
            }
        }
        throw new IllegalArgumentException("Unknown transport: " + value);
    }
}
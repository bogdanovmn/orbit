package com.github.bogdanovmn.orbit.gpx;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GpxParserTest {

    private static final String SAMPLE = """
        <?xml version="1.0" encoding="UTF-8"?>
        <gpx version="1.1" creator="test" xmlns="http://www.topografix.com/GPX/1/1">
          <metadata>
            <name>Fallback name</name>
          </metadata>
          <trk>
            <name>Morning run</name>
            <trkseg>
              <trkpt lat="55.0" lon="37.0"><ele>100.0</ele><time>2026-01-01T10:00:00Z</time></trkpt>
              <trkpt lat="55.001" lon="37.001"><ele>110.0</ele><time>2026-01-01T10:01:00Z</time></trkpt>
              <trkpt lat="55.002" lon="37.002"><ele>90.0</ele><time>2026-01-01T10:02:00Z</time></trkpt>
            </trkseg>
          </trk>
        </gpx>
        """;

    @Test
    void parsesTrackNameAndPoints() {
        Track track = new GpxParser().parse(SAMPLE.getBytes(StandardCharsets.UTF_8));

        assertThat(track.getName()).isEqualTo("Morning run");
        assertThat(track.getPoints()).hasSize(3);
        assertThat(track.getPoints().get(0).getLatitude()).isEqualTo(55.0);
        assertThat(track.getPoints().get(0).getLongitude()).isEqualTo(37.0);
        assertThat(track.getPoints().get(0).getElevation()).isEqualTo(100.0);
        assertThat(track.getPoints().get(0).getTime()).isEqualTo(Instant.parse("2026-01-01T10:00:00Z"));
        assertThat(track.getPoints().get(2).getElevation()).isEqualTo(90.0);
    }

    @Test
    void fallsBackToMetadataName() {
        String xml = SAMPLE.replace("<name>Morning run</name>", "");

        Track track = new GpxParser().parse(xml.getBytes(StandardCharsets.UTF_8));

        assertThat(track.getName()).isEqualTo("Fallback name");
    }

    @Test
    void rejectsNonXmlContent() {
        assertThatThrownBy(() -> new GpxParser().parse("not a gpx".getBytes(StandardCharsets.UTF_8)))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Invalid GPX file");
    }
}
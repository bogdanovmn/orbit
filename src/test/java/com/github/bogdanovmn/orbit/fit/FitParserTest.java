package com.github.bogdanovmn.orbit.fit;

import com.garmin.fit.DateTime;
import com.garmin.fit.File;
import com.garmin.fit.FileEncoder;
import com.garmin.fit.FileIdMesg;
import com.garmin.fit.RecordMesg;
import com.garmin.fit.SessionMesg;
import com.garmin.fit.Sport;
import com.garmin.fit.SubSport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FitParserTest {

    private static final Instant BASE_INSTANT = Instant.parse("2026-01-01T10:00:00Z");

    @TempDir
    Path tempDir;

    private byte[] sampleFit() throws IOException {
        Path file = tempDir.resolve("activity.fit");

        FileIdMesg fileId = new FileIdMesg();
        fileId.setType(File.ACTIVITY);
        fileId.setManufacturer(1);
        fileId.setTimeCreated(new DateTime(BASE_INSTANT));

        RecordMesg record1 = new RecordMesg();
        record1.setTimestamp(new DateTime(BASE_INSTANT));
        record1.setSpeed(2.0f);
        record1.setHeartRate((short) 150);
        record1.setAltitude(100f);

        RecordMesg record2 = new RecordMesg();
        record2.setTimestamp(new DateTime(BASE_INSTANT.plusSeconds(60)));
        record2.setSpeed(3.0f);
        record2.setHeartRate((short) 160);
        record2.setAltitude(120f);

        RecordMesg record3 = new RecordMesg();
        record3.setTimestamp(new DateTime(BASE_INSTANT.plusSeconds(120)));
        record3.setSpeed(4.0f);
        record3.setHeartRate((short) 170);
        record3.setAltitude(80f);

        SessionMesg session = new SessionMesg();
        session.setStartTime(new DateTime(BASE_INSTANT));
        session.setSport(Sport.RUNNING);
        session.setSubSport(SubSport.GENERIC);
        session.setTotalElapsedTime(125f);
        session.setTotalTimerTime(120f);
        session.setTotalDistance(6000f);
        session.setAvgSpeed(5f);
        session.setMaxSpeed(6f);
        session.setAvgHeartRate((short) 160);
        session.setMaxHeartRate((short) 175);
        session.setTotalAscent(80);
        session.setTotalDescent(40);
        session.setTotalCalories(240);

        FileEncoder encoder = new FileEncoder(file.toFile());
        encoder.write(fileId);
        encoder.write(record1);
        encoder.write(record2);
        encoder.write(record3);
        encoder.write(session);
        encoder.close();
        return Files.readAllBytes(file);
    }

    @Test
    void parsesSessionAndSeries() throws IOException {
        FitSummary summary = new FitParser().parse(sampleFit());

        assertThat(summary.getSport()).isEqualTo("running");
        assertThat(summary.getSubSport()).isEqualTo("generic");
        assertThat(summary.getStartTime()).isEqualTo(Instant.parse("2026-01-01T10:00:00Z"));
        assertThat(summary.getTotalElapsedSec()).isEqualTo(125);
        assertThat(summary.getTotalTimerSec()).isEqualTo(120);
        assertThat(summary.getDistanceM()).isEqualTo(6000.0);
        assertThat(summary.getAvgSpeedKmh()).isEqualTo(18.0);
        assertThat(summary.getMaxSpeedKmh()).isEqualTo(21.6);
        assertThat(summary.getAvgHeartRate()).isEqualTo((short) 160);
        assertThat(summary.getMaxHeartRate()).isEqualTo((short) 175);
        assertThat(summary.getTotalAscentM()).isEqualTo(80);
        assertThat(summary.getTotalDescentM()).isEqualTo(40);
        assertThat(summary.getCalories()).isEqualTo(240);
        assertThat(summary.getLaps()).isEmpty();

        assertThat(summary.getSeries()).hasSize(3);
        assertThat(summary.getSeries().get(0).getSeconds()).isZero();
        assertThat(summary.getSeries().get(1).getSpeedKmh()).isEqualTo(10.8);
        assertThat(summary.getSeries().get(2).getHeartRate()).isEqualTo((short) 170);
        assertThat(summary.getSeries().get(2).getAltitudeM()).isEqualTo(80.0);
    }

    @Test
    void rejectsNonFitContent() {
        assertThatThrownBy(() -> new FitParser().parse("not a fit".getBytes()))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Not a FIT file");
    }
}
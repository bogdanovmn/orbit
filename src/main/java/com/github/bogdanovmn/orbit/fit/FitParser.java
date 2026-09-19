package com.github.bogdanovmn.orbit.fit;

import com.garmin.fit.DateTime;
import com.garmin.fit.Decode;
import com.garmin.fit.FileIdMesg;
import com.garmin.fit.FitRuntimeException;
import com.garmin.fit.LapMesg;
import com.garmin.fit.Mesg;
import com.garmin.fit.MesgListener;
import com.garmin.fit.MesgNum;
import com.garmin.fit.RecordMesg;
import com.garmin.fit.SessionMesg;
import com.garmin.fit.Sport;
import com.garmin.fit.SubSport;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

class FitParser {

    FitSummary parse(byte[] content) {
        if (!isFit(content)) {
            throw new IllegalArgumentException("Not a FIT file");
        }
        Collector collector = new Collector();
        try (InputStream input = new ByteArrayInputStream(content)) {
            boolean readSucceeded = new Decode().read(input, collector);
            if (!readSucceeded) {
                throw new IllegalArgumentException("Invalid FIT file");
            }
        } catch (FitRuntimeException e) {
            throw new IllegalArgumentException("Invalid FIT file: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        return collector.summary();
    }

    private boolean isFit(byte[] content) {
        if (content.length < 12) {
            return false;
        }
        int headerSize = content[0] & 0xFF;
        return headerSize >= 12 && headerSize <= 100
            && content[8] == '.'
            && content[9] == 'F'
            && content[10] == 'I'
            && content[11] == 'T';
    }

    private static final class Collector implements MesgListener {
        private static final int MAX_SERIES_POINTS = 500;

        private boolean hasSession;
        private String sport;
        private String subSport;
        private Instant startTime;
        private Float totalElapsedTime;
        private Float totalTimerTime;
        private Float totalDistance;
        private Float avgSpeed;
        private Float maxSpeed;
        private Short avgHeartRate;
        private Short maxHeartRate;
        private Integer totalAscent;
        private Integer totalDescent;
        private Integer totalCalories;

        private final List<FitLap> laps = new ArrayList<>();
        private final List<RecordMesg> records = new ArrayList<>();

        @Override
        public void onMesg(Mesg mesg) {
            switch (mesg.getNum()) {
                case MesgNum.FILE_ID: {
                    FileIdMesg fileId = new FileIdMesg(mesg);
                    if (startTime == null && fileId.getTimeCreated() != null) {
                        startTime = fileId.getTimeCreated().getInstant();
                    }
                    break;
                }
                case MesgNum.SESSION: {
                    SessionMesg session = new SessionMesg(mesg);
                    hasSession = true;
                    sport = sportName(session.getSport());
                    subSport = subSportName(session.getSubSport());
                    if (session.getStartTime() != null) {
                        startTime = session.getStartTime().getInstant();
                    }
                    totalElapsedTime = session.getTotalElapsedTime();
                    totalTimerTime = session.getTotalTimerTime();
                    totalDistance = session.getTotalDistance();
                    avgSpeed = session.getAvgSpeed();
                    maxSpeed = session.getMaxSpeed();
                    avgHeartRate = session.getAvgHeartRate();
                    maxHeartRate = session.getMaxHeartRate();
                    totalAscent = session.getTotalAscent();
                    totalDescent = session.getTotalDescent();
                    totalCalories = session.getTotalCalories();
                    break;
                }
                case MesgNum.LAP: {
                    LapMesg lap = new LapMesg(mesg);
                    laps.add(new FitLap(
                        timeOf(lap.getStartTime()),
                        seconds(lap.getTotalElapsedTime()),
                        doubleValue(lap.getTotalDistance()),
                        lap.getAvgHeartRate(),
                        lap.getMaxHeartRate(),
                        kmh(lap.getAvgSpeed()),
                        lap.getTotalCalories()
                    ));
                    break;
                }
                case MesgNum.RECORD: {
                    records.add(new RecordMesg(mesg));
                    break;
                }
                default:
                    break;
            }
        }

        FitSummary summary() {
            if (!hasSession) {
                throw new IllegalArgumentException("File does not contain session data");
            }
            return FitSummary.builder()
                .startTime(startTime)
                .sport(sport)
                .subSport(subSport)
                .totalElapsedSec(seconds(totalElapsedTime))
                .totalTimerSec(seconds(totalTimerTime))
                .distanceM(doubleValue(totalDistance))
                .avgHeartRate(avgHeartRate)
                .maxHeartRate(maxHeartRate)
                .avgSpeedKmh(kmh(avgSpeed))
                .maxSpeedKmh(kmh(maxSpeed))
                .totalAscentM(totalAscent)
                .totalDescentM(totalDescent)
                .calories(totalCalories)
                .laps(List.copyOf(laps))
                .series(buildSeries())
                .build();
        }

        private List<SeriesPoint> buildSeries() {
            List<RecordMesg> timed = records.stream()
                .filter(record -> record.getTimestamp() != null)
                .toList();
            if (timed.isEmpty()) {
                return List.of();
            }
            long baseEpochSeconds = timed.get(0).getTimestamp().getInstant().getEpochSecond();

            int size = timed.size();
            int maxIndex = size - 1;
            if (size <= MAX_SERIES_POINTS) {
                List<SeriesPoint> series = new ArrayList<>(size);
                for (RecordMesg record : timed) {
                    series.add(toSeriesPoint(record, baseEpochSeconds));
                }
                return List.copyOf(series);
            }
            double step = (double) maxIndex / (MAX_SERIES_POINTS - 1);
            List<SeriesPoint> series = new ArrayList<>(MAX_SERIES_POINTS);
            for (int i = 0; i < MAX_SERIES_POINTS; i++) {
                series.add(toSeriesPoint(timed.get((int) Math.round(i * step)), baseEpochSeconds));
            }
            return List.copyOf(series);
        }

        private SeriesPoint toSeriesPoint(RecordMesg record, long baseEpochSeconds) {
            DateTime timestamp = record.getTimestamp();
            return new SeriesPoint(
                (int) (timestamp.getInstant().getEpochSecond() - baseEpochSeconds),
                record.getHeartRate(),
                kmh(record.getSpeed()),
                doubleValue(record.getAltitude()),
                record.getCadence()
            );
        }
    }

    static Integer seconds(Float value) {
        return value == null ? null : (int) Math.round(value);
    }

    static Double kmh(Float metersPerSecond) {
        return metersPerSecond == null ? null : metersPerSecond * 3.6;
    }

    static Double doubleValue(Float value) {
        return value == null ? null : (double) value;
    }

    static Instant timeOf(DateTime dateTime) {
        return dateTime == null ? null : dateTime.getInstant();
    }

    static String sportName(Sport sport) {
        return sport == null ? null : sport.name().toLowerCase();
    }

    static String subSportName(SubSport subSport) {
        return subSport == null ? null : subSport.name().toLowerCase();
    }
}
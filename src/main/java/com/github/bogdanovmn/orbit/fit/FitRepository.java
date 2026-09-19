package com.github.bogdanovmn.orbit.fit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
class FitRepository {

    private static final RowMapper<FitBrief> FIT_BRIEF_ROW_MAPPER = (rs, rowNum) -> FitBrief.builder()
        .id(UUID.fromString(rs.getString("id")))
        .fileName(rs.getString("file_name"))
        .sport(rs.getString("sport"))
        .subSport(rs.getString("sub_sport"))
        .startTime(rs.getTimestamp("start_time") == null ? null : rs.getTimestamp("start_time").toInstant())
        .distanceM(rs.getObject("distance_m", Double.class))
        .totalElapsedSec(rs.getObject("total_elapsed_sec", Integer.class))
        .totalTimerSec(rs.getObject("total_timer_sec", Integer.class))
        .avgHeartRate(rs.getObject("avg_heart_rate", Short.class))
        .maxHeartRate(rs.getObject("max_heart_rate", Short.class))
        .avgSpeedKmh(rs.getObject("avg_speed_kmh", Double.class))
        .createdAt(rs.getTimestamp("created_at").toInstant())
        .build();

    private final NamedParameterJdbcTemplate jdbc;
    private final ObjectMapper objectMapper;

    private final RowMapper<Fit> FIT_ROW_MAPPER = (rs, rowNum) -> Fit.builder()
        .id(UUID.fromString(rs.getString("id")))
        .fileName(rs.getString("file_name"))
        .sport(rs.getString("sport"))
        .subSport(rs.getString("sub_sport"))
        .startTime(rs.getTimestamp("start_time") == null ? null : rs.getTimestamp("start_time").toInstant())
        .distanceM(rs.getObject("distance_m", Double.class))
        .totalElapsedSec(rs.getObject("total_elapsed_sec", Integer.class))
        .totalTimerSec(rs.getObject("total_timer_sec", Integer.class))
        .avgHeartRate(rs.getObject("avg_heart_rate", Short.class))
        .maxHeartRate(rs.getObject("max_heart_rate", Short.class))
        .avgSpeedKmh(rs.getObject("avg_speed_kmh", Double.class))
        .maxSpeedKmh(rs.getObject("max_speed_kmh", Double.class))
        .totalAscentM(rs.getObject("total_ascent_m", Integer.class))
        .totalDescentM(rs.getObject("total_descent_m", Integer.class))
        .calories(rs.getObject("calories", Integer.class))
        .createdAt(rs.getTimestamp("created_at").toInstant())
        .laps(readJson(rs.getString("laps"), new TypeReference<List<FitLap>>() {
        }))
        .series(readJson(rs.getString("series"), new TypeReference<List<SeriesPoint>>() {
        }))
        .build();

    List<FitBrief> listByUser(UUID userId) {
        return jdbc.query("""
                SELECT id, file_name, sport, sub_sport, start_time, distance_m, total_elapsed_sec,
                    total_timer_sec, avg_heart_rate, max_heart_rate, avg_speed_kmh, created_at
                FROM fit_file
                WHERE user_id = :userId
                ORDER BY created_at
                """,
            Map.of("userId", userId),
            FIT_BRIEF_ROW_MAPPER
        );
    }

    Optional<Fit> findById(UUID id, UUID userId) {
        var result = jdbc.query("""
                SELECT id, file_name, sport, sub_sport, start_time, distance_m, total_elapsed_sec,
                    total_timer_sec, avg_heart_rate, max_heart_rate, avg_speed_kmh, max_speed_kmh,
                    total_ascent_m, total_descent_m, calories, created_at, laps, series
                FROM fit_file
                WHERE id = :id AND user_id = :userId
                """,
            Map.of("id", id, "userId", userId),
            FIT_ROW_MAPPER
        );
        return result.stream().findFirst();
    }

    UUID create(UUID userId, String fileName, byte[] content, FitSummary summary) {
        return jdbc.queryForObject("""
                INSERT INTO fit_file (
                    user_id, file_name, content, sport, sub_sport, start_time, distance_m,
                    total_elapsed_sec, total_timer_sec, avg_heart_rate, max_heart_rate,
                    avg_speed_kmh, max_speed_kmh, total_ascent_m, total_descent_m, calories,
                    laps, series
                )
                VALUES (
                    :userId, :fileName, :content, :sport, :subSport, :startTime, :distanceM,
                    :totalElapsedSec, :totalTimerSec, :avgHeartRate, :maxHeartRate,
                    :avgSpeedKmh, :maxSpeedKmh, :totalAscentM, :totalDescentM, :calories,
                    :laps::jsonb, :series::jsonb
                )
                RETURNING id
                """,
            new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("fileName", fileName)
                .addValue("content", content)
                .addValue("sport", summary.getSport())
                .addValue("subSport", summary.getSubSport())
                .addValue("startTime", timestampOf(summary.getStartTime()))
                .addValue("distanceM", summary.getDistanceM())
                .addValue("totalElapsedSec", summary.getTotalElapsedSec())
                .addValue("totalTimerSec", summary.getTotalTimerSec())
                .addValue("avgHeartRate", summary.getAvgHeartRate())
                .addValue("maxHeartRate", summary.getMaxHeartRate())
                .addValue("avgSpeedKmh", summary.getAvgSpeedKmh())
                .addValue("maxSpeedKmh", summary.getMaxSpeedKmh())
                .addValue("totalAscentM", summary.getTotalAscentM())
                .addValue("totalDescentM", summary.getTotalDescentM())
                .addValue("calories", summary.getCalories())
                .addValue("laps", json(summary.getLaps()))
                .addValue("series", json(summary.getSeries())),
            UUID.class
        );
    }

    void delete(UUID id, UUID userId) {
        jdbc.update("""
                DELETE FROM fit_file
                WHERE id = :id AND user_id = :userId
                """,
            Map.of("id", id, "userId", userId)
        );
    }

    private <T> List<T> readJson(String json, TypeReference<List<T>> type) {
        try {
            return objectMapper.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    private String json(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    private Timestamp timestampOf(java.time.Instant instant) {
        return instant == null ? null : Timestamp.from(instant);
    }
}
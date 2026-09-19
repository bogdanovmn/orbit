package com.github.bogdanovmn.orbit.gpx;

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
class GpxRepository {

    private static final RowMapper<GpxBrief> GPX_BRIEF_ROW_MAPPER = (rs, rowNum) -> GpxBrief.builder()
        .id(UUID.fromString(rs.getString("id")))
        .fileName(rs.getString("file_name"))
        .trackName(rs.getString("track_name"))
        .startTime(rs.getTimestamp("start_time") == null ? null : rs.getTimestamp("start_time").toInstant())
        .distanceM(rs.getDouble("distance_m"))
        .durationSec(rs.getObject("duration_sec", Integer.class))
        .createdAt(rs.getTimestamp("created_at").toInstant())
        .build();

    private final NamedParameterJdbcTemplate jdbc;
    private final ObjectMapper objectMapper;

    private final RowMapper<Gpx> GPX_ROW_MAPPER = (rs, rowNum) -> Gpx.builder()
        .id(UUID.fromString(rs.getString("id")))
        .fileName(rs.getString("file_name"))
        .trackName(rs.getString("track_name"))
        .startTime(rs.getTimestamp("start_time") == null ? null : rs.getTimestamp("start_time").toInstant())
        .distanceM(rs.getDouble("distance_m"))
        .ascentM(rs.getDouble("ascent_m"))
        .descentM(rs.getDouble("descent_m"))
        .durationSec(rs.getObject("duration_sec", Integer.class))
        .pointsCount(rs.getInt("points_count"))
        .createdAt(rs.getTimestamp("created_at").toInstant())
        .mapPoints(readMapPoints(rs.getString("map_points")))
        .build();

    List<GpxBrief> listByUser(UUID userId) {
        return jdbc.query("""
                SELECT id, file_name, track_name, start_time, distance_m, duration_sec, created_at
                FROM gpx_file
                WHERE user_id = :userId
                ORDER BY created_at
                """,
            Map.of("userId", userId),
            GPX_BRIEF_ROW_MAPPER
        );
    }

    Optional<Gpx> findById(UUID id, UUID userId) {
        var result = jdbc.query("""
                SELECT id, file_name, track_name, start_time, distance_m, ascent_m, descent_m,
                    duration_sec, points_count, created_at, map_points
                FROM gpx_file
                WHERE id = :id AND user_id = :userId
                """,
            Map.of("id", id, "userId", userId),
            GPX_ROW_MAPPER
        );
        return result.stream().findFirst();
    }

    UUID create(UUID userId, String fileName, String trackName, byte[] content, TrackMetrics metrics, List<MapPoint> mapPoints) {
        return jdbc.queryForObject("""
                INSERT INTO gpx_file (
                    user_id, file_name, content, track_name, start_time, distance_m,
                    ascent_m, descent_m, duration_sec, points_count, map_points
                )
                VALUES (
                    :userId, :fileName, :content, :trackName, :startTime, :distanceM,
                    :ascentM, :descentM, :durationSec, :pointsCount, :mapPoints::jsonb
                )
                RETURNING id
                """,
            new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("fileName", fileName)
                .addValue("content", content)
                .addValue("trackName", trackName)
                .addValue("startTime", timestampOf(metrics.getStartTime()))
                .addValue("distanceM", metrics.getDistanceM())
                .addValue("ascentM", metrics.getAscentM())
                .addValue("descentM", metrics.getDescentM())
                .addValue("durationSec", metrics.getDurationSec())
                .addValue("pointsCount", metrics.getPointsCount())
                .addValue("mapPoints", json(mapPoints)),
            UUID.class
        );
    }

    void delete(UUID id, UUID userId) {
        jdbc.update("""
                DELETE FROM gpx_file
                WHERE id = :id AND user_id = :userId
                """,
            Map.of("id", id, "userId", userId)
        );
    }

    private List<MapPoint> readMapPoints(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<List<MapPoint>>() {
            });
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
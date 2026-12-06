package cz.vsb.dbs.f1.DAO;

import cz.vsb.dbs.f1.DTO.RaceResultDto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RaceResultDao {

    // Pomocná metoda pro transakci: kontrola duplicity jezdce a obsazené pozice
    public boolean hasConflict(Connection conn, RaceResultDto r) throws SQLException {
        String dupSql = "SELECT result_id FROM f1.race_results WHERE race_id = ? AND driver_id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(dupSql)) {
            ps.setInt(1, r.raceId());
            ps.setInt(2, r.driverId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return true;
            }
        }
        if (r.isClassified()) {
            String posSql = "SELECT result_id FROM f1.race_results WHERE race_id = ? AND finishing_position = ? FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(posSql)) {
                ps.setInt(1, r.raceId());
                ps.setInt(2, r.finishingPosition());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return true;
                }
            }
        }
        return false;
    }

    // Vložení nového výsledku (volá se uvnitř transakce v RaceResultService)
    public int insert(Connection conn, RaceResultDto r) throws SQLException {
        String sql = """
                INSERT INTO f1.race_results
                    (race_id, driver_id, starting_position, finishing_position, lap_number, duration_seconds, is_classified)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                RETURNING result_id
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, r.raceId());
            ps.setInt(2, r.driverId());
            ps.setInt(3, r.startingPosition());
            ps.setObject(4, r.finishingPosition(), Types.INTEGER);
            ps.setInt(5, r.lapNumber());
            ps.setObject(6, r.durationSeconds(), Types.DOUBLE);
            ps.setBoolean(7, r.isClassified());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt("result_id");
            }
        }
    }

    // 3.2 Výpis výsledků závodu
    public List<RaceResultDto> findByRaceId(Connection conn, int raceId) throws SQLException {
        String sql = "SELECT * FROM f1.race_results WHERE race_id = ? ORDER BY finishing_position NULLS LAST";
        List<RaceResultDto> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, raceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    // 3.3 Detail výsledku
    public Optional<RaceResultDto> findById(Connection conn, int resultId) throws SQLException {
        String sql = "SELECT * FROM f1.race_results WHERE result_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, resultId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    // 3.4 Úprava výsledku (např. penalizace)
    public boolean update(Connection conn, RaceResultDto r) throws SQLException {
        String sql = """
                UPDATE f1.race_results
                SET starting_position = ?, finishing_position = ?, lap_number = ?,
                    duration_seconds = ?, is_classified = ?
                WHERE result_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, r.startingPosition());
            ps.setObject(2, r.finishingPosition(), Types.INTEGER);
            ps.setInt(3, r.lapNumber());
            ps.setObject(4, r.durationSeconds(), Types.DOUBLE);
            ps.setBoolean(5, r.isClassified());
            ps.setInt(6, r.resultId());
            return ps.executeUpdate() == 1;
        }
    }

    // 3.5 Smazání výsledku
    public boolean delete(Connection conn, int resultId) throws SQLException {
        String sql = "DELETE FROM f1.race_results WHERE result_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, resultId);
            return ps.executeUpdate() == 1;
        }
    }

    private RaceResultDto map(ResultSet rs) throws SQLException {
        return new RaceResultDto(
                rs.getInt("result_id"),
                rs.getInt("race_id"),
                rs.getInt("driver_id"),
                rs.getInt("starting_position"),
                rs.getObject("finishing_position", Integer.class),
                rs.getInt("lap_number"),
                rs.getObject("duration_seconds", Double.class),
                rs.getBoolean("is_classified")
        );
    }
}

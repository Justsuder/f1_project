package cz.vsb.dbs.f1.DAO;

import cz.vsb.dbs.f1.DTO.RaceDto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RaceDao {

    // 2.1 Create
    public int insert(Connection conn, RaceDto r) throws SQLException {
        String sql = "INSERT INTO f1.races (circuit_id, name, season_year, race_date) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.circuitId());
            ps.setString(2, r.name());
            ps.setObject(3, r.seasonYear(), Types.INTEGER);
            ps.setDate(4, r.raceDate() != null ? Date.valueOf(r.raceDate()) : null);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Nepodařilo se získat race_id.");
                return keys.getInt(1);
            }
        }
    }

    // 2.2 List
    public List<RaceDto> findAll(Connection conn) throws SQLException {
        String sql = "SELECT * FROM f1.races ORDER BY season_year DESC, race_date";
        List<RaceDto> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    // 2.3 Detail
    public Optional<RaceDto> findById(Connection conn, int raceId) throws SQLException {
        String sql = "SELECT * FROM f1.races WHERE race_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, raceId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    // 2.4 Update
    public boolean update(Connection conn, RaceDto r) throws SQLException {
        String sql = "UPDATE f1.races SET circuit_id = ?, name = ?, season_year = ?, race_date = ? WHERE race_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, r.circuitId());
            ps.setString(2, r.name());
            ps.setObject(3, r.seasonYear(), Types.INTEGER);
            ps.setDate(4, r.raceDate() != null ? Date.valueOf(r.raceDate()) : null);
            ps.setInt(5, r.raceId());
            return ps.executeUpdate() == 1;
        }
    }

    // 2.5 Delete (smaže pouze závod bez výsledků a pit stopů)
    public boolean delete(Connection conn, int raceId) throws SQLException {
        String sql = """
                DELETE FROM f1.races r
                WHERE r.race_id = ?
                  AND NOT EXISTS (SELECT 1 FROM f1.race_results rr WHERE rr.race_id = r.race_id)
                  AND NOT EXISTS (SELECT 1 FROM f1.pit_stops ps WHERE ps.race_id = r.race_id)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, raceId);
            return ps.executeUpdate() == 1;
        }
    }

    // Pomocná metoda pro transakci: zamkne závod proti smazání
    public boolean lockAndExists(Connection conn, int raceId) throws SQLException {
        String sql = "SELECT race_id FROM f1.races WHERE race_id = ? FOR KEY SHARE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, raceId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private RaceDto map(ResultSet rs) throws SQLException {
        Date d = rs.getDate("race_date");
        return new RaceDto(
                rs.getInt("race_id"),
                rs.getInt("circuit_id"),
                rs.getString("name"),
                rs.getObject("season_year", Integer.class),
                d != null ? d.toLocalDate() : null
        );
    }
}

package cz.vsb.dbs.f1.DAO;

import cz.vsb.dbs.f1.DTO.DriverDto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DriverDao {

    // 1.1 Create
    public int insert(Connection conn, DriverDto d) throws SQLException {
        String sql = """
                INSERT INTO f1.drivers (team_id, first_name, last_name, number, birthday, nationality, championship_wins, is_active)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, d.teamId());
            ps.setString(2, d.firstName());
            ps.setString(3, d.lastName());
            ps.setInt(4, d.number());
            ps.setDate(5, Date.valueOf(d.birthday()));
            ps.setString(6, d.nationality());
            ps.setObject(7, d.championshipWins(), Types.INTEGER);
            ps.setBoolean(8, d.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Nepodařilo se získat driver_id.");
                return keys.getInt(1);
            }
        }
    }

    // 1.2 List
    public List<DriverDto> findAll(Connection conn) throws SQLException {
        String sql = "SELECT * FROM f1.drivers ORDER BY last_name, first_name";
        List<DriverDto> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    // 1.3 Detail
    public Optional<DriverDto> findById(Connection conn, int driverId) throws SQLException {
        String sql = "SELECT * FROM f1.drivers WHERE driver_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, driverId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    // 1.4 Update
    public boolean update(Connection conn, DriverDto d) throws SQLException {
        String sql = """
                UPDATE f1.drivers
                SET team_id = ?, first_name = ?, last_name = ?, number = ?,
                    birthday = ?, nationality = ?, championship_wins = ?, is_active = ?
                WHERE driver_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, d.teamId());
            ps.setString(2, d.firstName());
            ps.setString(3, d.lastName());
            ps.setInt(4, d.number());
            ps.setDate(5, Date.valueOf(d.birthday()));
            ps.setString(6, d.nationality());
            ps.setObject(7, d.championshipWins(), Types.INTEGER);
            ps.setBoolean(8, d.isActive());
            ps.setInt(9, d.driverId());
            return ps.executeUpdate() == 1;
        }
    }

    // 1.5 Delete (smaže pouze jezdce bez výsledků a pit stopů)
    public boolean delete(Connection conn, int driverId) throws SQLException {
        String sql = """
                DELETE FROM f1.drivers d
                WHERE d.driver_id = ?
                  AND NOT EXISTS (SELECT 1 FROM f1.race_results rr WHERE rr.driver_id = d.driver_id)
                  AND NOT EXISTS (SELECT 1 FROM f1.pit_stops ps WHERE ps.driver_id = d.driver_id)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, driverId);
            return ps.executeUpdate() == 1;
        }
    }

    // Pomocná metoda pro transakci: načte a zamkne jezdce
    public boolean lockAndCheckActive(Connection conn, int driverId) throws SQLException {
        String sql = "SELECT is_active FROM f1.drivers WHERE driver_id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, driverId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean("is_active");
            }
        }
    }


    private DriverDto map(ResultSet rs) throws SQLException {
        return new DriverDto(
                rs.getInt("driver_id"),
                rs.getInt("team_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getInt("number"),
                rs.getDate("birthday").toLocalDate(),
                rs.getString("nationality"),
                rs.getObject("championship_wins", Integer.class),
                rs.getBoolean("is_active")
        );
    }
}

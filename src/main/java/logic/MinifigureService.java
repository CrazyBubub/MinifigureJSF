package logic;

import database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import data.Minifigure;

/**
 * Web-friendly: opens/closes a DB connection per method call.
 * Uses PreparedStatements (safer, fewer quoting bugs).
 */
public class MinifigureService {

	public void addMinifigure(Minifigure minifigure, int userId) {
	    String sql = "INSERT INTO Minifigures (Id, Name, Description, ThemeIdx, ConditionIdx, UserId) " +
	                 "VALUES (?, ?, ?, ?, ?, ?)";

	    try (Connection c = DatabaseConnection.open();
	         PreparedStatement ps = c.prepareStatement(sql)) {

	        ps.setInt(1, minifigure.getId());
	        ps.setString(2, minifigure.getName());
	        ps.setString(3, minifigure.getDescription());
	        ps.setInt(4, minifigure.getTheme());
	        ps.setInt(5, minifigure.getCondition());
	        ps.setInt(6, userId);

	        ps.executeUpdate();
	    } catch (SQLException e) {
	        throw new RuntimeException("addMinifigure failed", e);
	    }
	}

    public void addListOfMinifigures(List<Minifigure> minifigures) {
        String sql = "INSERT INTO Minifigures (id, name, description, themeIdx, conditionIdx) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DatabaseConnection.open();
             PreparedStatement ps = c.prepareStatement(sql)) {

            for (Minifigure m : minifigures) {
                ps.setString(2, m.getName());
                ps.setString(3, m.getDescription());
                ps.setInt(4, m.getTheme());
                ps.setInt(5, m.getCondition());
                ps.addBatch();
            }
            ps.executeBatch();

        } catch (SQLException e) {
            throw new RuntimeException("addListOfMinifigures failed", e);
        }
    }

    /** Fast & DB-based instead of loading all rows. */
//    public int getHighestId() {
//        String sql = "SELECT COALESCE(MAX(id), -1) + 1 FROM Minifigures";
//        try (Connection c = DatabaseConnection.open();
//             PreparedStatement ps = c.prepareStatement(sql);
//             ResultSet rs = ps.executeQuery()) {
//
//            return rs.getInt(1);
//        } catch (SQLException e) {
//            throw new RuntimeException("getHighestId failed", e);
//        }
//    }

    public void updateMinifigure(Minifigure m) {
        String sql = "UPDATE Minifigures SET name = ?, description = ?, themeIdx = ?, conditionIdx = ? WHERE id = ?";
        try (Connection c = DatabaseConnection.open();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, m.getName());
            ps.setString(2, m.getDescription());
            ps.setInt(3, m.getTheme());
            ps.setInt(4, m.getCondition());
            ps.setInt(5, m.getId());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("updateMinifigure failed", e);
        }
    }

    public void deleteAllMinifigures() {
        String sql = "DELETE FROM Minifigures";
        try (Connection c = DatabaseConnection.open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("deleteAllMinifigures failed", e);
        }
    }

    public void deleteMinifigureByIdAndUser(int id, int userId) {
        String sql = "DELETE FROM Minifigures WHERE Id = ? AND UserId = ?";

        try (Connection c = DatabaseConnection.open();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setInt(2, userId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("deleteMinifigureByIdAndUser failed", e);
        }
    }

    public List<Minifigure> selectMinifiguresByUserId(int userId) {
        String sql = "SELECT Id, Name, Description, ThemeIdx, ConditionIdx, UserId " +
                     "FROM Minifigures WHERE UserId = ?";

        List<Minifigure> all = new ArrayList<>();

        try (Connection c = DatabaseConnection.open();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Minifigure m = new Minifigure(
                            rs.getInt("Id"),
                            rs.getString("Name"),
                            rs.getString("Description"),
                            rs.getInt("ThemeIdx"),
                            rs.getInt("ConditionIdx"), 
                            rs.getInt("UserId")
                    );
                    // falls du userId ins Model aufgenommen hast:
                    m.setUserId(rs.getInt("UserId"));

                    all.add(m);
                }
            }
            return all;

        } catch (SQLException e) {
            throw new RuntimeException("selectMinifiguresByUserId failed", e);
        }
    }
    
    public Minifigure findByIdAndUser(int id, int userId) {

        String sql = """
            SELECT Id, Name, Description, ThemeIdx, ConditionIdx, UserId
            FROM Minifigures
            WHERE Id = ? AND UserId = ?
        """;

        try (Connection c = DatabaseConnection.open();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Minifigure(
                            rs.getInt("Id"),
                            rs.getString("Name"),
                            rs.getString("Description"),
                            rs.getInt("ThemeIdx"),
                            rs.getInt("ConditionIdx"),
                            rs.getInt("UserId")
                    );
                }
            }

            return null; // nichts gefunden

        } catch (SQLException e) {
            throw new RuntimeException("findByIdAndUser failed", e);
        }
    }

    public List<Minifigure> selectAllMinifigures() {
        String sql = "SELECT id, name, description, themeIdx, conditionIdx FROM Minifigures";
        List<Minifigure> all = new ArrayList<>();

        try (Connection c = DatabaseConnection.open();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                all.add(new Minifigure(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getInt("themeIdx"),
                        rs.getInt("conditionIdx"), 
                        rs.getInt("userId")
                ));
            }
            return all;

        } catch (SQLException e) {
            throw new RuntimeException("selectAllMinifigures failed", e);
        }
    }

    public Object[][] loadData(int userId) {
        List<Minifigure> all = selectMinifiguresByUserId(userId);
        return all.stream()
                .map(m -> new Object[]{m.getId(), m.getName(), m.getDescription()})
                .toArray(Object[][]::new);
    }

    public int selectCountOfTheme(int themeIdx) {
        String sql = "SELECT COUNT(*) FROM Minifigures WHERE themeIdx = ?";
        try (Connection c = DatabaseConnection.open();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, themeIdx);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("selectCountOfTheme failed", e);
        }
    }
}
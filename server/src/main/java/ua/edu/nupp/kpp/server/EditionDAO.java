package ua.edu.nupp.kpp.server;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EditionDAO {

    private static final String COLUMNS =
            "id,title,author,publication_year,total_copies,available_copies,demand_score";

    public void add(Edition e) throws SQLException {
        String sql = "INSERT INTO edition(title,author,publication_year,"
                + "total_copies,available_copies,demand_score) VALUES(?,?,?,?,?,?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            bind(p, e);
            p.executeUpdate();
        }
    }

    public List<Edition> getAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM edition ORDER BY id";
        List<Edition> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet rs = p.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public Edition getById(long id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM edition WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            try (ResultSet rs = p.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void update(Edition e) throws SQLException {
        String sql = "UPDATE edition SET title=?,author=?,publication_year=?,"
                + "total_copies=?,available_copies=?,demand_score=? WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            bind(p, e);
            p.setLong(7, e.getId());
            p.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException {
        String sql = "DELETE FROM edition WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            p.executeUpdate();
        }
    }

    private void bind(PreparedStatement p, Edition e) throws SQLException {
        p.setString(1, e.getTitle());
        p.setString(2, e.getAuthor());
        p.setInt(3, e.getPublicationYear());
        p.setInt(4, e.getTotalCopies());
        p.setInt(5, e.getAvailableCopies());
        p.setDouble(6, e.getDemandScore());
    }

    private Edition map(ResultSet rs) throws SQLException {
        return new Edition(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getInt("publication_year"),
                rs.getInt("total_copies"),
                rs.getInt("available_copies"),
                rs.getDouble("demand_score"));
    }
}

package ua.edu.nupp.kpp.server;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReaderDAO {

    public void add(Reader r) throws SQLException {
        String sql = "INSERT INTO reader(card_number,full_name,email) VALUES(?,?,?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, r.getCardNumber());
            p.setString(2, r.getFullName());
            p.setString(3, r.getEmail());
            p.executeUpdate();
        }
    }

    public List<Reader> getAll() throws SQLException {
        String sql = "SELECT id,card_number,full_name,email FROM reader ORDER BY id";
        List<Reader> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet rs = p.executeQuery()) {
            while (rs.next()) {
                list.add(new Reader(
                        rs.getLong("id"),
                        rs.getString("card_number"),
                        rs.getString("full_name"),
                        rs.getString("email")));
            }
        }
        return list;
    }

    public Reader getById(long id) throws SQLException {
        String sql = "SELECT id,card_number,full_name,email FROM reader WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            try (ResultSet rs = p.executeQuery()) {
                if (rs.next()) {
                    return new Reader(
                            rs.getLong("id"),
                            rs.getString("card_number"),
                            rs.getString("full_name"),
                            rs.getString("email"));
                }
                return null;
            }
        }
    }

    public void update(Reader r) throws SQLException {
        String sql = "UPDATE reader SET card_number=?,full_name=?,email=? WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, r.getCardNumber());
            p.setString(2, r.getFullName());
            p.setString(3, r.getEmail());
            p.setLong(4, r.getId());
            p.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException {
        String sql = "DELETE FROM reader WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            p.executeUpdate();
        }
    }
}

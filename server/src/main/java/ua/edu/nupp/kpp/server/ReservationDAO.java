package ua.edu.nupp.kpp.server;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

    private static final String COLUMNS =
            "id,edition_id,reader_id,state,waiting_days,f1,f2,f3,priority_index";

    public void add(Reservation r) throws SQLException {
        String sql = "INSERT INTO reservation(edition_id,reader_id,state,waiting_days,"
                + "f1,f2,f3,priority_index) VALUES(?,?,?,?,?,?,?,?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            bind(p, r);
            p.executeUpdate();
        }
    }

    public List<Reservation> getAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM reservation ORDER BY id";
        List<Reservation> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet rs = p.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public Reservation getById(long id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM reservation WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            try (ResultSet rs = p.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void update(Reservation r) throws SQLException {
        String sql = "UPDATE reservation SET edition_id=?,reader_id=?,state=?,waiting_days=?,"
                + "f1=?,f2=?,f3=?,priority_index=? WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            bind(p, r);
            p.setLong(9, r.getId());
            p.executeUpdate();
        }
    }

    public void updateState(long id, ReservationState state) throws SQLException {
        String sql = "UPDATE reservation SET state=? WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, state.name());
            p.setLong(2, id);
            p.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException {
        String sql = "DELETE FROM reservation WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            p.executeUpdate();
        }
    }

    private void bind(PreparedStatement p, Reservation r) throws SQLException {
        p.setLong(1, r.getEditionId());
        p.setLong(2, r.getReaderId());
        p.setString(3, r.getState().name());
        p.setInt(4, r.getWaitingDays());
        p.setDouble(5, r.getF1());
        p.setDouble(6, r.getF2());
        p.setDouble(7, r.getF3());
        p.setDouble(8, r.getPriorityIndex());
    }

    private Reservation map(ResultSet rs) throws SQLException {
        return new Reservation(
                rs.getLong("id"),
                rs.getLong("edition_id"),
                rs.getLong("reader_id"),
                ReservationState.valueOf(rs.getString("state")),
                rs.getInt("waiting_days"),
                rs.getDouble("f1"),
                rs.getDouble("f2"),
                rs.getDouble("f3"),
                rs.getDouble("priority_index"));
    }
}

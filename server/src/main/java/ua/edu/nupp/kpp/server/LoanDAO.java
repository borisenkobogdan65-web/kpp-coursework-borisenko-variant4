package ua.edu.nupp.kpp.server;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LoanDAO {

    public void add(Loan l) throws SQLException {
        String sql = "INSERT INTO loan(reservation_id,issue_date,due_date) VALUES(?,?,?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            bind(p, l);
            p.executeUpdate();
        }
    }

    public List<Loan> getAll() throws SQLException {
        String sql = "SELECT id,reservation_id,issue_date,due_date FROM loan ORDER BY id";
        List<Loan> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet rs = p.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public Loan getById(long id) throws SQLException {
        String sql = "SELECT id,reservation_id,issue_date,due_date FROM loan WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            try (ResultSet rs = p.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void update(Loan l) throws SQLException {
        String sql = "UPDATE loan SET reservation_id=?,issue_date=?,due_date=? WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            bind(p, l);
            p.setLong(4, l.getId());
            p.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException {
        String sql = "DELETE FROM loan WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            p.executeUpdate();
        }
    }

    // У моделі дати зберігаються рядками yyyy-MM-dd, у MySQL — тип DATE.
    private void bind(PreparedStatement p, Loan l) throws SQLException {
        p.setLong(1, l.getReservationId());
        p.setDate(2, Date.valueOf(l.getIssueDate()));
        p.setDate(3, Date.valueOf(l.getDueDate()));
    }

    private Loan map(ResultSet rs) throws SQLException {
        return new Loan(
                rs.getLong("id"),
                rs.getLong("reservation_id"),
                rs.getString("issue_date"),
                rs.getString("due_date"));
    }
}

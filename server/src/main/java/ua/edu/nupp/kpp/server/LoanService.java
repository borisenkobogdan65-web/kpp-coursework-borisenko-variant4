package ua.edu.nupp.kpp.server;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.logging.Logger;

public class LoanService {

    private static final Logger LOG = Logger.getLogger(LoanService.class.getName());

    private final LoanDAO dao = new LoanDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();

    public List<Loan> getAll() throws SQLException {
        return dao.getAll();
    }

    public Loan getById(long id) throws SQLException {
        return dao.getById(id);
    }

    public void add(Loan l) throws SQLException {
        validate(l);
        requireReservation(l.getReservationId());
        dao.add(l);
        LOG.info("Додано видачу");
    }

    public void update(Loan l) throws SQLException {
        validate(l);
        if (l.getId() == null) {
            throw new IllegalArgumentException("Не вказано ідентифікатор видачі");
        }
        requireReservation(l.getReservationId());
        dao.update(l);
        LOG.info("Оновлено видачу");
    }

    public void delete(long id) throws SQLException {
        dao.delete(id);
        LOG.info("Видалено видачу");
    }

    public static void validate(Loan l) {
        if (l == null || l.getReservationId() <= 0) {
            throw new IllegalArgumentException("Некоректний ідентифікатор бронювання");
        }
        if (blank(l.getIssueDate()) || blank(l.getDueDate())) {
            throw new IllegalArgumentException(
                    "Дата видачі і дата повернення є обов'язковими");
        }
        try {
            LocalDate.parse(l.getIssueDate());
            LocalDate.parse(l.getDueDate());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Дати мають бути у форматі рррр-мм-дд");
        }
    }

    private void requireReservation(long id) throws SQLException {
        if (reservationDAO.getById(id) == null) {
            throw new IllegalArgumentException("Бронювання не знайдено");
        }
    }

    private static boolean blank(String v) {
        return v == null || v.isBlank();
    }
}

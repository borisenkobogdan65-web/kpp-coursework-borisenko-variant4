package ua.edu.nupp.kpp.server;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class EditionService {

    private static final Logger LOG = Logger.getLogger(EditionService.class.getName());

    private final EditionDAO dao = new EditionDAO();

    public List<Edition> getAll() throws SQLException {
        return dao.getAll();
    }

    public Edition getById(long id) throws SQLException {
        return dao.getById(id);
    }

    public void add(Edition e) throws SQLException {
        validate(e);
        dao.add(e);
        LOG.info("Додано видання");
    }

    public void update(Edition e) throws SQLException {
        validate(e);
        if (e.getId() == null) {
            throw new IllegalArgumentException("Не вказано ідентифікатор видання");
        }
        dao.update(e);
        LOG.info("Оновлено видання");
    }

    public void delete(long id) throws SQLException {
        dao.delete(id);
        LOG.info("Видалено видання");
    }

    public static void validate(Edition e) {
        if (e == null || blank(e.getTitle()) || blank(e.getAuthor())) {
            throw new IllegalArgumentException("Назва і автор видання є обов'язковими");
        }
        if (e.getTotalCopies() <= 0) {
            throw new IllegalArgumentException(
                    "Загальна кількість примірників має бути більшою за 0");
        }
        if (e.getAvailableCopies() < 0
                || e.getAvailableCopies() > e.getTotalCopies()) {
            throw new IllegalArgumentException(
                    "Доступних примірників має бути від 0 до totalCopies");
        }
        if (e.getDemandScore() < 0 || e.getDemandScore() > 100) {
            throw new IllegalArgumentException("Попит F2 має бути в діапазоні 0..100");
        }
    }

    private static boolean blank(String v) {
        return v == null || v.isBlank();
    }
}

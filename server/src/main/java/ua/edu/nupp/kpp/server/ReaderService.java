package ua.edu.nupp.kpp.server;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class ReaderService {

    private static final Logger LOG = Logger.getLogger(ReaderService.class.getName());

    private final ReaderDAO dao = new ReaderDAO();

    public List<Reader> getAll() throws SQLException {
        return dao.getAll();
    }

    public Reader getById(long id) throws SQLException {
        return dao.getById(id);
    }

    public void add(Reader r) throws SQLException {
        validate(r);
        dao.add(r);
        LOG.info("Додано читача");
    }

    public void update(Reader r) throws SQLException {
        validate(r);
        if (r.getId() == null) {
            throw new IllegalArgumentException("Не вказано ідентифікатор читача");
        }
        dao.update(r);
        LOG.info("Оновлено читача");
    }

    public void delete(long id) throws SQLException {
        dao.delete(id);
        LOG.info("Видалено читача");
    }

    public static void validate(Reader r) {
        if (r == null || blank(r.getCardNumber()) || blank(r.getFullName())) {
            throw new IllegalArgumentException(
                    "Номер квитка і ПІБ читача є обов'язковими");
        }
    }

    private static boolean blank(String v) {
        return v == null || v.isBlank();
    }
}

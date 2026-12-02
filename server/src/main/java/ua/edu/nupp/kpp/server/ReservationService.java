package ua.edu.nupp.kpp.server;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class ReservationService {

    private static final Logger LOG = Logger.getLogger(ReservationService.class.getName());

    private final ReservationDAO dao = new ReservationDAO();
    private final EditionDAO editionDAO = new EditionDAO();
    private final ReaderDAO readerDAO = new ReaderDAO();

    public List<Reservation> getAll() throws SQLException {
        return dao.getAll();
    }

    public Reservation getById(long id) throws SQLException {
        return dao.getById(id);
    }

    /** Нове бронювання завжди починається зі стану CREATED. */
    public void add(long editionId, long readerId, int waitingDays) throws SQLException {
        dao.add(fromInput(null, editionId, readerId, waitingDays,
                ReservationState.CREATED));
        LOG.info("Створено бронювання");
    }

    /** Звичайне редагування: фактори й індекс перераховуються, стан не змінюється. */
    public void update(long id, long editionId, long readerId, int waitingDays)
            throws SQLException {
        Reservation old = dao.getById(id);
        if (old == null) {
            throw new IllegalArgumentException("Бронювання не знайдено");
        }
        dao.update(fromInput(id, editionId, readerId, waitingDays, old.getState()));
        LOG.info("Оновлено бронювання");
    }

    public void delete(long id) throws SQLException {
        dao.delete(id);
        LOG.info("Видалено бронювання");
    }

    public void changeState(long id, ReservationState next) throws SQLException {
        Reservation current = dao.getById(id);
        if (current == null) {
            throw new IllegalArgumentException("Бронювання не знайдено");
        }
        if (!isAllowedTransition(current.getState(), next)) {
            LOG.warning("Недопустимий перехід стану: "
                    + current.getState() + " -> " + next);
            throw new IllegalArgumentException("Недопустимий перехід стану");
        }
        dao.updateState(id, next);
        LOG.info("Змінено стан бронювання: " + current.getState() + " -> " + next);
    }

    public static boolean isAllowedTransition(ReservationState from, ReservationState to) {
        return (from == ReservationState.CREATED && to == ReservationState.CONFIRMED)
                || (from == ReservationState.CONFIRMED && to == ReservationState.READY)
                || (from == ReservationState.READY && to == ReservationState.COMPLETED);
    }

    public static void validate(Reservation r) {
        if (r == null || r.getEditionId() <= 0 || r.getReaderId() <= 0) {
            throw new IllegalArgumentException(
                    "Некоректні ідентифікатори видання або читача");
        }
        if (r.getWaitingDays() < 0) {
            throw new IllegalArgumentException(
                    "Кількість діб очікування не може бути від'ємною");
        }
    }

    /** Збирає бронювання: перевіряє зв'язки та рахує F1, F2, F3 і I на сервері. */
    private Reservation fromInput(Long id, long editionId, long readerId,
                                  int waitingDays, ReservationState state)
            throws SQLException {
        validate(new Reservation(id, editionId, readerId, state, waitingDays, 0, 0, 0, 0));

        Edition edition = editionDAO.getById(editionId);
        if (edition == null) {
            throw new IllegalArgumentException("Видання не знайдено");
        }
        if (readerDAO.getById(readerId) == null) {
            throw new IllegalArgumentException("Читача не знайдено");
        }

        double f1 = PriorityCalculator.factor1(waitingDays);
        double f2 = edition.getDemandScore();
        double f3 = PriorityCalculator.factor3(
                edition.getTotalCopies(), edition.getAvailableCopies());
        double index = PriorityCalculator.calculate(f1, f2, f3);

        return new Reservation(id, editionId, readerId, state, waitingDays,
                f1, f2, f3, index);
    }
}

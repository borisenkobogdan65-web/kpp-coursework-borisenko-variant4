package ua.edu.nupp.kpp.server;

import javax.servlet.http.HttpServletRequest;

public class ReservationServlet extends JsonServlet {

    private final ReservationService service = new ReservationService();

    @Override
    protected Object list() throws Exception {
        return service.getAll();
    }

    /**
     * F1, F3 і індекс пріоритету клієнт не передає: їх рахує ReservationService.
     * Стан змінюється лише окремою дією transition.
     */
    @Override
    protected void handle(String action, HttpServletRequest req) throws Exception {
        switch (action) {
            case "add" -> service.add(
                    longParam(req, "editionId"),
                    longParam(req, "readerId"),
                    intParam(req, "waitingDays"));
            case "update" -> service.update(
                    longParam(req, "id"),
                    longParam(req, "editionId"),
                    longParam(req, "readerId"),
                    intParam(req, "waitingDays"));
            case "delete" -> service.delete(longParam(req, "id"));
            case "transition" -> service.changeState(
                    longParam(req, "id"),
                    parseState(text(req, "state")));
            default -> throw unknownAction(action);
        }
    }

    private static ReservationState parseState(String value) {
        try {
            return ReservationState.valueOf(value == null ? "" : value.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Невідомий стан бронювання");
        }
    }
}

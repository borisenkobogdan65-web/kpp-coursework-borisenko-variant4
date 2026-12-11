package ua.edu.nupp.kpp.server;

import javax.servlet.http.HttpServletRequest;

public class LoanServlet extends JsonServlet {

    private final LoanService service = new LoanService();

    @Override
    protected Object list() throws Exception {
        return service.getAll();
    }

    @Override
    protected void handle(String action, HttpServletRequest req) throws Exception {
        switch (action) {
            case "add" -> service.add(read(req, null));
            case "update" -> service.update(read(req, longParam(req, "id")));
            case "delete" -> service.delete(longParam(req, "id"));
            default -> throw unknownAction(action);
        }
    }

    private Loan read(HttpServletRequest req, Long id) {
        return new Loan(id,
                longParam(req, "reservationId"),
                text(req, "issueDate"),
                text(req, "dueDate"));
    }
}

package ua.edu.nupp.kpp.server;

import javax.servlet.http.HttpServletRequest;

public class ReaderServlet extends JsonServlet {

    private final ReaderService service = new ReaderService();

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

    private Reader read(HttpServletRequest req, Long id) {
        return new Reader(id,
                text(req, "cardNumber"),
                text(req, "fullName"),
                text(req, "email"));
    }
}

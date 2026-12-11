package ua.edu.nupp.kpp.server;

import javax.servlet.http.HttpServletRequest;

public class EditionServlet extends JsonServlet {

    private final EditionService service = new EditionService();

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

    private Edition read(HttpServletRequest req, Long id) {
        return new Edition(id,
                text(req, "title"),
                text(req, "author"),
                intParam(req, "publicationYear"),
                intParam(req, "totalCopies"),
                intParam(req, "availableCopies"),
                doubleParam(req, "demandScore"));
    }
}

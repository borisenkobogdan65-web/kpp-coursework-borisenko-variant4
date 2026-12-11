package ua.edu.nupp.kpp.server;

import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Спільна основа для Servlet: JSON-відповіді, розбір параметрів і відображення помилок.
 * GET повертає список, POST виконує дію з параметра action. SQL тут немає.
 */
public abstract class JsonServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(JsonServlet.class.getName());

    protected final ObjectMapper mapper = new ObjectMapper();

    /** Дані для GET-запиту. */
    protected abstract Object list() throws Exception;

    /** Обробка POST: add, update, delete та предметні дії. */
    protected abstract void handle(String action, HttpServletRequest req) throws Exception;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            writeJson(resp, HttpServletResponse.SC_OK, list());
        } catch (Exception e) {
            fail(resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // без цього Tomcat читає кирилицю з тіла запиту як ISO-8859-1
        req.setCharacterEncoding("UTF-8");
        try {
            String action = req.getParameter("action");
            if (action == null || action.isBlank()) {
                throw new IllegalArgumentException("Не вказано дію (action)");
            }
            handle(action, req);
            writeJson(resp, HttpServletResponse.SC_OK, Map.of("status", "ok"));
        } catch (Exception e) {
            fail(resp, e);
        }
    }

    protected void writeJson(HttpServletResponse resp, int status, Object data) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        mapper.writeValue(resp.getWriter(), data);
    }

    /** Предметні помилки та некоректні параметри — 400, усе інше — 500. */
    private void fail(HttpServletResponse resp, Exception e) throws IOException {
        if (e instanceof IllegalArgumentException) {
            LOG.log(Level.WARNING, "Відхилено запит: {0}", e.getMessage());
            String message = e.getMessage() == null ? "Некоректний запит" : e.getMessage();
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST, Map.of("error", message));
        } else {
            LOG.log(Level.SEVERE, "Внутрішня помилка сервера", e);
            writeJson(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    Map.of("error", "Внутрішня помилка сервера"));
        }
    }

    // ---- технічне перетворення рядків (правила предметної області лишаються в Service) ----

    protected static String text(HttpServletRequest req, String name) {
        return req.getParameter(name);
    }

    protected static long longParam(HttpServletRequest req, String name) {
        try {
            return Long.parseLong(required(req, name));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Параметр " + name + " має бути цілим числом");
        }
    }

    protected static int intParam(HttpServletRequest req, String name) {
        try {
            return Integer.parseInt(required(req, name));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Параметр " + name + " має бути цілим числом");
        }
    }

    protected static double doubleParam(HttpServletRequest req, String name) {
        try {
            return Double.parseDouble(required(req, name).replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Параметр " + name + " має бути числом");
        }
    }

    private static String required(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        if (v == null || v.isBlank()) {
            throw new IllegalArgumentException("Не вказано параметр " + name);
        }
        return v.trim();
    }

    protected static IllegalArgumentException unknownAction(String action) {
        return new IllegalArgumentException("Невідома дія: " + action);
    }
}

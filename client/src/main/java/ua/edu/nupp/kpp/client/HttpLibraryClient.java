package ua.edu.nupp.kpp.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Єдина точка зв'язку JavaFX із сервером: HTTP GET/POST і JSON.
 * Тут немає SQL та JDBC — база даних доступна лише через сервер.
 */
public class HttpLibraryClient {

    private static final String BASE = "http://localhost:8080/library-server";

    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    // ---------- Видання ----------

    public List<Edition> getEditions() {
        return Arrays.asList(read(get("/editions"), Edition[].class));
    }

    public void addEdition(Edition e) {
        post("/editions", editionParams("add", e));
    }

    public void updateEdition(Edition e) {
        Map<String, String> p = editionParams("update", e);
        p.put("id", String.valueOf(e.getId()));
        post("/editions", p);
    }

    public void deleteEdition(long id) {
        post("/editions", idParams("delete", id));
    }

    private Map<String, String> editionParams(String action, Edition e) {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("action", action);
        p.put("title", e.getTitle());
        p.put("author", e.getAuthor());
        p.put("publicationYear", String.valueOf(e.getPublicationYear()));
        p.put("totalCopies", String.valueOf(e.getTotalCopies()));
        p.put("availableCopies", String.valueOf(e.getAvailableCopies()));
        p.put("demandScore", String.valueOf(e.getDemandScore()));
        return p;
    }

    // ---------- Читачі ----------

    public List<Reader> getReaders() {
        return Arrays.asList(read(get("/readers"), Reader[].class));
    }

    public void addReader(Reader r) {
        post("/readers", readerParams("add", r));
    }

    public void updateReader(Reader r) {
        Map<String, String> p = readerParams("update", r);
        p.put("id", String.valueOf(r.getId()));
        post("/readers", p);
    }

    public void deleteReader(long id) {
        post("/readers", idParams("delete", id));
    }

    private Map<String, String> readerParams(String action, Reader r) {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("action", action);
        p.put("cardNumber", r.getCardNumber());
        p.put("fullName", r.getFullName());
        p.put("email", r.getEmail());
        return p;
    }

    // ---------- Бронювання ----------

    public List<Reservation> getReservations() {
        return Arrays.asList(read(get("/reservations"), Reservation[].class));
    }

    /** F1, F3 та індекс пріоритету сервер рахує сам. */
    public void addReservation(long editionId, long readerId, int waitingDays) {
        post("/reservations", reservationParams("add", editionId, readerId, waitingDays));
    }

    public void updateReservation(long id, long editionId, long readerId, int waitingDays) {
        Map<String, String> p = reservationParams("update", editionId, readerId, waitingDays);
        p.put("id", String.valueOf(id));
        post("/reservations", p);
    }

    public void deleteReservation(long id) {
        post("/reservations", idParams("delete", id));
    }

    /** Клієнт лише передає бажаний стан, допустимість переходу перевіряє сервер. */
    public void changeReservationState(long id, ReservationState state) {
        Map<String, String> p = idParams("transition", id);
        p.put("state", state.name());
        post("/reservations", p);
    }

    private Map<String, String> reservationParams(String action, long editionId,
                                                  long readerId, int waitingDays) {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("action", action);
        p.put("editionId", String.valueOf(editionId));
        p.put("readerId", String.valueOf(readerId));
        p.put("waitingDays", String.valueOf(waitingDays));
        return p;
    }

    // ---------- Видачі ----------

    public List<Loan> getLoans() {
        return Arrays.asList(read(get("/loans"), Loan[].class));
    }

    public void addLoan(Loan l) {
        post("/loans", loanParams("add", l));
    }

    public void updateLoan(Loan l) {
        Map<String, String> p = loanParams("update", l);
        p.put("id", String.valueOf(l.getId()));
        post("/loans", p);
    }

    public void deleteLoan(long id) {
        post("/loans", idParams("delete", id));
    }

    private Map<String, String> loanParams(String action, Loan l) {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("action", action);
        p.put("reservationId", String.valueOf(l.getReservationId()));
        p.put("issueDate", l.getIssueDate());
        p.put("dueDate", l.getDueDate());
        return p;
    }

    // ---------- HTTP ----------

    private Map<String, String> idParams(String action, long id) {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("action", action);
        p.put("id", String.valueOf(id));
        return p;
    }

    private String get(String path) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE + path))
                .GET()
                .build();
        return send(request);
    }

    /** Усі POST-запити (включно з delete) йдуть як application/x-www-form-urlencoded. */
    private String post(String endpoint, Map<String, String> params) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE + endpoint))
                .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(encode(params)))
                .build();
        return send(request);
    }

    private String encode(Map<String, String> params) {
        return params.entrySet().stream()
                .map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8) + "="
                        + URLEncoder.encode(e.getValue() == null ? "" : e.getValue(),
                        StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
    }

    private String send(HttpRequest request) {
        try {
            HttpResponse<String> response =
                    http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() >= 400) {
                throw new IllegalStateException(errorText(response.body()));
            }
            return response.body();
        } catch (IOException e) {
            throw new IllegalStateException("Не вдалося з'єднатися із сервером: " + BASE, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Запит до сервера перервано", e);
        }
    }

    /** Дістає текст із JSON {"error": "..."}; якщо формат інший — повертає тіло як є. */
    private String errorText(String body) {
        try {
            JsonNode node = mapper.readTree(body);
            if (node != null && node.hasNonNull("error")) {
                return node.get("error").asText();
            }
        } catch (JsonProcessingException ignored) {
            // тіло не є JSON — показуємо його як є
        }
        return body == null || body.isBlank() ? "Помилка сервера" : body;
    }

    private <T> T read(String json, Class<T> type) {
        try {
            return mapper.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Сервер повернув некоректний JSON", e);
        }
    }
}

package ua.edu.nupp.kpp.client;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.logging.Logger;

/**
 * JavaFX-клієнт. Працює з даними лише через HttpLibraryClient (HTTP/JSON),
 * до MySQL не підключається. Після кожної зміни таблиця перезавантажується із сервера.
 */
public class MainApp extends Application {

    private static final Logger LOG = Logger.getLogger(MainApp.class.getName());

    private final HttpLibraryClient api = new HttpLibraryClient();

    private final TableView<Edition> editionTable = new TableView<>();
    private final TableView<Reader> readerTable = new TableView<>();
    private final TableView<Reservation> reservationTable = new TableView<>();
    private final TableView<Loan> loanTable = new TableView<>();

    @Override
    public void start(Stage stage) {
        TabPane tabs = new TabPane(
                editionsTab(), readersTab(), reservationsTab(), loansTab());
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        stage.setTitle("Бібліотека: бронювання та видача видань");
        stage.setScene(new Scene(tabs, 1100, 680));
        stage.show();

        safe(this::refreshAll);
    }

    // ------------------------------------------------------------------ Видання

    private Tab editionsTab() {
        editionTable.getColumns().addAll(
                col("ID", "id"), col("Назва", "title"), col("Автор", "author"),
                col("Рік", "publicationYear"), col("Усього", "totalCopies"),
                col("Доступно", "availableCopies"), col("Попит F2", "demandScore"));

        TextField title = new TextField();
        TextField author = new TextField();
        TextField year = new TextField();
        TextField total = new TextField();
        TextField available = new TextField();
        TextField demand = new TextField();

        editionTable.getSelectionModel().selectedItemProperty().addListener((o, old, e) -> {
            if (e != null) {
                title.setText(e.getTitle());
                author.setText(e.getAuthor());
                year.setText(String.valueOf(e.getPublicationYear()));
                total.setText(String.valueOf(e.getTotalCopies()));
                available.setText(String.valueOf(e.getAvailableCopies()));
                demand.setText(String.valueOf(e.getDemandScore()));
            }
        });

        Button add = new Button("Додати");
        Button update = new Button("Змінити");
        Button delete = new Button("Видалити");
        Button refresh = new Button("Оновити");

        add.setOnAction(ev -> safe(() -> {
            api.addEdition(new Edition(null, title.getText(), author.getText(),
                    toInt(year, "Рік"), toInt(total, "Усього"),
                    toInt(available, "Доступно"), toDouble(demand, "Попит F2")));
            refreshEditions();
        }));
        update.setOnAction(ev -> safe(() -> {
            Edition sel = selected(editionTable);
            api.updateEdition(new Edition(sel.getId(), title.getText(), author.getText(),
                    toInt(year, "Рік"), toInt(total, "Усього"),
                    toInt(available, "Доступно"), toDouble(demand, "Попит F2")));
            refreshEditions();
        }));
        delete.setOnAction(ev -> safe(() -> {
            api.deleteEdition(selected(editionTable).getId());
            refreshEditions();
        }));
        refresh.setOnAction(ev -> safe(this::refreshEditions));

        return tab("Видання", editionTable,
                labeled("Назва", title), labeled("Автор", author), labeled("Рік", year),
                labeled("Усього", total), labeled("Доступно", available),
                labeled("Попит F2 (0–100)", demand),
                add, update, delete, refresh);
    }

    // ------------------------------------------------------------------ Читачі

    private Tab readersTab() {
        readerTable.getColumns().addAll(
                col("ID", "id"), col("Номер квитка", "cardNumber"),
                col("ПІБ", "fullName"), col("Email", "email"));

        TextField card = new TextField();
        TextField name = new TextField();
        TextField email = new TextField();

        readerTable.getSelectionModel().selectedItemProperty().addListener((o, old, r) -> {
            if (r != null) {
                card.setText(r.getCardNumber());
                name.setText(r.getFullName());
                email.setText(r.getEmail());
            }
        });

        Button add = new Button("Додати");
        Button update = new Button("Змінити");
        Button delete = new Button("Видалити");
        Button refresh = new Button("Оновити");

        add.setOnAction(ev -> safe(() -> {
            api.addReader(new Reader(null, card.getText(), name.getText(), email.getText()));
            refreshReaders();
        }));
        update.setOnAction(ev -> safe(() -> {
            Reader sel = selected(readerTable);
            api.updateReader(new Reader(sel.getId(), card.getText(), name.getText(), email.getText()));
            refreshReaders();
        }));
        delete.setOnAction(ev -> safe(() -> {
            api.deleteReader(selected(readerTable).getId());
            refreshReaders();
        }));
        refresh.setOnAction(ev -> safe(this::refreshReaders));

        return tab("Читачі", readerTable,
                labeled("Номер квитка", card), labeled("ПІБ", name), labeled("Email", email),
                add, update, delete, refresh);
    }

    // ------------------------------------------------------------------ Бронювання

    private Tab reservationsTab() {
        reservationTable.getColumns().addAll(
                col("ID", "id"), col("ID видання", "editionId"), col("ID читача", "readerId"),
                col("Стан", "state"), col("Очікування, діб", "waitingDays"),
                col("F1", "f1"), col("F2", "f2"), col("F3", "f3"),
                col("Індекс I", "priorityIndex"));

        TextField editionId = new TextField();
        TextField readerId = new TextField();
        TextField days = new TextField();
        ComboBox<ReservationState> state = new ComboBox<>(
                FXCollections.observableArrayList(ReservationState.values()));

        reservationTable.getSelectionModel().selectedItemProperty().addListener((o, old, r) -> {
            if (r != null) {
                editionId.setText(String.valueOf(r.getEditionId()));
                readerId.setText(String.valueOf(r.getReaderId()));
                days.setText(String.valueOf(r.getWaitingDays()));
                state.setValue(r.getState());
            }
        });

        Button add = new Button("Додати");
        Button update = new Button("Змінити");
        Button delete = new Button("Видалити");
        Button changeState = new Button("Змінити стан");
        Button refresh = new Button("Оновити");

        // F1, F3 та індекс I рахує сервер, користувач їх не вводить
        add.setOnAction(ev -> safe(() -> {
            api.addReservation(toLong(editionId, "ID видання"),
                    toLong(readerId, "ID читача"), toInt(days, "Очікування"));
            refreshReservations();
        }));
        update.setOnAction(ev -> safe(() -> {
            Reservation sel = selected(reservationTable);
            api.updateReservation(sel.getId(), toLong(editionId, "ID видання"),
                    toLong(readerId, "ID читача"), toInt(days, "Очікування"));
            refreshReservations();
        }));
        delete.setOnAction(ev -> safe(() -> {
            api.deleteReservation(selected(reservationTable).getId());
            refreshAll();
        }));
        changeState.setOnAction(ev -> safe(() -> {
            Reservation sel = selected(reservationTable);
            ReservationState next = state.getValue();
            if (next == null) {
                throw new IllegalArgumentException("Виберіть новий стан");
            }
            api.changeReservationState(sel.getId(), next);
            refreshReservations();
        }));
        refresh.setOnAction(ev -> safe(this::refreshReservations));

        return tab("Бронювання", reservationTable,
                labeled("ID видання", editionId), labeled("ID читача", readerId),
                labeled("Очікування, діб", days), labeled("Новий стан", state),
                add, update, delete, changeState, refresh);
    }

    // ------------------------------------------------------------------ Видачі

    private Tab loansTab() {
        loanTable.getColumns().addAll(
                col("ID", "id"), col("ID бронювання", "reservationId"),
                col("Дата видачі", "issueDate"), col("Дата повернення", "dueDate"));

        TextField reservationId = new TextField();
        TextField issue = new TextField();
        TextField due = new TextField();
        issue.setPromptText("рррр-мм-дд");
        due.setPromptText("рррр-мм-дд");

        loanTable.getSelectionModel().selectedItemProperty().addListener((o, old, l) -> {
            if (l != null) {
                reservationId.setText(String.valueOf(l.getReservationId()));
                issue.setText(l.getIssueDate());
                due.setText(l.getDueDate());
            }
        });

        Button add = new Button("Додати");
        Button update = new Button("Змінити");
        Button delete = new Button("Видалити");
        Button refresh = new Button("Оновити");

        add.setOnAction(ev -> safe(() -> {
            api.addLoan(new Loan(null, toLong(reservationId, "ID бронювання"),
                    issue.getText(), due.getText()));
            refreshLoans();
        }));
        update.setOnAction(ev -> safe(() -> {
            Loan sel = selected(loanTable);
            api.updateLoan(new Loan(sel.getId(), toLong(reservationId, "ID бронювання"),
                    issue.getText(), due.getText()));
            refreshLoans();
        }));
        delete.setOnAction(ev -> safe(() -> {
            api.deleteLoan(selected(loanTable).getId());
            refreshLoans();
        }));
        refresh.setOnAction(ev -> safe(this::refreshLoans));

        return tab("Видачі", loanTable,
                labeled("ID бронювання", reservationId), labeled("Дата видачі", issue),
                labeled("Дата повернення", due),
                add, update, delete, refresh);
    }

    // ------------------------------------------------------------------ refresh

    private void refreshEditions() {
        editionTable.setItems(FXCollections.observableArrayList(api.getEditions()));
    }

    private void refreshReaders() {
        readerTable.setItems(FXCollections.observableArrayList(api.getReaders()));
    }

    private void refreshReservations() {
        reservationTable.setItems(FXCollections.observableArrayList(api.getReservations()));
    }

    private void refreshLoans() {
        loanTable.setItems(FXCollections.observableArrayList(api.getLoans()));
    }

    private void refreshAll() {
        refreshEditions();
        refreshReaders();
        refreshReservations();
        refreshLoans();
    }

    // ------------------------------------------------------------------ допоміжне

    private <S, T> TableColumn<S, T> col(String title, String property) {
        TableColumn<S, T> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(property));
        c.setPrefWidth(130);
        return c;
    }

    private Tab tab(String title, TableView<?> table, javafx.scene.Node... formNodes) {
        FlowPane form = new FlowPane(10, 10);
        form.getChildren().addAll(formNodes);
        VBox box = new VBox(12, table, form);
        box.setPadding(new Insets(12));
        VBox.setVgrow(table, Priority.ALWAYS);
        return new Tab(title, box);
    }

    private VBox labeled(String label, Control control) {
        return new VBox(3, new Label(label), control);
    }

    private <T> T selected(TableView<T> table) {
        T item = table.getSelectionModel().getSelectedItem();
        if (item == null) {
            throw new IllegalArgumentException("Виберіть запис");
        }
        return item;
    }

    private long toLong(TextField f, String name) {
        try {
            return Long.parseLong(f.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле «" + name + "» має бути цілим числом");
        }
    }

    private int toInt(TextField f, String name) {
        try {
            return Integer.parseInt(f.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле «" + name + "» має бути цілим числом");
        }
    }

    private double toDouble(TextField f, String name) {
        try {
            return Double.parseDouble(f.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле «" + name + "» має бути числом");
        }
    }

    private void safe(Runnable action) {
        try {
            action.run();
        } catch (Exception e) {
            LOG.warning(e.getMessage());
            showError(e);
        }
    }

    private void showError(Exception e) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Помилка");
        alert.setHeaderText(null);
        alert.setContentText(e.getMessage() == null ? e.toString() : e.getMessage());
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

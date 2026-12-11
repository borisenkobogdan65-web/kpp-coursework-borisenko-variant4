package ua.edu.nupp.kpp.client;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Початок CSV-імпорту (етап III): послідовне читання editions.csv без Task і ProgressBar.
 * Беремо перший рядок даних, будуємо клієнтську модель і передаємо її серверу через HTTP.
 * Фоновий імпорт усіх рядків з'явиться на етапі IV.
 */
public class CsvImportStart {

    private static final Path CSV = Path.of("sample-data", "editions.csv");
    private static final int COLUMNS = 6;

    /** Розбирає один рядок: title;author;publication_year;total_copies;available_copies;demand_score */
    public static Edition parseLine(String line) {
        String[] p = line.split(";", -1);
        if (p.length != COLUMNS) {
            throw new IllegalArgumentException(
                    "Очікується " + COLUMNS + " полів, а в рядку їх " + p.length + ": " + line);
        }
        try {
            return new Edition(null,
                    p[0].trim(),
                    p[1].trim(),
                    Integer.parseInt(p[2].trim()),
                    Integer.parseInt(p[3].trim()),
                    Integer.parseInt(p[4].trim()),
                    Double.parseDouble(p[5].trim().replace(',', '.')));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некоректне число в рядку: " + line);
        }
    }

    /** Повертає перший рядок даних (заголовок пропускається) або null, якщо даних немає. */
    public static Edition readFirst(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).replace("\uFEFF", "");
            if (!line.isBlank()) {
                return parseLine(line);
            }
        }
        return null;
    }

    /** Запускати з каталогу client (так працює відносний шлях sample-data). */
    public static void main(String[] args) throws IOException {
        Edition e = readFirst(CSV);
        if (e == null) {
            System.out.println("У файлі " + CSV + " немає рядків даних.");
            return;
        }
        new HttpLibraryClient().addEdition(e);
        System.out.println("Передано серверу: " + e.getTitle() + " (" + e.getAuthor() + ")");
    }
}

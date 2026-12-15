package ru.edu.pr10;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** Построчная загрузка бронирований из CSV (room;start;end) через BookingService. */
public class BookingCsvImporter {

    private final BookingService service;

    public BookingCsvImporter(BookingService service) {
        this.service = service;
    }

    /** Возвращает по одной строке-результату на каждую строку данных. */
    public List<String> importFile(Path file, LocalDateTime now) throws IOException {
        List<String> report = new ArrayList<>();
        List<String> lines = Files.readAllLines(file);
        for (int i = 1; i < lines.size(); i++) { // строка 0 — заголовок
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            report.add("строка " + (i + 1) + ": " + importLine(line, "csv-" + i, now));
        }
        return report;
    }

    private String importLine(String line, String id, LocalDateTime now) {
        String[] p = line.split(";", -1);
        if (p.length != 3) {
            return "ОШИБКА формата (ожидалось 3 поля)";
        }
        try {
            Booking b = service.book(id, p[0].trim(), LocalDateTime.parse(p[1].trim()),
                    LocalDateTime.parse(p[2].trim()), now);
            return "OK " + b.id();
        } catch (DateTimeParseException e) {
            return "ОШИБКА формата даты: " + e.getParsedString();
        } catch (BookingConflictException e) {
            return "КОНФЛИКТ с " + e.conflictingId();
        } catch (InvalidBookingException e) {
            return "ОШИБКА данных: " + e.getMessage();
        }
    }
}

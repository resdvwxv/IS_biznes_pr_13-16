package ru.edu.pr10;

import java.nio.file.Path;
import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) throws Exception {
        Path file = Path.of(args.length > 0 ? args[0] : "data/sample.csv");
        // "Сейчас" передаётся явно, чтобы результат не зависел от даты запуска.
        LocalDateTime now = args.length > 1 ? LocalDateTime.parse(args[1]) : LocalDateTime.parse("2026-09-30T09:00");
        BookingService service = new BookingService(new BookingRepository());
        new BookingCsvImporter(service).importFile(file, now).forEach(System.out::println);
    }
}

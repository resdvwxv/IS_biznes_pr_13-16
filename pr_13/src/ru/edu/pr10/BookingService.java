package ru.edu.pr10;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

/** Сценарии бронирования: проверка интервала, поиск конфликтов, создание брони. */
public class BookingService {

    private final BookingRepository repo;

    public BookingService(BookingRepository r) {
        repo = r;
    }

    /**
     * Создаёт и сохраняет бронирование.
     *
     * @throws InvalidBookingException  если данные или границы времени некорректны
     * @throws BookingConflictException если интервал конфликтует с существующей бронью
     */
    public Booking book(String id, String room, LocalDateTime start, LocalDateTime end, LocalDateTime now) {
        requireText(id, "id");
        requireText(room, "комната");
        if (now == null) {
            throw new InvalidBookingException("не задано текущее время");
        }
        validateInterval(start, end);
        if (start.isBefore(now)) {
            throw new InvalidBookingException("бронирование в прошлом: " + start + " < " + now);
        }
        Optional<Booking> conflict = findConflict(room, start, end);
        if (conflict.isPresent()) {
            throw new BookingConflictException(conflict.get().id());
        }
        Booking booking = new Booking(id, room, start, end);
        repo.save(booking);
        return booking;
    }

    /** Проверяет доступность интервала. Репозиторий не изменяет. */
    public boolean isAvailable(String room, LocalDateTime start, LocalDateTime end) {
        requireText(room, "комната");
        validateInterval(start, end);
        return findConflict(room, start, end).isEmpty();
    }

    /**
     * Конфликт, если интервалы пересекаются хотя бы на величину буфера:
     * startA < endB + buffer и startB < endA + buffer.
     * Зазор ровно в размер буфера конфликтом не является.
     */
    boolean overlaps(Booking b, LocalDateTime start, LocalDateTime end) {
        return start.isBefore(b.end().plus(BookingRules.BUFFER))
                && b.start().isBefore(end.plus(BookingRules.BUFFER));
    }

    private Optional<Booking> findConflict(String room, LocalDateTime start, LocalDateTime end) {
        return repo.findByRoom(room).stream().filter(b -> overlaps(b, start, end)).findFirst();
    }

    private void validateInterval(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new InvalidBookingException("не заданы границы интервала");
        }
        if (!end.isAfter(start)) {
            throw new InvalidBookingException("окончание должно быть строго позже начала");
        }
        Duration d = Duration.between(start, end);
        if (d.compareTo(BookingRules.MIN_DURATION) < 0 || d.compareTo(BookingRules.MAX_DURATION) > 0) {
            throw new InvalidBookingException("длительность " + d.toMinutes() + " мин вне диапазона "
                    + BookingRules.MIN_DURATION.toMinutes() + ".." + BookingRules.MAX_DURATION.toMinutes() + " мин");
        }
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new InvalidBookingException("пустое значение: " + name);
        }
    }
}

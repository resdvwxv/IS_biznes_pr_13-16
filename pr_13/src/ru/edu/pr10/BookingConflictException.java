package ru.edu.pr10;

/** Интервал конфликтует с существующим бронированием (с учётом буфера). */
public class BookingConflictException extends RuntimeException {

    private final String conflictingId;

    public BookingConflictException(String conflictingId) {
        super("Конфликт с бронированием " + conflictingId);
        this.conflictingId = conflictingId;
    }

    public String conflictingId() {
        return conflictingId;
    }
}

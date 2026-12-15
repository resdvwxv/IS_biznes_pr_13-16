package ru.edu.pr10;

/** Некорректные входные данные: пустые значения, неверные границы, длительность, прошлое. */
public class InvalidBookingException extends IllegalArgumentException {
    public InvalidBookingException(String message) {
        super(message);
    }
}

package ru.edu.pr10;

import java.time.Duration;

/**
 * Единственное место, где заданы пороговые значения правил бронирования.
 * Вариант 6: буфер между бронированиями = 35 минут.
 */
public final class BookingRules {

    public static final Duration MIN_DURATION = Duration.ofMinutes(15);
    public static final Duration MAX_DURATION = Duration.ofHours(8);
    /** Минимальный зазор между окончанием одной брони и началом другой в той же комнате. */
    public static final Duration BUFFER = Duration.ofMinutes(35);

    private BookingRules() {
    }
}

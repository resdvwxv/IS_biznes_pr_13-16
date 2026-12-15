package ru.edu.pr11;

/**
 * Единственное место, где заданы пороги и коэффициенты премии.
 * Вариант 6: ограничение максимальной премии = 35 000.
 */
public final class BonusRules {

    /** Максимальная премия (вариант 6). */
    public static final double MAX_BONUS = 35_000;

    /** Начиная с этого KPI (включительно) действует повышенный коэффициент. */
    public static final double KPI_THRESHOLD = 80.0;
    public static final double BASE_RATE = 0.05;
    public static final double HIGH_KPI_RATE = 0.15;

    public static final int MAX_RATING = 5;
    public static final double TOP_RATING_EXTRA = 0.05;

    /** Надбавка за стаж действует при стаже строго больше этого значения. */
    public static final int SENIORITY_YEARS = 5;
    public static final double SENIORITY_EXTRA = 0.02;

    private BonusRules() {
    }
}

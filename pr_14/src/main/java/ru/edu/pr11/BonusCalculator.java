package ru.edu.pr11;

public class BonusCalculator {

    /**
     * Рассчитывает премию: ставка по KPI + надбавки за рейтинг и стаж, не более BonusRules.MAX_BONUS.
     *
     * @throws IllegalArgumentException если данные отсутствуют или некорректны
     */
    public double calculate(EmployeePerformance p) {
        validate(p);
        double rate = p.kpiPercent() >= BonusRules.KPI_THRESHOLD ? BonusRules.HIGH_KPI_RATE : BonusRules.BASE_RATE;
        if (p.rating() == BonusRules.MAX_RATING) rate += BonusRules.TOP_RATING_EXTRA;
        if (p.years() > BonusRules.SENIORITY_YEARS) rate += BonusRules.SENIORITY_EXTRA;
        return Math.min(p.salary() * rate, BonusRules.MAX_BONUS);
    }

    private void validate(EmployeePerformance p) {
        if (p == null) {
            throw new IllegalArgumentException("нет данных сотрудника");
        }
        if (!Double.isFinite(p.salary()) || p.salary() < 0) {
            throw new IllegalArgumentException("некорректная зарплата: " + p.salary());
        }
        if (!Double.isFinite(p.kpiPercent()) || p.kpiPercent() < 0) {
            throw new IllegalArgumentException("некорректный KPI: " + p.kpiPercent());
        }
        if (p.rating() < 0 || p.rating() > BonusRules.MAX_RATING) {
            throw new IllegalArgumentException("рейтинг вне диапазона 0.." + BonusRules.MAX_RATING + ": " + p.rating());
        }
        if (p.years() < 0) {
            throw new IllegalArgumentException("некорректный стаж: " + p.years());
        }
    }
}

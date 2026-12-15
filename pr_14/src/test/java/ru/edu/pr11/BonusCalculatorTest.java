package ru.edu.pr11;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BonusCalculatorTest {

    private static final double DELTA = 1e-6;

    private BonusCalculator calc;

    /** Каждый тест получает свой экземпляр: порядок запуска не влияет на результат. */
    @BeforeEach
    void setUp() {
        calc = new BonusCalculator();
    }

    private double bonus(double salary, double kpi, int rating, int years) {
        return calc.calculate(new EmployeePerformance(salary, kpi, rating, years));
    }

    // ---- типовое значение ----

    @Test
    void typicalHighKpi() {
        // Arrange + Act
        double result = bonus(100_000, 85, 4, 2);
        // Assert
        assertEquals(15_000, result, DELTA);
    }

    // ---- граничные значения ----

    @Test
    void boundaryAtEightyPercent() {
        assertEquals(5_000, bonus(100_000, 79.99, 4, 2), DELTA);
        assertEquals(15_000, bonus(100_000, 80.00, 4, 2), DELTA);
    }

    @Test
    void seniorityBoundaryFiveAndSixYears() {
        assertEquals(5_000, bonus(100_000, 50, 4, 5), DELTA);
        assertEquals(7_000, bonus(100_000, 50, 4, 6), DELTA);
    }

    @Test
    void maxBonusIsCapped() {
        assertEquals(BonusRules.MAX_BONUS, bonus(200_000, 100, 5, 6), DELTA);
    }

    @Test
    void bonusExactlyAtCapIsNotReduced() {
        double salary = BonusRules.MAX_BONUS / BonusRules.BASE_RATE;
        assertEquals(BonusRules.MAX_BONUS, bonus(salary, 50, 4, 0), DELTA);
    }

    @Test
    void bonusJustBelowCapIsUnchanged() {
        assertEquals(34_950, bonus(699_000, 50, 4, 0), DELTA);
    }

    @Test
    void zeroSalaryGivesZeroBonus() {
        assertEquals(0, bonus(0, 90, 5, 10), DELTA);
    }

    // ---- надбавки ----

    @Test
    void topRatingAddsFivePercent() {
        assertEquals(10_000, bonus(100_000, 50, 5, 0), DELTA);
    }

    @Test
    void allExtrasAreSummed() {
        assertEquals(22_000, bonus(100_000, 100, 5, 6), DELTA);
    }

    // ---- некорректные значения (assertThrows) ----

    @Test
    void negativeSalaryMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> bonus(-1, 50, 4, 2));
    }

    @Test
    void negativeKpiMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> bonus(100_000, -1, 4, 2));
    }

    @Test
    void negativeRatingMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> bonus(100_000, 50, -1, 2));
    }

    @Test
    void ratingAboveMaximumMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> bonus(100_000, 50, 6, 2));
    }

    @Test
    void negativeYearsMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> bonus(100_000, 50, 4, -1));
    }

    @Test
    void nanKpiMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> bonus(100_000, Double.NaN, 4, 2));
    }

    @Test
    void missingDataMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> calc.calculate(null));
    }

    // ---- параметризованный тест ----

    @ParameterizedTest(name = "salary={0} kpi={1} rating={2} years={3} -> {4}")
    @CsvSource({
            "100000, 79.99, 4, 2, 5000",
            "100000, 80.00, 4, 2, 15000",
            "100000, 100,   5, 6, 22000",
            "100000, 0,     1, 0, 5000",
            "50000,  80,    5, 6, 11000"
    })
    void bonusByTable(double salary, double kpi, int rating, int years, double expected) {
        assertEquals(expected, bonus(salary, kpi, rating, years), DELTA);
    }
}

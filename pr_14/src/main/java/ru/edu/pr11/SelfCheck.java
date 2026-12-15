package ru.edu.pr11;

public class SelfCheck {

    private static int failed = 0;
    private static int total = 0;
    private static final BonusCalculator CALC = new BonusCalculator();

    private static void expect(String name, double salary, double kpi, int rating, int years, double expected) {
        total++;
        try {
            double actual = CALC.calculate(new EmployeePerformance(salary, kpi, rating, years));
            if (Math.abs(actual - expected) < 1e-6) {
                System.out.println("ok   " + name + " = " + actual);
            } else {
                failed++;
                System.out.println("FAIL " + name + ": ожидалось " + expected + ", получено " + actual);
            }
        } catch (RuntimeException e) {
            failed++;
            System.out.println("FAIL " + name + ": исключение " + e.getMessage());
        }
    }

    private static void expectRejected(String name, EmployeePerformance p) {
        total++;
        try {
            CALC.calculate(p);
            failed++;
            System.out.println("FAIL " + name + ": ошибка не выброшена");
        } catch (IllegalArgumentException e) {
            System.out.println("ok   " + name + " отклонено: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        expect("типовое значение", 100_000, 85, 4, 2, 15_000);
        expect("KPI 79.99 (нижнее правило)", 100_000, 79.99, 4, 2, 5_000);
        expect("KPI 80.00 (повышенное правило)", 100_000, 80.00, 4, 2, 15_000);
        expect("стаж 5 — без надбавки", 100_000, 50, 4, 5, 5_000);
        expect("стаж 6 — надбавка", 100_000, 50, 4, 6, 7_000);
        expect("рейтинг 5 — надбавка", 100_000, 50, 5, 0, 10_000);
        expect("все надбавки", 100_000, 100, 5, 6, 22_000);
        expect("зарплата 0", 0, 90, 5, 10, 0);
        expect("лимит: превышение обрезается", 200_000, 100, 5, 6, BonusRules.MAX_BONUS);
        expect("лимит: ровно на границе", BonusRules.MAX_BONUS / BonusRules.BASE_RATE, 50, 4, 0, BonusRules.MAX_BONUS);
        expect("лимит: чуть ниже границы", 699_000, 50, 4, 0, 34_950);
        expectRejected("отрицательная зарплата", new EmployeePerformance(-1, 50, 4, 2));
        expectRejected("отрицательный KPI (sample.csv)", new EmployeePerformance(100_000, -1, 4, 2));
        expectRejected("отрицательный рейтинг", new EmployeePerformance(100_000, 50, -1, 2));
        expectRejected("рейтинг выше 5", new EmployeePerformance(100_000, 50, 6, 2));
        expectRejected("отрицательный стаж", new EmployeePerformance(100_000, 50, 4, -1));
        expectRejected("KPI = NaN", new EmployeePerformance(100_000, Double.NaN, 4, 2));
        expectRejected("отсутствующие данные (null)", null);

        System.out.println(failed == 0 ? "PASS (" + total + " проверок)" : "FAIL (" + failed + " из " + total + ")");
        if (failed != 0) {
            System.exit(1);
        }
    }
}

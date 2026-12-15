package ru.edu.pr10;

import java.time.LocalDateTime;
import java.util.function.Supplier;

public class SelfCheck {

    private static int failed = 0;
    private static int total = 0;
    private static final LocalDateTime NOW = LocalDateTime.parse("2026-09-30T09:00");

    private static LocalDateTime t(String s) {
        return LocalDateTime.parse(s);
    }

    private static void check(String name, boolean cond) {
        total++;
        if (!cond) {
            failed++;
            System.out.println("FAIL " + name);
        } else {
            System.out.println("ok   " + name);
        }
    }

    private static boolean throwsInvalid(Runnable r) {
        try {
            r.run();
            return false;
        } catch (InvalidBookingException e) {
            return true;
        }
    }

    private static BookingService base() {
        BookingService s = new BookingService(new BookingRepository());
        s.book("A", "R1", t("2026-10-01T10:00"), t("2026-10-01T11:00"), NOW);
        return s;
    }

    public static void main(String[] args) {
        try {
            run();
        } catch (Exception e) {
            failed++;
            System.out.println("FAIL exception " + e);
        }
        System.out.println(failed == 0 ? "PASS (" + total + " проверок)" : "FAIL (" + failed + " из " + total + ")");
        if (failed != 0) {
            System.exit(1);
        }
    }

    private static void run() {
        BookingService s = base();

        // Корректное типовое значение
        check("типовое: свободная комната", s.isAvailable("R2", t("2026-10-01T10:00"), t("2026-10-01T11:00")));
        check("типовое: другая комната не мешает",
                s.book("B", "R2", t("2026-10-01T10:00"), t("2026-10-01T11:00"), NOW).id().equals("B"));

        // Буфер 35 минут (вариант 6)
        check("буфер: старт вплотную к концу — конфликт",
                !s.isAvailable("R1", t("2026-10-01T11:00"), t("2026-10-01T12:00")));
        check("буфер: зазор 34 мин — конфликт",
                !s.isAvailable("R1", t("2026-10-01T11:34"), t("2026-10-01T12:34")));
        check("буфер: зазор ровно 35 мин — свободно",
                s.isAvailable("R1", t("2026-10-01T11:35"), t("2026-10-01T12:35")));
        check("буфер: окончание за 34 мин до начала — конфликт",
                !s.isAvailable("R1", t("2026-10-01T08:26"), t("2026-10-01T09:26")));
        check("буфер: окончание ровно за 35 мин до начала — свободно",
                s.isAvailable("R1", t("2026-10-01T08:25"), t("2026-10-01T09:25")));
        check("пересечение внутри", !s.isAvailable("R1", t("2026-10-01T10:15"), t("2026-10-01T10:45")));
        check("пересечение охватом", !s.isAvailable("R1", t("2026-10-01T09:00"), t("2026-10-01T12:00")));

        // Нижняя/верхняя граница длительности
        check("длительность 14 мин — ошибка", throwsInvalid(() ->
                s.isAvailable("R9", t("2026-10-01T10:00"), t("2026-10-01T10:14"))));
        check("длительность 15 мин — ок", s.isAvailable("R9", t("2026-10-01T10:00"), t("2026-10-01T10:15")));
        check("длительность 8 ч — ок", s.isAvailable("R9", t("2026-10-01T10:00"), t("2026-10-01T18:00")));
        check("длительность 8 ч 1 мин — ошибка", throwsInvalid(() ->
                s.isAvailable("R9", t("2026-10-01T10:00"), t("2026-10-01T18:01"))));

        // Порядок границ
        check("end == start — ошибка", throwsInvalid(() ->
                s.isAvailable("R9", t("2026-10-01T10:00"), t("2026-10-01T10:00"))));
        check("end < start — ошибка", throwsInvalid(() ->
                s.isAvailable("R9", t("2026-10-01T11:00"), t("2026-10-01T10:00"))));

        // Пустые значения
        check("null start — ошибка", throwsInvalid(() -> s.isAvailable("R1", null, t("2026-10-01T10:00"))));
        check("null end — ошибка", throwsInvalid(() -> s.isAvailable("R1", t("2026-10-01T10:00"), null)));
        check("пустая комната — ошибка", throwsInvalid(() ->
                s.book("X", " ", t("2026-10-01T10:00"), t("2026-10-01T11:00"), NOW)));
        check("null now — ошибка", throwsInvalid(() ->
                s.book("X", "R5", t("2026-10-01T10:00"), t("2026-10-01T11:00"), null)));

        // Прошлое относительно now
        check("start в прошлом — ошибка", throwsInvalid(() ->
                s.book("X", "R5", t("2026-09-30T08:59"), t("2026-09-30T10:00"), NOW)));
        check("start == now — ок",
                s.book("N", "R5", t("2026-09-30T09:00"), t("2026-09-30T10:00"), NOW).id().equals("N"));

        // Переход через полночь
        BookingService m = new BookingService(new BookingRepository());
        m.book("M1", "R1", t("2026-10-01T23:00"), t("2026-10-02T01:00"), NOW);
        check("полночь: длительность 2 ч", java.time.Duration.between(t("2026-10-01T23:00"), t("2026-10-02T01:00")).toMinutes() == 120);
        check("полночь: 01:00 следующего дня + буфер — конфликт",
                !m.isAvailable("R1", t("2026-10-02T01:00"), t("2026-10-02T02:00")));
        check("полночь: 01:35 — свободно", m.isAvailable("R1", t("2026-10-02T01:35"), t("2026-10-02T02:35")));
        check("полночь: те же часы, другой день — свободно",
                m.isAvailable("R1", t("2026-10-03T23:00"), t("2026-10-04T01:00")));

        // Конфликт при book и неизменность репозитория
        BookingRepository repo = new BookingRepository();
        BookingService s2 = new BookingService(repo);
        s2.book("A", "R1", t("2026-10-01T10:00"), t("2026-10-01T11:00"), NOW);
        s2.isAvailable("R1", t("2026-10-01T14:00"), t("2026-10-01T15:00"));
        check("isAvailable не меняет репозиторий", repo.findByRoom("R1").size() == 1);
        String conflictId = null;
        try {
            s2.book("B", "R1", t("2026-10-01T10:30"), t("2026-10-01T11:30"), NOW);
        } catch (BookingConflictException e) {
            conflictId = e.conflictingId();
        }
        check("book: конфликт возвращает id брони A", "A".equals(conflictId));
        check("book: конфликтная бронь не сохранена", repo.findByRoom("R1").size() == 1);
        check("повтор той же брони — конфликт", !s2.isAvailable("R1", t("2026-10-01T10:00"), t("2026-10-01T11:00")));
    }
}

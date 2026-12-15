package ru.edu.pr12;

public class SelfCheck {

    private static int failed = 0;
    private static int total = 0;

    private static void check(String name, boolean cond) {
        total++;
        if (cond) {
            System.out.println("ok   " + name);
        } else {
            failed++;
            System.out.println("FAIL " + name);
        }
    }

    private static NotificationResult send(NotificationService s, ChannelType t, String to, String msg) {
        return s.notify(new NotificationRequest(t, to, msg));
    }

    private static String digits(int n) {
        return "+" + "9".repeat(n);
    }

    public static void main(String[] args) {
        NotificationService s = new NotificationService(new ChannelFactory());

        // типовые значения (sample.csv)
        check("email: типовое", send(s, ChannelType.EMAIL, "user@example.com", "Meeting moved").success());
        check("sms: типовое", send(s, ChannelType.SMS, "+79990000000", "Code 1234").success());
        check("internal: типовое", send(s, ChannelType.INTERNAL, "u-100", "Task updated").success());

        // валидация адресата в самом канале
        check("email без @ отклоняется", "invalid recipient".equals(send(s, ChannelType.EMAIL, "user.example.com", "x").details()));
        check("email без домена отклоняется", !send(s, ChannelType.EMAIL, "user@", "x").success());
        check("sms без + отклоняется", !send(s, ChannelType.SMS, "79990000000", "x").success());
        check("sms: 9 цифр — отклоняется", !send(s, ChannelType.SMS, digits(9), "x").success());
        check("sms: 10 цифр — принимается", send(s, ChannelType.SMS, digits(10), "x").success());
        check("sms: 15 цифр — принимается", send(s, ChannelType.SMS, digits(15), "x").success());
        check("sms: 16 цифр — отклоняется", !send(s, ChannelType.SMS, digits(16), "x").success());
        check("sms: буквы в номере — отклоняется", !send(s, ChannelType.SMS, "+7999abc0000", "x").success());

        // пустые и отсутствующие значения — контролируемая ошибка
        check("null запрос", "invalid request".equals(s.notify(null).details()));
        check("null тип", !send(s, null, "u-100", "x").success());
        check("null адресат", !send(s, ChannelType.INTERNAL, null, "x").success());
        check("пустой адресат", !send(s, ChannelType.INTERNAL, "  ", "x").success());
        check("пустое сообщение", !send(s, ChannelType.EMAIL, "user@example.com", " ").success());

        // вариант 6: резервный канал, граница длины SMS = 35
        String m35 = "x".repeat(NotificationRules.SMS_MAX_LENGTH);
        String m36 = "x".repeat(NotificationRules.SMS_MAX_LENGTH + 1);
        NotificationResult r35 = send(s, ChannelType.SMS, "+79990000000", m35);
        NotificationResult r36 = send(s, ChannelType.SMS, "+79990000000", m36);
        check("sms 35 символов — по основному каналу", r35.success() && r35.details().startsWith("sms"));
        check("sms 36 символов — через резервный канал", r36.success() && r36.details().startsWith("fallback INTERNAL"));
        check("email: резерв не нужен", send(s, ChannelType.EMAIL, "user@example.com", m36).details().startsWith("email"));
        check("неверный адресат не уходит в резерв", "invalid recipient".equals(send(s, ChannelType.SMS, "bad", m36).details()));

        NotificationService noFallback = new NotificationService(new ChannelFactory(), FallbackPolicy.none());
        check("без политики резерва: 36 символов — ошибка", !send(noFallback, ChannelType.SMS, "+79990000000", m36).success());

        // тестируемость: подмена фабрики; резервный канал тоже недоступен
        ChannelFactory broken = new ChannelFactory() {
            @Override
            public NotificationChannel get(ChannelType t) {
                if (t == ChannelType.INTERNAL) {
                    return new NotificationChannel() {
                        public boolean supports(NotificationRequest r) { return true; }
                        public NotificationResult send(NotificationRequest r) { return new NotificationResult(false, "down"); }
                    };
                }
                return super.get(t);
            }
        };
        NotificationResult both = send(new NotificationService(broken), ChannelType.SMS, "+79990000000", m36);
        check("основной и резервный не работают — ошибка без зацикливания", !both.success() && both.details().contains("down"));
        check("резервный = основной — повторной отправки нет",
                !send(new NotificationService(new ChannelFactory(), new FallbackPolicy(ChannelType.SMS)),
                        ChannelType.SMS, "+79990000000", m36).success());

        // фабрика
        check("фабрика: null тип — ошибка", throwsIllegal(() -> new ChannelFactory().get(null)));
        check("фабрика: типы дают разные каналы", new ChannelFactory().get(ChannelType.EMAIL) instanceof EmailChannel
                && new ChannelFactory().get(ChannelType.SMS) instanceof SmsChannel);

        System.out.println(failed == 0 ? "PASS (" + total + " проверок)" : "FAIL (" + failed + " из " + total + ")");
        if (failed != 0) {
            System.exit(1);
        }
    }

    private static boolean throwsIllegal(Runnable r) {
        try {
            r.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }
}

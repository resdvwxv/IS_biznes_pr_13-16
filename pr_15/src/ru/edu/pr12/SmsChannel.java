package ru.edu.pr12;

import java.util.regex.Pattern;

public class SmsChannel implements NotificationChannel {

    /** Номер в международном формате: + и от 10 до 15 цифр. */
    private static final Pattern PHONE = Pattern.compile("^\\+\\d{10,15}$");

    public boolean supports(NotificationRequest r) {
        return r.recipient() != null && PHONE.matcher(r.recipient().trim()).matches();
    }

    public NotificationResult send(NotificationRequest r) {
        if (r.message().length() > NotificationRules.SMS_MAX_LENGTH) {
            return new NotificationResult(false, "sms message longer than " + NotificationRules.SMS_MAX_LENGTH);
        }
        return new NotificationResult(true, "sms to " + r.recipient().trim());
    }
}

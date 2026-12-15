package ru.edu.pr12;

import java.util.regex.Pattern;

public class EmailChannel implements NotificationChannel {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public boolean supports(NotificationRequest r) {
        return r.recipient() != null && EMAIL.matcher(r.recipient().trim()).matches();
    }

    public NotificationResult send(NotificationRequest r) {
        return new NotificationResult(true, "email to " + r.recipient().trim());
    }
}

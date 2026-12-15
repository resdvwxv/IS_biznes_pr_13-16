package ru.edu.pr12;

import java.util.Optional;

/** Координирует отправку: проверка запроса, выбор канала, отправка, резервный канал. Деталей каналов не знает. */
public class NotificationService {

    private final ChannelFactory factory;
    private final FallbackPolicy fallbackPolicy;

    public NotificationService(ChannelFactory f) {
        this(f, FallbackPolicy.defaultPolicy());
    }

    public NotificationService(ChannelFactory f, FallbackPolicy policy) {
        factory = f;
        fallbackPolicy = policy;
    }

    public NotificationResult notify(NotificationRequest r) {
        if (r == null || r.type() == null
                || r.recipient() == null || r.recipient().isBlank()
                || r.message() == null || r.message().isBlank()) {
            return new NotificationResult(false, "invalid request");
        }
        NotificationChannel c = factory.get(r.type());
        if (!c.supports(r)) {
            return new NotificationResult(false, "invalid recipient");
        }
        NotificationResult primary = c.send(r);
        if (primary.success()) {
            return primary;
        }
        return sendViaFallback(r, primary);
    }

    private NotificationResult sendViaFallback(NotificationRequest r, NotificationResult primary) {
        Optional<ChannelType> fallbackType = fallbackPolicy.fallbackFor(r.type());
        if (fallbackType.isEmpty()) {
            return primary;
        }
        NotificationChannel fb = factory.get(fallbackType.get());
        NotificationRequest fbRequest = new NotificationRequest(fallbackType.get(), r.recipient(), r.message());
        if (!fb.supports(fbRequest)) {
            return primary;
        }
        NotificationResult result = fb.send(fbRequest);
        return new NotificationResult(result.success(),
                "fallback " + fallbackType.get() + ": " + result.details() + " (primary failed: " + primary.details() + ")");
    }
}

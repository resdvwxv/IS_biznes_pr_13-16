package ru.edu.pr12;

import java.util.Optional;

/** Политика резервного канала: какой канал использовать, если отправка по основному не удалась. */
public class FallbackPolicy {

    private final ChannelType fallbackType; // null — резервного канала нет

    public FallbackPolicy(ChannelType fallbackType) {
        this.fallbackType = fallbackType;
    }

    public static FallbackPolicy defaultPolicy() {
        return new FallbackPolicy(NotificationRules.FALLBACK_TYPE);
    }

    public static FallbackPolicy none() {
        return new FallbackPolicy(null);
    }

    /** Резервный канал для основного; пусто, если он не задан или совпадает с основным. */
    public Optional<ChannelType> fallbackFor(ChannelType primary) {
        if (fallbackType == null || fallbackType == primary) {
            return Optional.empty();
        }
        return Optional.of(fallbackType);
    }
}

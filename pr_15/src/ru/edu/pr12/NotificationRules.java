package ru.edu.pr12;

/**
 * Единственное место с параметрами правил уведомлений.
 * Вариант 6: политика резервного канала, параметр 35.
 */
public final class NotificationRules {

    /** Максимальная длина SMS-сообщения; более длинное не отправляется и уходит в резервный канал. */
    public static final int SMS_MAX_LENGTH = 35;

    /** Резервный канал по умолчанию. */
    public static final ChannelType FALLBACK_TYPE = ChannelType.INTERNAL;

    private NotificationRules() {
    }
}

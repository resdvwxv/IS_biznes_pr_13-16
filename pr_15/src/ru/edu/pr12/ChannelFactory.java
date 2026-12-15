package ru.edu.pr12;

import java.util.EnumMap;
import java.util.Map;

/** Выбирает канал по типу. Отправкой сообщений не занимается. */
public class ChannelFactory {

    private final Map<ChannelType, NotificationChannel> channels = new EnumMap<>(ChannelType.class);

    public ChannelFactory() {
        channels.put(ChannelType.EMAIL, new EmailChannel());
        channels.put(ChannelType.SMS, new SmsChannel());
        channels.put(ChannelType.INTERNAL, new InternalChannel());
    }

    public NotificationChannel get(ChannelType t) {
        if (t == null) {
            throw new IllegalArgumentException("не задан тип канала");
        }
        NotificationChannel channel = channels.get(t);
        if (channel == null) {
            throw new IllegalArgumentException("канал не зарегистрирован: " + t);
        }
        return channel;
    }
}

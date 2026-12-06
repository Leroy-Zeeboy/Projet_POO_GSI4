package com.example.etatCivilPlus.notification.enums;

public enum NotificationCommandType {
    SMS_SEND("notification.sms.send", NotificationChannel.SMS),
    EMAIL_SEND("notification.email.send", NotificationChannel.EMAIL);

    private final String commandName;
    private final NotificationChannel channel;

    NotificationCommandType(String commandName, NotificationChannel channel) {
        this.commandName = commandName;
        this.channel = channel;
    }

    public NotificationChannel channel() {
        return channel;
    }

    public static NotificationCommandType from(String commandName) {
        for (NotificationCommandType type : values()) {
            if (type.commandName.equals(commandName)) return type;
        }
        throw new IllegalArgumentException("Unsupported notification command: " + commandName);
    }
}

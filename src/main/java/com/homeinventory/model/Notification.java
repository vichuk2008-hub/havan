package com.homeinventory.model;

import java.time.LocalDateTime;

public class Notification {
    private final long id;
    private final String type;
    private final String message;
    private final boolean read;
    private final LocalDateTime createdAt;

    public Notification(long id, String type, String message, boolean read, LocalDateTime createdAt) {
        this.id = id;
        this.type = type;
        this.message = message;
        this.read = read;
        this.createdAt = createdAt;
    }
    public long getId() { return id; }
    public String getType() { return type; }
    public String getMessage() { return message; }
    public boolean isRead() { return read; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}

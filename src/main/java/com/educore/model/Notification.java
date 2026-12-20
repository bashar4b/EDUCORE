package com.educore.model;

import java.time.LocalDateTime;

public class Notification {         //هاد الكلاس بيمثل إشعار بينبعت لولي الأمر (مثلاً "ابنك طلع الساعة 10:15")، وبيتتبع هل انقرأ ولا لا.
    private int id;
    private String parentId;
    private String message;
    private LocalDateTime createdAt;
    private boolean read;

    // لإشعار جديد (غير مقروء، الوقت = الآن)
    public Notification(String parentId, String message) {
        this(0, parentId, message, LocalDateTime.now(), false);
    }

    // لقراءة سجل من قاعدة البيانات
    public Notification(int id, String parentId, String message,
                        LocalDateTime createdAt, boolean read) {
        setId(id);
        setParentId(parentId);
        setMessage(message);
        setCreatedAt(createdAt);
        this.read = read;
    }

    public int getId() {
        return id;
    }

    public String getParentId() {
        return parentId;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isRead() {
        return read;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("ID cannot be negative");
        }
        this.id = id;
    }

    public void setParentId(String parentId) {
        if (parentId == null || parentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Parent ID cannot be empty");
        }
        this.parentId = parentId;
    }

    public void setMessage(String message) {
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Message cannot be empty");
        }
        this.message = message;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        if (createdAt == null) {
            throw new IllegalArgumentException("Created time cannot be null");
        }
        this.createdAt = createdAt;
    }

    public void markAsRead() {
        this.read = true;
    }
}
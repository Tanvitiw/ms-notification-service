package com.tsm.notificationservice.interfaces.dto;

public class NotificationResponse {
    private Long notificationId;
    private String status;

    // Getters & Setters
    public Long getNotificationId() { return notificationId; }
    public void setNotificationId(Long notificationId) { this.notificationId = notificationId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

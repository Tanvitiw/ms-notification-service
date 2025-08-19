package com.tsm.notificationservice.interfaces.dto;

public class BulkNotificationResponse {
    private String batchId;
    private int total;
    private int queued;

    // Getters & Setters
    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }

    public int getQueued() { return queued; }
    public void setQueued(int queued) { this.queued = queued; }
}

package com.tsm.notificationservice.interfaces.dto;

import java.util.List;
import java.util.Map;

public class NotificationRequest {
    private String type;                // EMAIL, SMS, BOTH
    private List<String> recipients;
    private String subject;
    private String message;
    private String templateId;
    private Map<String, Object> placeholders;

    // Getters & Setters
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public List<String> getRecipients() { return recipients; }
    public void setRecipients(List<String> recipients) { this.recipients = recipients; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getTemplateId() { return templateId; }
    public void setTemplateId(String templateId) { this.templateId = templateId; }

    public Map<String, Object> getPlaceholders() { return placeholders; }
    public void setPlaceholders(Map<String, Object> placeholders) { this.placeholders = placeholders; }
}

package com.tsm.notificationservice.domain.model;

import java.time.LocalDateTime;

public class Notification {
    private Long notificationId;
    private String type;
    private String recipients; 
    private String subject;
    private String message;
    private String templateId;
    private String placeholders;
    private String status;
    private String errorMessage;
    private LocalDateTime createdAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime updatedAt;

    // Getters & Setters
    public Long getNotificationId() 
    { 
    	return notificationId; 
    }
    
    public void setNotificationId(Long notificationId) 
    { 
    	this.notificationId = notificationId; 
    }
    

    public String getType() 
    { 
    	return type; 
    }
    
    public void setType(String type) 
    { 
    	this.type = type; 
    }

    public String getRecipients() 
    { 
    	return recipients; 
    }
    
    public void setRecipients(String recipients) 
    {
    	this.recipients = recipients; 
    }
    

    public String getSubject() 
    { 
    	return subject; 
    }
    
    public void setSubject(String subject) 
    {
    	this.subject = subject;
    }

    public String getMessage()
    {
    	return message;
    }
    
    public void setMessage(String message)
    { 
    	this.message = message; 
    }
    

    public String getTemplateId() 
    { 
    	return templateId; 
    }
    
    public void setTemplateId(String templateId)
    {
    	this.templateId = templateId; 
    }
    

    public String getPlaceholders()
    { 
    	return placeholders; 
    }
    
    public void setPlaceholders(String placeholders)
    { 
    	this.placeholders = placeholders; 
    }
    

    public String getStatus() 
    { 
    	return status; 
    }
    
    public void setStatus(String status)
    { 
    	this.status = status; 
    }
    

    public String getErrorMessage() 
    {
    	return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) 
    { 
    	this.errorMessage = errorMessage; 
    }
    

    public LocalDateTime getCreatedAt()
    { 
    	return createdAt; 
    
    }
    
    public void setCreatedAt(LocalDateTime createdAt) 
    { 
    	this.createdAt = createdAt; 
    }
    

    public LocalDateTime getDeliveredAt() 
    { 
    	return deliveredAt; 
    }
    
    public void setDeliveredAt(LocalDateTime deliveredAt) 
    {
    	this.deliveredAt = deliveredAt; 
    }
    

    public LocalDateTime getUpdatedAt() { 
    	return updatedAt; 
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt)
    {
    	this.updatedAt = updatedAt; 

}
    }

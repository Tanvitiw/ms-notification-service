package com.tsm.notificationservice.interfaces.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.tsm.notificationservice.application.service.NotificationService;
import com.tsm.notificationservice.interfaces.dto.NotificationRequest;
import com.tsm.notificationservice.interfaces.dto.NotificationResponse;
import com.tsm.notificationservice.interfaces.dto.BulkNotificationRequest;
import com.tsm.notificationservice.interfaces.dto.BulkNotificationResponse;
import com.tsm.notificationservice.interfaces.dto.NotificationStatusResponse;
import com.tsm.notificationservice.interfaces.dto.ResendNotificationResponse;
import java.util.List;
import java.util.Map;
import com.tsm.notificationservice.interfaces.dto.NotificationListResponse;
import com.tsm.notificationservice.interfaces.dto.UpdateNotificationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/notifications")
@Tag(name = "Notification APIs", description = "APIs for managing notifications")
public class NotificationController {

    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);
    private final NotificationService notificationService;
    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/send")
    @Operation(summary = "Send a single notification", description = "Creates a new notification in QUEUED state")
    public ResponseEntity<NotificationResponse> sendNotification(@RequestBody NotificationRequest request) throws JsonProcessingException {
        logger.info("API called: /notifications/send");
        NotificationResponse response = notificationService.sendNotification(request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/send/bulk")
    @Operation(summary = "Send bulk notifications", description = "Creates multiple notifications in QUEUED state")
    public ResponseEntity<BulkNotificationResponse> sendBulkNotifications(@RequestBody BulkNotificationRequest request) {
        logger.info("API called: /notifications/send/bulk");
        BulkNotificationResponse response = notificationService.sendBulkNotifications(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{notificationId}/status")
    @Operation(summary = "Get notification status", description = "Fetch notification details by ID")
    public ResponseEntity<NotificationStatusResponse> getNotificationStatus(@PathVariable Long notificationId) {
        logger.info("API called: /notifications/{}/status", notificationId);
        NotificationStatusResponse response = notificationService.getNotificationStatus(notificationId);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{notificationId}/resend")
    @Operation(summary = "Resend notification", description = "Retry sending a notification by updating its status to RETRYING")
    public ResponseEntity<ResendNotificationResponse> resendNotification(@PathVariable Long notificationId) {
        logger.info("API called: /notifications/{}/resend", notificationId);
        ResendNotificationResponse response = notificationService.resendNotification(notificationId);
        return ResponseEntity.ok(response);
    }
   
    @GetMapping
    @Operation(summary = "Get all notifications", description = "Fetch all notifications with optional filters for type and status")
    public ResponseEntity<List<NotificationListResponse>> getAllNotifications(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status) {
        logger.info("API called: /notifications?type={}&status={}", type, status);
        List<NotificationListResponse> response = notificationService.getAllNotifications(type, status);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{notificationId}")
    @Operation(summary = "Update a notification", description = "Updates fields of an existing notification")
    public ResponseEntity<Map<String, Object>> updateNotification(
            @PathVariable Long notificationId,
            @RequestBody UpdateNotificationRequest request) {
        logger.info("API called: PUT /notifications/{}", notificationId);
        boolean success = notificationService.updateNotification(notificationId, request);
        return ResponseEntity.ok(Map.of("updated", success));
    }


}

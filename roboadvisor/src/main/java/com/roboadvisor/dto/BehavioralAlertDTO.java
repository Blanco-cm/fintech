// dto/BehavioralAlertDTO.java
package com.roboadvisor.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BehavioralAlertDTO {
    private String id;
    private String type; // Changed from enum to String
    private String title;
    private String message;
    private String severity; // Changed from enum to String
    private String intervention; // Changed from enum to String
    private Boolean acknowledged;
    private Boolean resolved;
    private LocalDateTime createdAt;

    public static BehavioralAlertDTO fromEntity(com.roboadvisor.entity.BehavioralAlert alert) {
        BehavioralAlertDTO dto = new BehavioralAlertDTO();
        dto.setId(alert.getId());
        dto.setType(alert.getType());
        dto.setTitle(alert.getTitle());
        dto.setMessage(alert.getMessage());
        dto.setSeverity(alert.getSeverity());
        dto.setIntervention(alert.getIntervention());
        dto.setAcknowledged(alert.getAcknowledged());
        dto.setResolved(alert.getResolved());
        dto.setCreatedAt(alert.getCreatedAt());
        return dto;
    }
}
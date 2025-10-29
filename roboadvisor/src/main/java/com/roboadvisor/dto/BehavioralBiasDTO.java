// dto/BehavioralBiasDTO.java
package com.roboadvisor.dto;

import lombok.Data;

@Data
public class BehavioralBiasDTO {
    private String id;
    private String type; // Changed from enum to String
    private Double severity;
    private String description;
    private String impact;
    private String mitigationStrategy;
    private Boolean active;

    public static BehavioralBiasDTO fromEntity(com.roboadvisor.entity.BehavioralBias bias) {
        BehavioralBiasDTO dto = new BehavioralBiasDTO();
        dto.setId(bias.getId());
        dto.setType(bias.getType() != null ? bias.getType().name() : "UNKNOWN");
        dto.setSeverity(bias.getSeverity());
        dto.setDescription(bias.getDescription());
        dto.setImpact(bias.getImpact());
        dto.setMitigationStrategy(bias.getMitigationStrategy());
        dto.setActive(bias.getActive());
        return dto;
    }
}
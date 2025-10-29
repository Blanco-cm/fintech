// entity/BehavioralBias.java
package com.roboadvisor.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.persistence.*;

@Data
@Entity
@Table(name = "behavioral_biases")
@EqualsAndHashCode(callSuper = true)
public class BehavioralBias extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "behavioral_profile_id", nullable = false)
    private BehavioralProfile behavioralProfile;

    private String type = "UNKNOWN"; // Changed from enum to String
    private Double severity = 0.5;
    private String description = "Behavioral bias detected";
    private String impact = "May affect investment decisions";
    private String mitigationStrategy = "Review and adjust strategy";
    private Boolean active = true;

    public BehavioralBias() {
        // Default constructor
    }
}
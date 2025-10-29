// entity/BehavioralAlert.java
package com.roboadvisor.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.persistence.*;

@Data
@Entity
@Table(name = "behavioral_alerts")
@EqualsAndHashCode(callSuper = true)
public class BehavioralAlert extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "behavioral_profile_id", nullable = false)
    private BehavioralProfile behavioralProfile;

    private String type = "BEHAVIORAL_BIAS_DETECTED";
    private String title = "Behavioral Alert";
    private String message = "A behavioral pattern has been detected";
    private String severity = "MEDIUM";
    private String intervention = "EDUCATIONAL_CONTENT";
    private Boolean acknowledged = false;
    private Boolean resolved = false;

    public BehavioralAlert() {
        // Default constructor
    }
}
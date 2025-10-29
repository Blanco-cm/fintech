// entity/BehavioralProfile.java
package com.roboadvisor.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Entity
@Table(name = "behavioral_profiles")
@EqualsAndHashCode(callSuper = true)
public class BehavioralProfile extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private Double overallScore;
    private Double emotionalStabilityScore;
    private Double riskAwarenessScore;

    @OneToMany(mappedBy = "behavioralProfile", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<BehavioralBias> detectedBiases = new ArrayList<>();

    @OneToMany(mappedBy = "behavioralProfile", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<BehavioralAlert> activeAlerts = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "behavioral_patterns", joinColumns = @JoinColumn(name = "profile_id"))
    @MapKeyColumn(name = "pattern_type")
    @Column(name = "pattern_value")
    private Map<String, String> tradingPatterns = new HashMap<>();

    private String riskProfile;
    private String tradingStyle;
    private String emotionalTriggers;

    public BehavioralProfile() {
        // Initialize collections
        this.detectedBiases = new ArrayList<>();
        this.activeAlerts = new ArrayList<>();
        this.tradingPatterns = new HashMap<>();
    }
}
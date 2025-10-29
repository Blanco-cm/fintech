// entity/User.java - Fix enum initialization
package com.roboadvisor.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Entity
@Table(name = "users")
@EqualsAndHashCode(callSuper = true)
public class User extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    private String firstName;
    private String lastName;

    @Enumerated(EnumType.STRING)
    private RiskTolerance riskTolerance = RiskTolerance.MODERATE; // Default value

    private Integer investmentHorizon = 5;
    private Double annualIncome = 50000.0;
    private Double netWorth = 100000.0;
    private String investmentGoals = "Retirement";

    @ElementCollection
    @CollectionTable(name = "user_financial_preferences", joinColumns = @JoinColumn(name = "user_id"))
    @MapKeyColumn(name = "preference_key")
    @Column(name = "preference_value")
    private Map<String, String> financialPreferences = new HashMap<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Portfolio> portfolios = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Trade> trades = new ArrayList<>();

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private BehavioralProfile behavioralProfile;

    private boolean enabled = true;

    public enum RiskTolerance {
        CONSERVATIVE, MODERATE, AGGRESSIVE
    }

    public User() {
        // Initialize collections
        this.financialPreferences = new HashMap<>();
        this.portfolios = new ArrayList<>();
        this.trades = new ArrayList<>();
    }

    public User(String email, String password, String firstName, String lastName) {
        this();
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
    }
}
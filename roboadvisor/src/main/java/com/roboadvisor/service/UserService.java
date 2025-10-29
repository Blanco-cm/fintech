// service/UserService.java
package com.roboadvisor.service;

import com.roboadvisor.dto.UserDTO;
import com.roboadvisor.entity.User;
import com.roboadvisor.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findById(String id) {
        return userRepository.findById(id);
    }

    @Transactional
    public User createUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("User with email " + user.getEmail() + " already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Transactional
    public User updateUser(String id, User userUpdates) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));

        if (userUpdates.getFirstName() != null) {
            user.setFirstName(userUpdates.getFirstName());
        }
        if (userUpdates.getLastName() != null) {
            user.setLastName(userUpdates.getLastName());
        }
        if (userUpdates.getRiskTolerance() != null) {
            user.setRiskTolerance(userUpdates.getRiskTolerance());
        }
        if (userUpdates.getInvestmentHorizon() != null) {
            user.setInvestmentHorizon(userUpdates.getInvestmentHorizon());
        }
        if (userUpdates.getAnnualIncome() != null) {
            user.setAnnualIncome(userUpdates.getAnnualIncome());
        }
        if (userUpdates.getNetWorth() != null) {
            user.setNetWorth(userUpdates.getNetWorth());
        }
        if (userUpdates.getInvestmentGoals() != null) {
            user.setInvestmentGoals(userUpdates.getInvestmentGoals());
        }
        if (userUpdates.getFinancialPreferences() != null) {
            user.setFinancialPreferences(userUpdates.getFinancialPreferences());
        }

        return userRepository.save(user);
    }

    public boolean validatePassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
}
// controller/BehavioralController.java
package com.roboadvisor.controller;

import com.roboadvisor.dto.ApiResponse;
import com.roboadvisor.dto.BehavioralProfileDTO;
import com.roboadvisor.service.BehavioralAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/behavioral")
@RequiredArgsConstructor
public class BehavioralController {
    private final BehavioralAnalysisService behavioralAnalysisService;

    @GetMapping("/profile/{userId}")
    public ResponseEntity<ApiResponse<BehavioralProfileDTO>> getBehavioralProfile(@PathVariable String userId) {
        BehavioralProfileDTO profileDTO = behavioralAnalysisService.getBehavioralProfileDTO(userId);
        return ResponseEntity.ok(ApiResponse.success(profileDTO));
    }

    @PostMapping("/analyze/{userId}")
    public ResponseEntity<ApiResponse<String>> analyzeBehavior(@PathVariable String userId) {
        behavioralAnalysisService.analyzeUserBehavior(userId);
        return ResponseEntity.ok(ApiResponse.success("Behavioral analysis completed"));
    }

    @PutMapping("/alerts/{alertId}/acknowledge")
    public ResponseEntity<ApiResponse<String>> acknowledgeAlert(@PathVariable String alertId) {
        behavioralAnalysisService.acknowledgeAlert(alertId);
        return ResponseEntity.ok(ApiResponse.success("Alert acknowledged"));
    }
}
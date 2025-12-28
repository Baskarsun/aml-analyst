package com.framl.api.alert;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
@Slf4j
public class AlertController {

    private final AlertRepository alertRepository;

    @GetMapping
    public List<AlertEntity> getAlerts() {
        return alertRepository.findAll();
    }

    @PostMapping("/{id}/triage")
    public AlertEntity triageAlert(@PathVariable UUID id, @RequestBody TriageRequest request) {
        log.info("Triaging alert {} to status: {}", id, request.status());
        
        AlertEntity alert = alertRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Alert not found"));
            
        alert.setStatus(request.status());
        // In a real app we would save notes to an audit log table
        
        return alertRepository.save(alert);
    }
}

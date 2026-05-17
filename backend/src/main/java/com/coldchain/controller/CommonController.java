package com.coldchain.controller;

import com.coldchain.service.CommonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/common")
@CrossOrigin
public class CommonController {

    @Autowired
    private CommonService commonService;

    @GetMapping("/products")
    public Map<String, Object> getAllProducts() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", commonService.getAllProducts());
        return result;
    }

    @GetMapping("/vehicles")
    public Map<String, Object> getAllVehicles() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", commonService.getAllVehicles());
        return result;
    }

    @GetMapping("/drivers")
    public Map<String, Object> getAllDrivers() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", commonService.getAllDrivers());
        return result;
    }

    @GetMapping("/risk-events")
    public Map<String, Object> getAllRiskEvents() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", commonService.getAllRiskEvents());
        return result;
    }

    @GetMapping("/compensations")
    public Map<String, Object> getAllCompensations() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", commonService.getAllCompensationAssessments());
        return result;
    }

    @PostMapping("/risk-event/process")
    public Map<String, Object> processRiskEvent(@RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", commonService.processRiskEvent(params.get("eventId"), params.get("status")));
        return result;
    }

    @PostMapping("/compensation/process")
    public Map<String, Object> processCompensation(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        String assessmentId = (String) params.get("assessmentId");
        String status = (String) params.get("status");
        Double actualAmount = params.get("actualAmount") != null ? ((Number) params.get("actualAmount")).doubleValue() : null;
        result.put("success", true);
        result.put("data", commonService.processCompensation(assessmentId, status, actualAmount));
        return result;
    }
}

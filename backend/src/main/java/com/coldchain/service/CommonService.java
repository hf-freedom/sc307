package com.coldchain.service;

import com.coldchain.entity.*;
import com.coldchain.store.DataStore;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class CommonService {

    public List<Product> getAllProducts() {
        return new ArrayList<>(DataStore.PRODUCTS.values());
    }

    public List<Vehicle> getAllVehicles() {
        return new ArrayList<>(DataStore.VEHICLES.values());
    }

    public List<Driver> getAllDrivers() {
        return new ArrayList<>(DataStore.DRIVERS.values());
    }

    public List<RiskEvent> getAllRiskEvents() {
        return new ArrayList<>(DataStore.RISK_EVENTS.values());
    }

    public List<CompensationAssessment> getAllCompensationAssessments() {
        return new ArrayList<>(DataStore.COMPENSATION_ASSESSMENTS.values());
    }

    public RiskEvent processRiskEvent(String eventId, String status) {
        RiskEvent event = DataStore.RISK_EVENTS.get(eventId);
        if (event != null) {
            event.setStatus(status);
        }
        return event;
    }

    public CompensationAssessment processCompensation(String assessmentId, String status, Double actualAmount) {
        CompensationAssessment assessment = DataStore.COMPENSATION_ASSESSMENTS.get(assessmentId);
        if (assessment != null) {
            assessment.setStatus(status);
            assessment.setProcessedAt(new Date());
            if (actualAmount != null) {
                assessment.setEstimatedAmount(actualAmount);
            }
        }
        return assessment;
    }
}

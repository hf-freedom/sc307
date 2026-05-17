package com.coldchain.entity;

import java.util.Date;

public class CompensationAssessment {
    private String id;
    private String taskId;
    private String riskEventId;
    private Double estimatedAmount;
    private String reason;
    private String status;
    private Date createdAt;
    private Date processedAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public String getRiskEventId() { return riskEventId; }
    public void setRiskEventId(String riskEventId) { this.riskEventId = riskEventId; }
    public Double getEstimatedAmount() { return estimatedAmount; }
    public void setEstimatedAmount(Double estimatedAmount) { this.estimatedAmount = estimatedAmount; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public Date getProcessedAt() { return processedAt; }
    public void setProcessedAt(Date processedAt) { this.processedAt = processedAt; }
}

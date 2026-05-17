package com.coldchain.entity;

import java.util.Date;
import java.util.List;

public class TransportTask {
    private String id;
    private String taskNo;
    private String vehicleId;
    private String driverId;
    private List<String> productIds;
    private String origin;
    private String destination;
    private Date plannedDepartureTime;
    private Date plannedArrivalTime;
    private Date actualDepartureTime;
    private Date actualArrivalTime;
    private Double minTempRequired;
    private Double maxTempRequired;
    private String status;
    private Boolean isSignPaused;
    private Boolean isQualityChecking;
    private Date createdAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTaskNo() { return taskNo; }
    public void setTaskNo(String taskNo) { this.taskNo = taskNo; }
    public String getVehicleId() { return vehicleId; }
    public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }
    public String getDriverId() { return driverId; }
    public void setDriverId(String driverId) { this.driverId = driverId; }
    public List<String> getProductIds() { return productIds; }
    public void setProductIds(List<String> productIds) { this.productIds = productIds; }
    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public Date getPlannedDepartureTime() { return plannedDepartureTime; }
    public void setPlannedDepartureTime(Date plannedDepartureTime) { this.plannedDepartureTime = plannedDepartureTime; }
    public Date getPlannedArrivalTime() { return plannedArrivalTime; }
    public void setPlannedArrivalTime(Date plannedArrivalTime) { this.plannedArrivalTime = plannedArrivalTime; }
    public Date getActualDepartureTime() { return actualDepartureTime; }
    public void setActualDepartureTime(Date actualDepartureTime) { this.actualDepartureTime = actualDepartureTime; }
    public Date getActualArrivalTime() { return actualArrivalTime; }
    public void setActualArrivalTime(Date actualArrivalTime) { this.actualArrivalTime = actualArrivalTime; }
    public Double getMinTempRequired() { return minTempRequired; }
    public void setMinTempRequired(Double minTempRequired) { this.minTempRequired = minTempRequired; }
    public Double getMaxTempRequired() { return maxTempRequired; }
    public void setMaxTempRequired(Double maxTempRequired) { this.maxTempRequired = maxTempRequired; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Boolean getIsSignPaused() { return isSignPaused; }
    public void setIsSignPaused(Boolean isSignPaused) { this.isSignPaused = isSignPaused; }
    public Boolean getIsQualityChecking() { return isQualityChecking; }
    public void setIsQualityChecking(Boolean isQualityChecking) { this.isQualityChecking = isQualityChecking; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}

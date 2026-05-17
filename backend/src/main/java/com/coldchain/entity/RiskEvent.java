package com.coldchain.entity;

import java.util.Date;

public class RiskEvent {
    private String id;
    private String taskId;
    private String type;
    private String level;
    private String description;
    private Date happenTime;
    private String status;
    private Boolean isCompensationTriggered;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Date getHappenTime() { return happenTime; }
    public void setHappenTime(Date happenTime) { this.happenTime = happenTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Boolean getIsCompensationTriggered() { return isCompensationTriggered; }
    public void setIsCompensationTriggered(Boolean isCompensationTriggered) { this.isCompensationTriggered = isCompensationTriggered; }
}

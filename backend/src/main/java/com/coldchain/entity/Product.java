package com.coldchain.entity;

import java.util.Date;

public class Product {
    private String id;
    private String name;
    private String batchNo;
    private Double minTemperature;
    private Double maxTemperature;
    private Integer maxAbnormalDuration;
    private Date productionDate;
    private Date expiryDate;
    private Integer quantity;
    private String unit;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }
    public Double getMinTemperature() { return minTemperature; }
    public void setMinTemperature(Double minTemperature) { this.minTemperature = minTemperature; }
    public Double getMaxTemperature() { return maxTemperature; }
    public void setMaxTemperature(Double maxTemperature) { this.maxTemperature = maxTemperature; }
    public Integer getMaxAbnormalDuration() { return maxAbnormalDuration; }
    public void setMaxAbnormalDuration(Integer maxAbnormalDuration) { this.maxAbnormalDuration = maxAbnormalDuration; }
    public Date getProductionDate() { return productionDate; }
    public void setProductionDate(Date productionDate) { this.productionDate = productionDate; }
    public Date getExpiryDate() { return expiryDate; }
    public void setExpiryDate(Date expiryDate) { this.expiryDate = expiryDate; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
}

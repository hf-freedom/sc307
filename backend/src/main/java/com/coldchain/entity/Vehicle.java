package com.coldchain.entity;

public class Vehicle {
    private String id;
    private String plateNumber;
    private String model;
    private Double capacity;
    private String temperatureZone;
    private String status;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public Double getCapacity() { return capacity; }
    public void setCapacity(Double capacity) { this.capacity = capacity; }
    public String getTemperatureZone() { return temperatureZone; }
    public void setTemperatureZone(String temperatureZone) { this.temperatureZone = temperatureZone; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

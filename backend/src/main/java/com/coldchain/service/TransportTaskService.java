package com.coldchain.service;

import com.coldchain.entity.*;
import com.coldchain.store.DataStore;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TransportTaskService {

    public TransportTask createTask(TransportTask task) {
        task.setId(DataStore.generateId());
        task.setTaskNo("T" + System.currentTimeMillis());
        task.setStatus("待发车");
        task.setIsSignPaused(false);
        task.setIsQualityChecking(false);
        task.setCreatedAt(new Date());
        DataStore.TRANSPORT_TASKS.put(task.getId(), task);

        Vehicle vehicle = DataStore.VEHICLES.get(task.getVehicleId());
        if (vehicle != null) {
            vehicle.setStatus("运输中");
        }
        Driver driver = DataStore.DRIVERS.get(task.getDriverId());
        if (driver != null) {
            driver.setStatus("运输中");
        }

        return task;
    }

    public List<TransportTask> getAllTasks() {
        return new ArrayList<>(DataStore.TRANSPORT_TASKS.values());
    }

    public TransportTask getTaskById(String id) {
        return DataStore.TRANSPORT_TASKS.get(id);
    }

    public TransportTask startTask(String taskId) {
        TransportTask task = DataStore.TRANSPORT_TASKS.get(taskId);
        if (task != null) {
            task.setStatus("运输中");
            task.setActualDepartureTime(new Date());
        }
        return task;
    }

    public TransportTask completeTask(String taskId) {
        TransportTask task = DataStore.TRANSPORT_TASKS.get(taskId);
        if (task != null) {
            task.setStatus("已完成");
            task.setActualArrivalTime(new Date());

            Vehicle vehicle = DataStore.VEHICLES.get(task.getVehicleId());
            if (vehicle != null) {
                vehicle.setStatus("空闲");
            }
            Driver driver = DataStore.DRIVERS.get(task.getDriverId());
            if (driver != null) {
                driver.setStatus("空闲");
            }
        }
        return task;
    }

    public boolean checkTemperatureTrajectoryComplete(String taskId) {
        List<TemperatureRecord> records = DataStore.TEMPERATURE_RECORDS.values().stream()
                .filter(r -> r.getTaskId().equals(taskId))
                .collect(Collectors.toList());
        return records.size() > 0;
    }

    public Map<String, Object> getTaskDetail(String taskId) {
        Map<String, Object> result = new HashMap<>();
        TransportTask task = DataStore.TRANSPORT_TASKS.get(taskId);
        if (task == null) return result;

        result.put("task", task);
        result.put("vehicle", DataStore.VEHICLES.get(task.getVehicleId()));
        result.put("driver", DataStore.DRIVERS.get(task.getDriverId()));

        List<Product> products = task.getProductIds().stream()
                .map(DataStore.PRODUCTS::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        result.put("products", products);

        List<TemperatureRecord> records = DataStore.TEMPERATURE_RECORDS.values().stream()
                .filter(r -> r.getTaskId().equals(taskId))
                .sorted((a, b) -> b.getRecordTime().compareTo(a.getRecordTime()))
                .collect(Collectors.toList());
        result.put("temperatureRecords", records);

        List<RiskEvent> events = DataStore.RISK_EVENTS.values().stream()
                .filter(e -> e.getTaskId().equals(taskId))
                .sorted((a, b) -> b.getHappenTime().compareTo(a.getHappenTime()))
                .collect(Collectors.toList());
        result.put("riskEvents", events);

        return result;
    }
}

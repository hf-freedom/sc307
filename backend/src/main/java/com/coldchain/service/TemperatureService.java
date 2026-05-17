package com.coldchain.service;

import com.coldchain.entity.*;
import com.coldchain.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TemperatureService {

    @Autowired
    private TransportTaskService taskService;

    public TemperatureRecord reportTemperature(String taskId, Double temperature, String location) {
        TransportTask task = DataStore.TRANSPORT_TASKS.get(taskId);
        if (task == null) return null;

        TemperatureRecord record = new TemperatureRecord();
        record.setId(DataStore.generateId());
        record.setTaskId(taskId);
        record.setTemperature(temperature);
        record.setRecordTime(new Date());
        record.setLocation(location);

        boolean isAbnormal = temperature < task.getMinTempRequired() || temperature > task.getMaxTempRequired();
        record.setIsAbnormal(isAbnormal);

        DataStore.TEMPERATURE_RECORDS.put(record.getId(), record);

        if (isAbnormal) {
            handleTemperatureAbnormal(task, record);
        }

        return record;
    }

    private void handleTemperatureAbnormal(TransportTask task, TemperatureRecord record) {
        RiskEvent event = new RiskEvent();
        event.setId(DataStore.generateId());
        event.setTaskId(task.getId());
        event.setType("温度异常");
        event.setDescription("温度超出范围：" + record.getTemperature() + "℃，正常范围：" + task.getMinTempRequired() + "℃~" + task.getMaxTempRequired() + "℃");
        event.setHappenTime(new Date());
        event.setStatus("待处理");
        event.setIsCompensationTriggered(false);

        List<TemperatureRecord> abnormalRecords = DataStore.TEMPERATURE_RECORDS.values().stream()
                .filter(r -> r.getTaskId().equals(task.getId()) && r.getIsAbnormal())
                .sorted((a, b) -> a.getRecordTime().compareTo(b.getRecordTime()))
                .collect(Collectors.toList());

        int maxAbnormalDuration = getMaxAbnormalDuration(task);
        long continuousAbnormalMinutes = 0;

        if (abnormalRecords.size() >= 2) {
            Date firstAbnormalTime = abnormalRecords.get(0).getRecordTime();
            Date lastAbnormalTime = abnormalRecords.get(abnormalRecords.size() - 1).getRecordTime();
            continuousAbnormalMinutes = (lastAbnormalTime.getTime() - firstAbnormalTime.getTime()) / 60000;
        }

        if (continuousAbnormalMinutes >= maxAbnormalDuration) {
            event.setLevel("严重");
            task.setIsSignPaused(true);
            task.setIsQualityChecking(true);
            task.setStatus("质检中");

            if (continuousAbnormalMinutes >= maxAbnormalDuration * 2) {
                event.setIsCompensationTriggered(true);
                triggerCompensationAssessment(task, event);
            }
        } else if (continuousAbnormalMinutes > 0) {
            event.setLevel("警告");
        } else {
            event.setLevel("一般");
        }

        DataStore.RISK_EVENTS.put(event.getId(), event);
    }

    private int getMaxAbnormalDuration(TransportTask task) {
        int maxDuration = Integer.MAX_VALUE;
        for (String productId : task.getProductIds()) {
            Product product = DataStore.PRODUCTS.get(productId);
            if (product != null && product.getMaxAbnormalDuration() < maxDuration) {
                maxDuration = product.getMaxAbnormalDuration();
            }
        }
        return maxDuration == Integer.MAX_VALUE ? 30 : maxDuration;
    }

    private void triggerCompensationAssessment(TransportTask task, RiskEvent event) {
        CompensationAssessment assessment = new CompensationAssessment();
        assessment.setId(DataStore.generateId());
        assessment.setTaskId(task.getId());
        assessment.setRiskEventId(event.getId());
        assessment.setEstimatedAmount(5000.0);
        assessment.setReason("连续温度异常超出货品最大容忍时长，可能导致货品变质");
        assessment.setStatus("待评估");
        assessment.setCreatedAt(new Date());
        DataStore.COMPENSATION_ASSESSMENTS.put(assessment.getId(), assessment);
    }

    public List<TemperatureRecord> getRecordsByTaskId(String taskId) {
        return DataStore.TEMPERATURE_RECORDS.values().stream()
                .filter(r -> r.getTaskId().equals(taskId))
                .sorted((a, b) -> b.getRecordTime().compareTo(a.getRecordTime()))
                .collect(Collectors.toList());
    }
}

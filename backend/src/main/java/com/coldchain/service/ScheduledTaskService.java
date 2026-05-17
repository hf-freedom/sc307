package com.coldchain.service;

import com.coldchain.entity.*;
import com.coldchain.store.DataStore;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ScheduledTaskService {

    @Scheduled(fixedRate = 60000)
    public void scanTransportTimeout() {
        Date now = new Date();
        for (TransportTask task : DataStore.TRANSPORT_TASKS.values()) {
            if ("运输中".equals(task.getStatus()) && task.getPlannedArrivalTime() != null) {
                if (now.after(task.getPlannedArrivalTime())) {
                    long delayMinutes = (now.getTime() - task.getPlannedArrivalTime().getTime()) / 60000;
                    if (delayMinutes > 60) {
                        RiskEvent event = new RiskEvent();
                        event.setId(DataStore.generateId());
                        event.setTaskId(task.getId());
                        event.setType("运输延误");
                        event.setLevel("警告");
                        event.setDescription("车辆运输延误已超过" + delayMinutes + "分钟，可能影响货品有效期");
                        event.setHappenTime(new Date());
                        event.setStatus("待处理");
                        event.setIsCompensationTriggered(false);
                        DataStore.RISK_EVENTS.put(event.getId(), event);

                        for (String productId : task.getProductIds()) {
                            Product product = DataStore.PRODUCTS.get(productId);
                            if (product != null) {
                                long newExpiry = product.getExpiryDate().getTime() - delayMinutes * 60000;
                                product.setExpiryDate(new Date(newExpiry));
                            }
                        }
                    }
                }
            }
        }
    }

    @Scheduled(fixedRate = 300000)
    public void scanTemperatureAbnormalSummary() {
        System.out.println("定时扫描温度异常事件...");
        long abnormalCount = DataStore.RISK_EVENTS.values().stream()
                .filter(e -> "温度异常".equals(e.getType()) && "待处理".equals(e.getStatus()))
                .count();
        System.out.println("当前待处理温度异常事件数量: " + abnormalCount);
    }

    @Scheduled(fixedRate = 3600000)
    public void scanExpiringProducts() {
        Date now = new Date();
        long threeDaysLater = now.getTime() + 3 * 24 * 3600000L;
        List<Product> expiringProducts = DataStore.PRODUCTS.values().stream()
                .filter(p -> p.getExpiryDate().getTime() <= threeDaysLater)
                .collect(Collectors.toList());
        if (!expiringProducts.isEmpty()) {
            System.out.println("发现" + expiringProducts.size() + "种货品即将过期");
        }
    }
}

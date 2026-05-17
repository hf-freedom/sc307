package com.coldchain.store;

import com.coldchain.entity.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DataStore {
    public static final Map<String, Product> PRODUCTS = new ConcurrentHashMap<>();
    public static final Map<String, Vehicle> VEHICLES = new ConcurrentHashMap<>();
    public static final Map<String, Driver> DRIVERS = new ConcurrentHashMap<>();
    public static final Map<String, TransportTask> TRANSPORT_TASKS = new ConcurrentHashMap<>();
    public static final Map<String, TemperatureRecord> TEMPERATURE_RECORDS = new ConcurrentHashMap<>();
    public static final Map<String, RiskEvent> RISK_EVENTS = new ConcurrentHashMap<>();
    public static final Map<String, CompensationAssessment> COMPENSATION_ASSESSMENTS = new ConcurrentHashMap<>();

    public static String generateId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    static {
        initMockData();
    }

    private static void initMockData() {
        Product p1 = new Product();
        p1.setId(generateId());
        p1.setName("冷冻牛肉");
        p1.setBatchNo("B202401001");
        p1.setMinTemperature(-20.0);
        p1.setMaxTemperature(-15.0);
        p1.setMaxAbnormalDuration(30);
        p1.setProductionDate(new Date(System.currentTimeMillis() - 86400000L * 30));
        p1.setExpiryDate(new Date(System.currentTimeMillis() + 86400000L * 180));
        p1.setQuantity(500);
        p1.setUnit("kg");
        PRODUCTS.put(p1.getId(), p1);

        Product p2 = new Product();
        p2.setId(generateId());
        p2.setName("冷藏药品");
        p2.setBatchNo("B202401002");
        p2.setMinTemperature(2.0);
        p2.setMaxTemperature(8.0);
        p2.setMaxAbnormalDuration(15);
        p2.setProductionDate(new Date(System.currentTimeMillis() - 86400000L * 10));
        p2.setExpiryDate(new Date(System.currentTimeMillis() + 86400000L * 90));
        p2.setQuantity(200);
        p2.setUnit("盒");
        PRODUCTS.put(p2.getId(), p2);

        Product p3 = new Product();
        p3.setId(generateId());
        p3.setName("新鲜蔬菜");
        p3.setBatchNo("B202401003");
        p3.setMinTemperature(0.0);
        p3.setMaxTemperature(5.0);
        p3.setMaxAbnormalDuration(60);
        p3.setProductionDate(new Date(System.currentTimeMillis() - 86400000L * 1));
        p3.setExpiryDate(new Date(System.currentTimeMillis() + 86400000L * 7));
        p3.setQuantity(1000);
        p3.setUnit("kg");
        PRODUCTS.put(p3.getId(), p3);

        Vehicle v1 = new Vehicle();
        v1.setId(generateId());
        v1.setPlateNumber("京A12345");
        v1.setModel("冷链货车-大型");
        v1.setCapacity(10.0);
        v1.setTemperatureZone("冷冻区(-25℃~-15℃)");
        v1.setStatus("空闲");
        VEHICLES.put(v1.getId(), v1);

        Vehicle v2 = new Vehicle();
        v2.setId(generateId());
        v2.setPlateNumber("京B67890");
        v2.setModel("冷链货车-中型");
        v2.setCapacity(5.0);
        v2.setTemperatureZone("冷藏区(0℃~10℃)");
        v2.setStatus("空闲");
        VEHICLES.put(v2.getId(), v2);

        Driver d1 = new Driver();
        d1.setId(generateId());
        d1.setName("张三");
        d1.setPhone("13800138001");
        d1.setLicenseNo("A12345678");
        d1.setExperienceYears(8);
        d1.setStatus("空闲");
        DRIVERS.put(d1.getId(), d1);

        Driver d2 = new Driver();
        d2.setId(generateId());
        d2.setName("李四");
        d2.setPhone("13800138002");
        d2.setLicenseNo("B87654321");
        d2.setExperienceYears(5);
        d2.setStatus("空闲");
        DRIVERS.put(d2.getId(), d2);
    }
}

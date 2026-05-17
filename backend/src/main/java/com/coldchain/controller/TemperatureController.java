package com.coldchain.controller;

import com.coldchain.entity.TemperatureRecord;
import com.coldchain.service.TemperatureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/temperature")
@CrossOrigin
public class TemperatureController {

    @Autowired
    private TemperatureService temperatureService;

    @PostMapping("/report")
    public Map<String, Object> reportTemperature(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String taskId = (String) params.get("taskId");
            Double temperature = params.get("temperature") != null ? ((Number) params.get("temperature")).doubleValue() : null;
            String location = (String) params.get("location");
            TemperatureRecord record = temperatureService.reportTemperature(taskId, temperature, location);
            result.put("success", true);
            result.put("data", record);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/list/{taskId}")
    public Map<String, Object> getRecordsByTaskId(@PathVariable String taskId) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", temperatureService.getRecordsByTaskId(taskId));
        return result;
    }
}

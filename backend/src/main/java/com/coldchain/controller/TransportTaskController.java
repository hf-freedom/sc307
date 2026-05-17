package com.coldchain.controller;

import com.coldchain.entity.TransportTask;
import com.coldchain.service.TransportTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/task")
@CrossOrigin
public class TransportTaskController {

    @Autowired
    private TransportTaskService taskService;

    @PostMapping("/create")
    public Map<String, Object> createTask(@RequestBody TransportTask task) {
        Map<String, Object> result = new HashMap<>();
        try {
            TransportTask created = taskService.createTask(task);
            result.put("success", true);
            result.put("data", created);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/list")
    public Map<String, Object> getAllTasks() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", taskService.getAllTasks());
        return result;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getTaskById(@PathVariable String id) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", taskService.getTaskById(id));
        return result;
    }

    @GetMapping("/detail/{id}")
    public Map<String, Object> getTaskDetail(@PathVariable String id) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", taskService.getTaskDetail(id));
        return result;
    }

    @PostMapping("/start/{id}")
    public Map<String, Object> startTask(@PathVariable String id) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", taskService.startTask(id));
        return result;
    }

    @PostMapping("/complete/{id}")
    public Map<String, Object> completeTask(@PathVariable String id) {
        Map<String, Object> result = new HashMap<>();
        boolean trajectoryComplete = taskService.checkTemperatureTrajectoryComplete(id);
        if (!trajectoryComplete) {
            result.put("success", false);
            result.put("message", "温控轨迹不完整，无法签收");
            return result;
        }
        TransportTask task = taskService.getTaskById(id);
        if (task.getIsSignPaused()) {
            result.put("success", false);
            result.put("message", "签收已暂停，请先完成质检");
            return result;
        }
        result.put("data", taskService.completeTask(id));
        return result;
    }
}

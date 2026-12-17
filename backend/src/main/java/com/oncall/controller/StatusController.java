package com.oncall.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class StatusController {

    @GetMapping("/api/status")
    public Map<String, String> checkStatus() {
        return Map.of(
                "app", "OnCall Garage Mechanic",
                "status", "running"
        );
    }
}

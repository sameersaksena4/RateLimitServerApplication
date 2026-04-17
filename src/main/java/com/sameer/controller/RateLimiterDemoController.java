package com.sameer.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class RateLimiterDemoController {

    @GetMapping("/developers")
    public ResponseEntity<Map<String, Object>> getDevelopers() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Developers API endpoint");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/organizations")
    public ResponseEntity<Map<String, Object>> getOrganizations() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Developers API endpoint");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }
}

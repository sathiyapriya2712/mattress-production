package com.peps.mattress.controller;

import com.peps.mattress.service.ProductionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "http://localhost:3000")
public class ProductionController {

    @Autowired
    private ProductionService productionService;

    @GetMapping
    public Map<String, Object> getDashboardData() {
        return productionService.getDashboardData();
    }
}
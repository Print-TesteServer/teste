package com.example.factory.controller;

import com.example.factory.dto.ProductionPlanItemDto;
import com.example.factory.service.ProductionPlanningService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/production-plan")
public class ProductionPlanningController {

    private final ProductionPlanningService service;

    public ProductionPlanningController(ProductionPlanningService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProductionPlanItemDto> calculate() {
        return service.calculateBestPlan();
    }
}


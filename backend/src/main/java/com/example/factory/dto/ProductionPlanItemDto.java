package com.example.factory.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductionPlanItemDto(
        Long productId,
        String productCode,
        String productName,
        BigDecimal unitPrice,
        int quantityToProduce,
        BigDecimal totalValue,
        List<MaterialRequirementDto> materials
) {

    public record MaterialRequirementDto(
            Long rawMaterialId,
            String rawMaterialCode,
            String rawMaterialName,
            BigDecimal quantityPerUnit
    ) {
    }
}


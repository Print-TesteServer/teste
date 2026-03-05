package com.example.factory.dto;

import java.math.BigDecimal;

public record ProductComponentDto(
        Long rawMaterialId,
        BigDecimal quantityPerUnit
) {
}


package com.example.factory.dto;

import java.math.BigDecimal;

public record RawMaterialDto(
        Long id,
        String code,
        String name,
        BigDecimal stockQuantity
) {
}


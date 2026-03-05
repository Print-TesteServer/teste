package com.example.factory.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductDto(
        Long id,
        String code,
        String name,
        BigDecimal price,
        List<ProductComponentDto> components
) {
}


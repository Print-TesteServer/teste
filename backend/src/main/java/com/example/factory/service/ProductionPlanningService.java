package com.example.factory.service;

import com.example.factory.domain.Product;
import com.example.factory.domain.ProductComponent;
import com.example.factory.domain.RawMaterial;
import com.example.factory.dto.ProductionPlanItemDto;
import com.example.factory.dto.ProductionPlanItemDto.MaterialRequirementDto;
import com.example.factory.repository.ProductRepository;
import com.example.factory.repository.RawMaterialRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductionPlanningService {

    private final ProductRepository productRepository;
    private final RawMaterialRepository rawMaterialRepository;

    public ProductionPlanningService(ProductRepository productRepository,
                                     RawMaterialRepository rawMaterialRepository) {
        this.productRepository = productRepository;
        this.rawMaterialRepository = rawMaterialRepository;
    }

    public List<ProductionPlanItemDto> calculateBestPlan() {
        Map<Long, BigDecimal> stockByMaterialId = new HashMap<>();
        Map<Long, RawMaterial> rawMaterialById = new HashMap<>();
        for (RawMaterial rm : rawMaterialRepository.findAll()) {
            stockByMaterialId.put(rm.getId(), rm.getStockQuantity());
            rawMaterialById.put(rm.getId(), rm);
        }

        List<ProductCandidate> candidates = productRepository.findAll().stream()
                .filter(p -> p.getComponents() != null && !p.getComponents().isEmpty())
                .map(ProductCandidate::from)
                .sorted(Comparator.comparing((ProductCandidate p) -> p.price).reversed())
                .toList();

        BestPlan bestPlan = findBestPlan(candidates, stockByMaterialId);

        List<ProductionPlanItemDto> result = new ArrayList<>();
        for (int i = 0; i < candidates.size(); i++) {
            int quantity = bestPlan.quantities[i];
            if (quantity <= 0) {
                continue;
            }
            ProductCandidate product = candidates.get(i);
            BigDecimal totalValue = product.price.multiply(BigDecimal.valueOf(quantity));
            List<MaterialRequirementDto> materials = product.requirements.stream()
                    .map(req -> {
                        RawMaterial rm = rawMaterialById.get(req.rawMaterialId);
                        return new MaterialRequirementDto(
                                req.rawMaterialId,
                                rm != null ? rm.getCode() : null,
                                rm != null ? rm.getName() : null,
                                req.quantityPerUnit
                        );
                    })
                    .toList();
            result.add(new ProductionPlanItemDto(
                    product.id,
                    product.code,
                    product.name,
                    product.price,
                    quantity,
                    totalValue,
                    materials
            ));
        }

        result.sort(Comparator.comparing(ProductionPlanItemDto::totalValue).reversed());
        return result;
    }

    private BestPlan findBestPlan(List<ProductCandidate> products, Map<Long, BigDecimal> initialStock) {
        int[] current = new int[products.size()];
        int[] best = new int[products.size()];
        BigDecimal[] bestValue = new BigDecimal[]{BigDecimal.ZERO};
        dfs(products, 0, initialStock, current, BigDecimal.ZERO, best, bestValue);
        return new BestPlan(bestValue[0], best);
    }

    private void dfs(List<ProductCandidate> products,
                     int index,
                     Map<Long, BigDecimal> stockByMaterialId,
                     int[] currentQuantities,
                     BigDecimal currentValue,
                     int[] bestQuantities,
                     BigDecimal[] bestValue) {
        if (index >= products.size()) {
            if (currentValue.compareTo(bestValue[0]) > 0) {
                bestValue[0] = currentValue;
                System.arraycopy(currentQuantities, 0, bestQuantities, 0, currentQuantities.length);
            }
            return;
        }

        BigDecimal optimisticUpperBound = currentValue;
        for (int i = index; i < products.size(); i++) {
            ProductCandidate p = products.get(i);
            int maxUnits = computeMaxUnits(p, stockByMaterialId);
            optimisticUpperBound = optimisticUpperBound.add(p.price.multiply(BigDecimal.valueOf(maxUnits)));
        }
        if (optimisticUpperBound.compareTo(bestValue[0]) <= 0) {
            return;
        }

        ProductCandidate product = products.get(index);
        int maxUnits = computeMaxUnits(product, stockByMaterialId);

        for (int qty = maxUnits; qty >= 0; qty--) {
            currentQuantities[index] = qty;
            if (qty > 0) {
                for (Requirement req : product.requirements) {
                    BigDecimal required = req.quantityPerUnit.multiply(BigDecimal.valueOf(qty));
                    stockByMaterialId.put(req.rawMaterialId, stockByMaterialId.get(req.rawMaterialId).subtract(required));
                }
            }

            BigDecimal nextValue = currentValue.add(product.price.multiply(BigDecimal.valueOf(qty)));
            dfs(products, index + 1, stockByMaterialId, currentQuantities, nextValue, bestQuantities, bestValue);

            if (qty > 0) {
                for (Requirement req : product.requirements) {
                    BigDecimal required = req.quantityPerUnit.multiply(BigDecimal.valueOf(qty));
                    stockByMaterialId.put(req.rawMaterialId, stockByMaterialId.get(req.rawMaterialId).add(required));
                }
            }
            currentQuantities[index] = 0;
        }
    }

    private int computeMaxUnits(ProductCandidate product, Map<Long, BigDecimal> stockByMaterialId) {
        int maxUnits = Integer.MAX_VALUE;
        for (Requirement req : product.requirements) {
            BigDecimal stock = stockByMaterialId.getOrDefault(req.rawMaterialId, BigDecimal.ZERO);
            if (stock.compareTo(BigDecimal.ZERO) <= 0) {
                // Sem estoque para pelo menos um insumo => não é possível produzir
                return 0;
            }
            if (req.quantityPerUnit == null || req.quantityPerUnit.compareTo(BigDecimal.ZERO) <= 0) {
                // Dados antigos/invalidos: ignora este produto no plano (0 unidades)
                return 0;
            }
            BigDecimal units = stock.divide(req.quantityPerUnit, 0, RoundingMode.DOWN);
            int unitsInt = units.min(BigDecimal.valueOf(Integer.MAX_VALUE)).intValue();
            maxUnits = Math.min(maxUnits, unitsInt);
        }
        return maxUnits == Integer.MAX_VALUE ? 0 : maxUnits;
    }

    private record BestPlan(BigDecimal totalValue, int[] quantities) {
    }

    private record Requirement(Long rawMaterialId, BigDecimal quantityPerUnit) {
    }

    private record ProductCandidate(Long id, String code, String name, BigDecimal price, List<Requirement> requirements) {
        static ProductCandidate from(Product p) {
            List<Requirement> reqs = p.getComponents().stream()
                    .map(c -> new Requirement(
                            c.getRawMaterial().getId(),
                            c.getQuantityPerUnit()
                    ))
                    .toList();
            return new ProductCandidate(p.getId(), p.getCode(), p.getName(), p.getPrice(), reqs);
        }
    }
}


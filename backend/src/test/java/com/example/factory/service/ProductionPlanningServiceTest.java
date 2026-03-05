package com.example.factory.service;

import com.example.factory.domain.Product;
import com.example.factory.domain.ProductComponent;
import com.example.factory.domain.RawMaterial;
import com.example.factory.dto.ProductionPlanItemDto;
import com.example.factory.repository.ProductRepository;
import com.example.factory.repository.RawMaterialRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static java.util.List.of;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProductionPlanningServiceTest {

    @Test
    void shouldPrioritizeMoreProfitableProductWhenMaterialsConflict() {
        RawMaterial rm = new RawMaterial();
        rm.setId(1L);
        rm.setCode("RM1");
        rm.setName("Material 1");
        rm.setStockQuantity(new BigDecimal("10"));

        Product high = new Product();
        high.setId(1L);
        high.setCode("P_HIGH");
        high.setName("High profit");
        high.setPrice(new BigDecimal("100"));

        ProductComponent cHigh = new ProductComponent();
        cHigh.setProduct(high);
        cHigh.setRawMaterial(rm);
        cHigh.setQuantityPerUnit(new BigDecimal("2"));
        high.setComponents(of(cHigh));

        Product low = new Product();
        low.setId(2L);
        low.setCode("P_LOW");
        low.setName("Low profit");
        low.setPrice(new BigDecimal("50"));

        ProductComponent cLow = new ProductComponent();
        cLow.setProduct(low);
        cLow.setRawMaterial(rm);
        cLow.setQuantityPerUnit(new BigDecimal("2"));
        low.setComponents(of(cLow));

        ProductRepository productRepository = mock(ProductRepository.class);
        RawMaterialRepository rawMaterialRepository = mock(RawMaterialRepository.class);

        when(productRepository.findAll()).thenReturn(of(high, low));
        when(rawMaterialRepository.findAll()).thenReturn(of(rm));

        ProductionPlanningService service = new ProductionPlanningService(
                productRepository, rawMaterialRepository);

        List<ProductionPlanItemDto> plan = service.calculateBestPlan();

        assertThat(plan).hasSize(1);
        ProductionPlanItemDto item = plan.get(0);
        assertThat(item.productCode()).isEqualTo("P_HIGH");
        assertThat(item.quantityToProduce()).isEqualTo(5);
        assertThat(item.totalValue()).isEqualByComparingTo("500");
    }

    @Test
    void shouldMaximizeTotalValueEvenWhenGreedyByPriceFails() {
        RawMaterial rm1 = new RawMaterial();
        rm1.setId(1L);
        rm1.setCode("RM1");
        rm1.setName("Material 1");
        rm1.setStockQuantity(new BigDecimal("100"));

        RawMaterial rm2 = new RawMaterial();
        rm2.setId(2L);
        rm2.setCode("RM2");
        rm2.setName("Material 2");
        rm2.setStockQuantity(new BigDecimal("100"));

        Product p1 = new Product();
        p1.setId(1L);
        p1.setCode("P1");
        p1.setName("High single-shot");
        p1.setPrice(new BigDecimal("1000"));
        ProductComponent p1c1 = new ProductComponent();
        p1c1.setProduct(p1);
        p1c1.setRawMaterial(rm1);
        p1c1.setQuantityPerUnit(new BigDecimal("100"));
        p1.setComponents(of(p1c1));

        Product p2 = new Product();
        p2.setId(2L);
        p2.setCode("P2");
        p2.setName("Better total");
        p2.setPrice(new BigDecimal("19"));
        ProductComponent p2c1 = new ProductComponent();
        p2c1.setProduct(p2);
        p2c1.setRawMaterial(rm1);
        p2c1.setQuantityPerUnit(new BigDecimal("1"));
        ProductComponent p2c2 = new ProductComponent();
        p2c2.setProduct(p2);
        p2c2.setRawMaterial(rm2);
        p2c2.setQuantityPerUnit(new BigDecimal("1"));
        p2.setComponents(of(p2c1, p2c2));

        ProductRepository productRepository = mock(ProductRepository.class);
        RawMaterialRepository rawMaterialRepository = mock(RawMaterialRepository.class);

        when(productRepository.findAll()).thenReturn(of(p1, p2));
        when(rawMaterialRepository.findAll()).thenReturn(of(rm1, rm2));

        ProductionPlanningService service = new ProductionPlanningService(
                productRepository, rawMaterialRepository);

        List<ProductionPlanItemDto> plan = service.calculateBestPlan();

        assertThat(plan).hasSize(1);
        ProductionPlanItemDto item = plan.get(0);
        assertThat(item.productCode()).isEqualTo("P2");
        assertThat(item.quantityToProduce()).isEqualTo(100);
        assertThat(item.totalValue()).isEqualByComparingTo("1900");
    }

    @Test
    void shouldProduceIndependentProductsUpToTheirMaxima() {
        RawMaterial rm1 = new RawMaterial();
        rm1.setId(1L);
        rm1.setCode("RM1");
        rm1.setName("Material 1");
        rm1.setStockQuantity(new BigDecimal("10"));

        RawMaterial rm2 = new RawMaterial();
        rm2.setId(2L);
        rm2.setCode("RM2");
        rm2.setName("Material 2");
        rm2.setStockQuantity(new BigDecimal("8"));

        Product a = new Product();
        a.setId(1L);
        a.setCode("PA");
        a.setName("Product A");
        a.setPrice(new BigDecimal("7"));
        ProductComponent ac = new ProductComponent();
        ac.setProduct(a);
        ac.setRawMaterial(rm1);
        ac.setQuantityPerUnit(new BigDecimal("2"));
        a.setComponents(of(ac));

        Product b = new Product();
        b.setId(2L);
        b.setCode("PB");
        b.setName("Product B");
        b.setPrice(new BigDecimal("5"));
        ProductComponent bc = new ProductComponent();
        bc.setProduct(b);
        bc.setRawMaterial(rm2);
        bc.setQuantityPerUnit(new BigDecimal("1"));
        b.setComponents(of(bc));

        ProductRepository productRepository = mock(ProductRepository.class);
        RawMaterialRepository rawMaterialRepository = mock(RawMaterialRepository.class);

        when(productRepository.findAll()).thenReturn(of(a, b));
        when(rawMaterialRepository.findAll()).thenReturn(of(rm1, rm2));

        ProductionPlanningService service = new ProductionPlanningService(
                productRepository, rawMaterialRepository);

        List<ProductionPlanItemDto> plan = service.calculateBestPlan();

        assertThat(plan).hasSize(2);
        assertThat(plan).anySatisfy(item -> {
            if (item.productCode().equals("PA")) {
                assertThat(item.quantityToProduce()).isEqualTo(5);
                assertThat(item.totalValue()).isEqualByComparingTo("35");
            }
        });
        assertThat(plan).anySatisfy(item -> {
            if (item.productCode().equals("PB")) {
                assertThat(item.quantityToProduce()).isEqualTo(8);
                assertThat(item.totalValue()).isEqualByComparingTo("40");
            }
        });
    }
}


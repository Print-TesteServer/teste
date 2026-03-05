package com.example.factory.service;

import com.example.factory.domain.Product;
import com.example.factory.domain.ProductComponent;
import com.example.factory.domain.RawMaterial;
import com.example.factory.dto.ProductComponentDto;
import com.example.factory.dto.ProductDto;
import com.example.factory.repository.ProductRepository;
import com.example.factory.repository.RawMaterialRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static java.util.List.of;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductServiceTest {

    @Test
    void shouldCreateProductWithMappedComponents() {
        ProductRepository productRepository = mock(ProductRepository.class);
        RawMaterialRepository rawMaterialRepository = mock(RawMaterialRepository.class);

        RawMaterial rm = new RawMaterial();
        rm.setId(1L);
        rm.setCode("RM1");
        rm.setName("Steel");
        rm.setStockQuantity(new BigDecimal("100.0000"));

        when(rawMaterialRepository.findById(1L)).thenReturn(Optional.of(rm));

        Product saved = new Product();
        saved.setId(10L);
        saved.setCode("P1");
        saved.setName("Product 1");
        saved.setPrice(new BigDecimal("9.99"));
        ProductComponent comp = new ProductComponent();
        comp.setProduct(saved);
        comp.setRawMaterial(rm);
        comp.setQuantityPerUnit(new BigDecimal("2.5"));
        saved.setComponents(of(comp));

        when(productRepository.save(any(Product.class))).thenReturn(saved);

        ProductService service = new ProductService(productRepository, rawMaterialRepository);

        ProductComponentDto componentDto =
                new ProductComponentDto(1L, new BigDecimal("2.5"));
        ProductDto dto = new ProductDto(
                null, "P1", "Product 1", new BigDecimal("9.99"), of(componentDto));

        ProductDto result = service.create(dto);

        assertThat(result.id()).isEqualTo(10L);
        assertThat(result.code()).isEqualTo("P1");
        assertThat(result.name()).isEqualTo("Product 1");
        assertThat(result.price()).isEqualByComparingTo("9.99");
        assertThat(result.components()).hasSize(1);
        ProductComponentDto outComp = result.components().get(0);
        assertThat(outComp.rawMaterialId()).isEqualTo(1L);
        assertThat(outComp.quantityPerUnit()).isEqualByComparingTo("2.5");
    }

    @Test
    void shouldUpdateExistingProductAndReplaceComponents() {
        ProductRepository productRepository = mock(ProductRepository.class);
        RawMaterialRepository rawMaterialRepository = mock(RawMaterialRepository.class);

        RawMaterial rm = new RawMaterial();
        rm.setId(1L);
        rm.setCode("RM1");
        rm.setName("Steel");
        rm.setStockQuantity(new BigDecimal("100.0000"));

        when(rawMaterialRepository.findById(1L)).thenReturn(Optional.of(rm));

        Product existing = new Product();
        existing.setId(5L);
        existing.setCode("OLD");
        existing.setName("Old name");
        existing.setPrice(new BigDecimal("1.00"));
        ProductComponent oldComp = new ProductComponent();
        oldComp.setProduct(existing);
        oldComp.setRawMaterial(rm);
        oldComp.setQuantityPerUnit(new BigDecimal("1.0"));
        existing.getComponents().add(oldComp);

        when(productRepository.findById(5L)).thenReturn(Optional.of(existing));

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductService service = new ProductService(productRepository, rawMaterialRepository);

        ProductComponentDto newCompDto =
                new ProductComponentDto(1L, new BigDecimal("3.0"));
        ProductDto dto = new ProductDto(
                null, "NEW", "New name", new BigDecimal("2.50"), of(newCompDto));

        ProductDto result = service.update(5L, dto);

        verify(productRepository).save(captor.capture());
        Product saved = captor.getValue();

        assertThat(saved.getCode()).isEqualTo("NEW");
        assertThat(saved.getName()).isEqualTo("New name");
        assertThat(saved.getPrice()).isEqualByComparingTo("2.50");
        assertThat(saved.getComponents()).hasSize(1);
        ProductComponent savedComp = saved.getComponents().get(0);
        assertThat(savedComp.getRawMaterial().getId()).isEqualTo(1L);
        assertThat(savedComp.getQuantityPerUnit()).isEqualByComparingTo("3.0");

        // DTO returned back to caller should mirror entity state
        assertThat(result.code()).isEqualTo("NEW");
        assertThat(result.components()).hasSize(1);
        assertThat(result.components().get(0).quantityPerUnit()).isEqualByComparingTo("3.0");
    }

    @Test
    void shouldFailToUpdateWhenProductDoesNotExist() {
        ProductRepository productRepository = mock(ProductRepository.class);
        RawMaterialRepository rawMaterialRepository = mock(RawMaterialRepository.class);

        when(productRepository.findById(42L)).thenReturn(Optional.empty());

        ProductService service = new ProductService(productRepository, rawMaterialRepository);

        ProductDto dto = new ProductDto(
                null, "P", "Missing", BigDecimal.ONE, of(
                new ProductComponentDto(1L, BigDecimal.ONE)
        ));

        assertThatThrownBy(() -> service.update(42L, dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product not found");
    }

    @Test
    void shouldRejectProductWithoutComponents() {
        ProductRepository productRepository = mock(ProductRepository.class);
        RawMaterialRepository rawMaterialRepository = mock(RawMaterialRepository.class);
        ProductService service = new ProductService(productRepository, rawMaterialRepository);

        ProductDto dtoWithoutComponents = new ProductDto(
                null, "P1", "No components", BigDecimal.ONE, List.of());

        assertThatThrownBy(() -> service.create(dtoWithoutComponents))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product must have at least one component");
    }

    @Test
    void shouldRejectComponentWithNonPositiveQuantity() {
        ProductRepository productRepository = mock(ProductRepository.class);
        RawMaterialRepository rawMaterialRepository = mock(RawMaterialRepository.class);
        ProductService service = new ProductService(productRepository, rawMaterialRepository);

        ProductComponentDto invalidComp =
                new ProductComponentDto(1L, new BigDecimal("0.0"));
        ProductDto dto = new ProductDto(
                null, "P1", "Invalid quantity", BigDecimal.ONE, of(invalidComp));

        assertThatThrownBy(() -> service.create(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Quantity per unit must be greater than zero");
    }

    @Test
    void shouldRejectComponentWhenRawMaterialDoesNotExist() {
        ProductRepository productRepository = mock(ProductRepository.class);
        RawMaterialRepository rawMaterialRepository = mock(RawMaterialRepository.class);

        when(rawMaterialRepository.findById(1L)).thenReturn(Optional.empty());

        ProductService service = new ProductService(productRepository, rawMaterialRepository);

        ProductComponentDto comp =
                new ProductComponentDto(1L, new BigDecimal("1.0"));
        ProductDto dto = new ProductDto(
                null, "P1", "Unknown material", BigDecimal.ONE, of(comp));

        assertThatThrownBy(() -> service.create(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Raw material not found");
    }
}


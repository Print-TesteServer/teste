package com.example.factory.service;

import com.example.factory.domain.RawMaterial;
import com.example.factory.dto.RawMaterialDto;
import com.example.factory.repository.RawMaterialRepository;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RawMaterialServiceTest {

    @Test
    void shouldListAllMaterialsAsDtos() {
        RawMaterial rm = new RawMaterial();
        rm.setId(1L);
        rm.setCode("RM1");
        rm.setName("Steel");
        rm.setStockQuantity(new BigDecimal("10.0000"));

        RawMaterialRepository repository = mock(RawMaterialRepository.class);
        when(repository.findAll()).thenReturn(List.of(rm));

        RawMaterialService service = new RawMaterialService(repository);

        List<RawMaterialDto> result = service.findAll();

        assertThat(result).hasSize(1);
        RawMaterialDto dto = result.get(0);
        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.code()).isEqualTo("RM1");
        assertThat(dto.name()).isEqualTo("Steel");
        assertThat(dto.stockQuantity()).isEqualByComparingTo("10.0000");
    }

    @Test
    void shouldCreateMaterialFromDto() {
        RawMaterialDto input = new RawMaterialDto(null, "RM1", "Steel", new BigDecimal("5.0000"));

        RawMaterial saved = new RawMaterial();
        saved.setId(10L);
        saved.setCode("RM1");
        saved.setName("Steel");
        saved.setStockQuantity(new BigDecimal("5.0000"));

        RawMaterialRepository repository = mock(RawMaterialRepository.class);
        when(repository.save(any(RawMaterial.class))).thenReturn(saved);

        RawMaterialService service = new RawMaterialService(repository);

        RawMaterialDto result = service.create(input);

        assertThat(result.id()).isEqualTo(10L);
        assertThat(result.code()).isEqualTo("RM1");
        assertThat(result.name()).isEqualTo("Steel");
        assertThat(result.stockQuantity()).isEqualByComparingTo("5.0000");
    }

    @Test
    void shouldUpdateExistingMaterial() {
        RawMaterial existing = new RawMaterial();
        existing.setId(1L);
        existing.setCode("OLD");
        existing.setName("Old name");
        existing.setStockQuantity(new BigDecimal("1.0000"));

        RawMaterial updated = new RawMaterial();
        updated.setId(1L);
        updated.setCode("NEW");
        updated.setName("New name");
        updated.setStockQuantity(new BigDecimal("2.5000"));

        RawMaterialRepository repository = mock(RawMaterialRepository.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(updated);

        RawMaterialService service = new RawMaterialService(repository);

        RawMaterialDto dto = new RawMaterialDto(null, "NEW", "New name", new BigDecimal("2.5000"));
        RawMaterialDto result = service.update(1L, dto);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.code()).isEqualTo("NEW");
        assertThat(result.name()).isEqualTo("New name");
        assertThat(result.stockQuantity()).isEqualByComparingTo("2.5000");
    }

    @Test
    void shouldFailToUpdateWhenMaterialDoesNotExist() {
        RawMaterialRepository repository = mock(RawMaterialRepository.class);
        when(repository.findById(99L)).thenReturn(Optional.empty());

        RawMaterialService service = new RawMaterialService(repository);
        RawMaterialDto dto = new RawMaterialDto(null, "X", "Missing", BigDecimal.ZERO);

        assertThatThrownBy(() -> service.update(99L, dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Raw material not found");
    }

    @Test
    void shouldDeleteById() {
        RawMaterialRepository repository = mock(RawMaterialRepository.class);
        RawMaterialService service = new RawMaterialService(repository);

        service.delete(5L);

        verify(repository).deleteById(5L);
    }

    @Test
    void shouldTranslateIntegrityViolationOnDelete() {
        RawMaterialRepository repository = mock(RawMaterialRepository.class);
        doThrow(new DataIntegrityViolationException("FK violation"))
                .when(repository).deleteById(eq(7L));

        RawMaterialService service = new RawMaterialService(repository);

        assertThatThrownBy(() -> service.delete(7L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cannot delete raw material that is used by products");
    }
}


package com.example.factory.service;

import com.example.factory.domain.RawMaterial;
import com.example.factory.dto.RawMaterialDto;
import com.example.factory.repository.RawMaterialRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RawMaterialService {

    private final RawMaterialRepository repository;

    public RawMaterialService(RawMaterialRepository repository) {
        this.repository = repository;
    }

    public List<RawMaterialDto> findAll() {
        return repository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    public RawMaterialDto create(RawMaterialDto dto) {
        RawMaterial entity = new RawMaterial();
        entity.setCode(dto.code());
        entity.setName(dto.name());
        entity.setStockQuantity(dto.stockQuantity());
        return toDto(repository.save(entity));
    }

    public RawMaterialDto update(Long id, RawMaterialDto dto) {
        RawMaterial entity = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Raw material not found"));
        entity.setCode(dto.code());
        entity.setName(dto.name());
        entity.setStockQuantity(dto.stockQuantity());
        return toDto(repository.save(entity));
    }

    public void delete(Long id) {
        try {
            repository.deleteById(id);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("Cannot delete raw material that is used by products");
        }
    }

    private RawMaterialDto toDto(RawMaterial e) {
        return new RawMaterialDto(e.getId(), e.getCode(), e.getName(), e.getStockQuantity());
    }
}


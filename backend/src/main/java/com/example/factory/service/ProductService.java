package com.example.factory.service;

import com.example.factory.domain.Product;
import com.example.factory.domain.ProductComponent;
import com.example.factory.domain.RawMaterial;
import com.example.factory.dto.ProductComponentDto;
import com.example.factory.dto.ProductDto;
import com.example.factory.repository.ProductRepository;
import com.example.factory.repository.RawMaterialRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final RawMaterialRepository rawMaterialRepository;

    public ProductService(ProductRepository productRepository,
                          RawMaterialRepository rawMaterialRepository) {
        this.productRepository = productRepository;
        this.rawMaterialRepository = rawMaterialRepository;
    }

    public List<ProductDto> findAll() {
        return productRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    public ProductDto create(ProductDto dto) {
        Product product = new Product();
        product.setCode(dto.code());
        product.setName(dto.name());
        product.setPrice(dto.price());
        mapComponents(product, dto.components());
        return toDto(productRepository.save(product));
    }

    public ProductDto update(Long id, ProductDto dto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        product.setCode(dto.code());
        product.setName(dto.name());
        product.setPrice(dto.price());
        product.getComponents().clear();
        mapComponents(product, dto.components());
        return toDto(productRepository.save(product));
    }

    public void delete(Long id) {
        productRepository.deleteById(id);
    }

    private void mapComponents(Product product, List<ProductComponentDto> componentsDto) {
        if (componentsDto == null || componentsDto.isEmpty()) {
            throw new IllegalArgumentException("Product must have at least one component");
        }
        for (ProductComponentDto cDto : componentsDto) {
            if (cDto.quantityPerUnit() == null
                    || cDto.quantityPerUnit().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Quantity per unit must be greater than zero");
            }
            RawMaterial rm = rawMaterialRepository.findById(cDto.rawMaterialId())
                    .orElseThrow(() -> new IllegalArgumentException("Raw material not found"));
            ProductComponent c = new ProductComponent();
            c.setProduct(product);
            c.setRawMaterial(rm);
            c.setQuantityPerUnit(cDto.quantityPerUnit());
            product.getComponents().add(c);
        }
    }

    private ProductDto toDto(Product p) {
        List<ProductComponentDto> components = p.getComponents().stream()
                .map(c -> new ProductComponentDto(
                        c.getRawMaterial().getId(),
                        c.getQuantityPerUnit()
                ))
                .toList();
        return new ProductDto(p.getId(), p.getCode(), p.getName(), p.getPrice(), components);
    }
}


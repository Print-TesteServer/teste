package com.example.factory.controller;

import com.example.factory.dto.RawMaterialDto;
import com.example.factory.service.RawMaterialService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/raw-materials")
public class RawMaterialController {

    private final RawMaterialService service;

    public RawMaterialController(RawMaterialService service) {
        this.service = service;
    }

    @GetMapping
    public List<RawMaterialDto> list() {
        return service.findAll();
    }

    @PostMapping
    public RawMaterialDto create(@RequestBody RawMaterialDto dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public RawMaterialDto update(@PathVariable("id") Long id, @RequestBody RawMaterialDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") Long id) {
        service.delete(id);
    }
}


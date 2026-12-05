package com.example.lab2.service;

import com.example.lab2.model.SoftwareProduct;
import com.example.lab2.repository.SoftwareProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SoftwareProductService {

    private final SoftwareProductRepository repository;

    public SoftwareProductService(SoftwareProductRepository repository) {
        this.repository = repository;
    }

    public List<SoftwareProduct> findAll() { return repository.findAll(); }
    public Optional<SoftwareProduct> findById(Long id) { return repository.findById(id); }

    public SoftwareProduct create(SoftwareProduct product) {
        product.setId(null);
        return repository.save(product);
    }

    public Optional<SoftwareProduct> update(Long id, SoftwareProduct updates) {
        return repository.findById(id).map(existing -> {
            if (updates.getName() != null) existing.setName(updates.getName());
            if (updates.getResponsibleUserId() != null) existing.setResponsibleUserId(updates.getResponsibleUserId());
            if (updates.getCurrentVersion() != null) existing.setCurrentVersion(updates.getCurrentVersion());
            if (updates.getStatus() != null) existing.setStatus(updates.getStatus());
            return repository.save(existing);
        });
    }

    public boolean delete(Long id) {
        return repository.findById(id).map(product -> {
            repository.delete(product);
            return true;
        }).orElse(false);
    }
}
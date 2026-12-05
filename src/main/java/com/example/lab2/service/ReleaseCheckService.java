package com.example.lab2.service;

import com.example.lab2.model.ReleaseCheck;
import com.example.lab2.repository.ReleaseCheckRepository;
import com.example.lab2.repository.ProductReleaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ReleaseCheckService {

    private final ReleaseCheckRepository repository;
    private final ProductReleaseRepository releaseRepository;

    public ReleaseCheckService(ReleaseCheckRepository repository, ProductReleaseRepository releaseRepository) {
        this.repository = repository;
        this.releaseRepository = releaseRepository;
    }

    public List<ReleaseCheck> findAll() { return repository.findAll(); }
    public Optional<ReleaseCheck> findById(Long id) { return repository.findById(id); }

    public ReleaseCheck create(ReleaseCheck check) {
        check.setId(null);
        if (check.getRelease() == null || check.getRelease().getId() == null) throw new RuntimeException("Не указан релиз");
        check.setRelease(releaseRepository.findById(check.getRelease().getId()).orElseThrow(() -> new RuntimeException("Релиз не найден")));
        if (!"DRAFT".equals(check.getRelease().getStatus())) throw new RuntimeException("Проверки можно менять только у черновика");
        if (check.isMandatory() == null) check.setMandatory(true);
        if (check.getResult() == null) check.setResult("PENDING");
        return repository.save(check);
    }

    public Optional<ReleaseCheck> update(Long id, ReleaseCheck updates) {
        return repository.findById(id).map(existing -> {
            if (!"DRAFT".equals(existing.getRelease().getStatus())) throw new RuntimeException("Проверки выпущенного релиза нельзя менять");
            if (updates.getRelease() != null) existing.setRelease(releaseRepository.findById(updates.getRelease().getId()).orElseThrow(() -> new RuntimeException("Релиз не найден")));
            if (!"DRAFT".equals(existing.getRelease().getStatus())) throw new RuntimeException("Проверки можно менять только у черновика");
            if (updates.getCheckName() != null) existing.setCheckName(updates.getCheckName());
            if (updates.isMandatory() != null) existing.setMandatory(updates.isMandatory());
            if (updates.getResult() != null) existing.setResult(updates.getResult());
            return repository.save(existing);
        });
    }

    public boolean delete(Long id) {
        return repository.findById(id).map(check -> {
            if (!"DRAFT".equals(check.getRelease().getStatus())) throw new RuntimeException("Проверки выпущенного релиза нельзя удалять");
            repository.delete(check);
            return true;
        }).orElse(false);
    }
}
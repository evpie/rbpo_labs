package com.example.lab2.service;

import com.example.lab2.model.ProductRelease;
import com.example.lab2.model.ReleaseCheck;
import com.example.lab2.repository.DevelopmentTaskRepository;
import com.example.lab2.repository.ProductReleaseRepository;
import com.example.lab2.repository.ReleaseCheckRepository;
import com.example.lab2.repository.SoftwareProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProductReleaseService {

    private final ProductReleaseRepository repository;
    private final ReleaseCheckRepository checkRepository;
    private final DevelopmentTaskRepository taskRepository;
    private final SoftwareProductRepository productRepository;

    public ProductReleaseService(ProductReleaseRepository repository,
                                 ReleaseCheckRepository checkRepository,
                                 DevelopmentTaskRepository taskRepository, SoftwareProductRepository productRepository) {
        this.repository = repository;
        this.checkRepository = checkRepository;
        this.taskRepository = taskRepository;
        this.productRepository = productRepository;
    }

    public List<ProductRelease> findAll() { return repository.findAll(); }
    public Optional<ProductRelease> findById(Long id) { return repository.findById(id); }

    public ProductRelease create(ProductRelease release) {
        release.setId(null);
        if (release.getProduct() == null || release.getProduct().getId() == null) throw new RuntimeException("Не указан продукт");
        release.setProduct(productRepository.findById(release.getProduct().getId()).orElseThrow(() -> new RuntimeException("Продукт не найден")));
        if (release.getStatus() != null && !"DRAFT".equals(release.getStatus())) throw new RuntimeException("Новый релиз должен быть DRAFT");
        release.setStatus("DRAFT");
        release.setReleaseDate(LocalDateTime.now());
        return repository.save(release);
    }

    public Optional<ProductRelease> update(Long id, ProductRelease updates) {
        return repository.findById(id).map(existing -> {
            if (!"DRAFT".equals(existing.getStatus()) && (updates.getProduct() != null || updates.getVersionNumber() != null || (updates.getStatus() != null && !"DEPRECATED".equals(updates.getStatus())))) throw new RuntimeException("Выпущенный релиз можно только пометить устаревшим");
            if (updates.getProduct() != null) existing.setProduct(productRepository.findById(updates.getProduct().getId()).orElseThrow(() -> new RuntimeException("Продукт не найден")));
            if (updates.getVersionNumber() != null) existing.setVersionNumber(updates.getVersionNumber());
            if ("RELEASED".equals(updates.getStatus())) throw new RuntimeException("Для выпуска используйте publish");
            if (updates.getStatus() != null) existing.setStatus(updates.getStatus());
            return repository.save(existing);
        });
    }

    public boolean delete(Long id) {
        return repository.findById(id).map(release -> {
            repository.delete(release);
            return true;
        }).orElse(false);
    }

    public ProductRelease publishRelease(Long releaseId) {
        ProductRelease release = repository.findById(releaseId)
                .orElseThrow(() -> new RuntimeException("Релиз не найден"));

        if (!"DRAFT".equals(release.getStatus())) throw new RuntimeException("Опубликовать можно только черновик");
        List<ReleaseCheck> checks = checkRepository.findByRelease_Id(releaseId);
        if (checks.stream().noneMatch(c -> Boolean.TRUE.equals(c.isMandatory()))) {
            throw new RuntimeException("У релиза нет обязательных проверок");
        }
        boolean hasFailedMandatoryCheck = checks.stream()
                .anyMatch(check -> Boolean.TRUE.equals(check.isMandatory()) && !"PASSED".equals(check.getResult()));

        if (hasFailedMandatoryCheck) {
            throw new RuntimeException("Нельзя выпустить релиз: есть проваленные обязательные проверки");
        }

        boolean hasUnfinishedTasks = taskRepository
                .findByProduct_IdAndVersion(release.getProduct().getId(), release.getVersionNumber())
                .stream().anyMatch(task -> !"DONE".equals(task.getStatus()));

        if (hasUnfinishedTasks) {
            throw new RuntimeException("Нельзя выпустить релиз: есть незавершенные задачи для этой версии");
        }

        release.setStatus("RELEASED");
        release.setReleaseDate(LocalDateTime.now());
        release.getProduct().setCurrentVersion(release.getVersionNumber());
        release.getProduct().setStatus("RELEASED");
        productRepository.save(release.getProduct());
        return repository.save(release);
    }

    public ProductRelease createReleaseWithChecks(ProductRelease release) {
        release.setId(null);
        if (release.getProduct() == null || release.getProduct().getId() == null) throw new RuntimeException("Не указан продукт");
        release.setProduct(productRepository.findById(release.getProduct().getId()).orElseThrow(() -> new RuntimeException("Продукт не найден")));
        if (release.getStatus() != null && !"DRAFT".equals(release.getStatus())) throw new RuntimeException("Новый релиз должен быть DRAFT");
        release.setStatus("DRAFT");
        release.setReleaseDate(LocalDateTime.now());
        if (release.getStatus() == null) release.setStatus("DRAFT");

        ProductRelease savedRelease = repository.save(release);

        String[] defaultChecks = {"Проверка кода", "Проверка на вирусы", "Проверка UI"};
        for (String checkName : defaultChecks) {
            ReleaseCheck check = new ReleaseCheck();
            check.setRelease(savedRelease); // Привязываем объект, а не ID
            check.setCheckName(checkName);
            check.setMandatory(true);
            check.setResult("PENDING");
            checkRepository.save(check);
        }

        return savedRelease;
    }
}
package com.example.lab2.repository;

import com.example.lab2.model.DevelopmentTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DevelopmentTaskRepository extends JpaRepository<DevelopmentTask, Long> {
    List<DevelopmentTask> findByAssignee_Id(Long userId);
    List<DevelopmentTask> findByProduct_IdAndVersion(Long productId, String version);
}
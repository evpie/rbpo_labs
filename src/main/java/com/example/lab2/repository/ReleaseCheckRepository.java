package com.example.lab2.repository;

import com.example.lab2.model.ReleaseCheck;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReleaseCheckRepository extends JpaRepository<ReleaseCheck, Long> {
    List<ReleaseCheck> findByRelease_Id(Long releaseId);
}
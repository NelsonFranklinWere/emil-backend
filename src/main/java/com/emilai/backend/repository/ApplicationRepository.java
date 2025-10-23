package com.emilai.backend.repository;

import com.emilai.backend.model.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, UUID> {
    
    List<Application> findByJobId(String jobId);
    
    List<Application> findByStatus(String status);
    
    Optional<Application> findByApplicationId(UUID applicationId);
    
    List<Application> findByEmail(String email);

    long countByJobId(String jobId);

    long countByJobIdAndStatus(String jobId, String status);
    
    long countByCreatedAtAfter(java.time.LocalDateTime dateTime);
}
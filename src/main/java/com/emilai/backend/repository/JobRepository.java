package com.emilai.backend.repository;

import com.emilai.backend.model.Company;
import com.emilai.backend.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JobRepository extends JpaRepository<Job, UUID> {
    List<Job> findByCompanyOrderByCreatedAtDesc(Company company);
    Optional<Job> findByIdAndCompany(UUID id, Company company);

    @Query("SELECT j FROM Job j WHERE j.status = 'ACTIVE' ORDER BY j.createdAt DESC")
    List<Job> findAllActiveJobs();

    @Query("SELECT COUNT(j) FROM Job j WHERE j.company = :company")
    long countByCompany(@Param("company") Company company);

    @Query("SELECT j FROM Job j WHERE j.status = 'ACTIVE' AND j.deadline < CURRENT_TIMESTAMP")
    java.util.List<Job> findExpiredActiveJobs();
}
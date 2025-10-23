package com.emilai.backend.repository;

import com.emilai.backend.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CompanyRepository extends JpaRepository<Company, UUID> {
    Optional<Company> findByEmail(String email);
    boolean existsByEmail(String email);
    Optional<Company> findByGoogleId(String googleId);
    Optional<Company> findByEmailVerificationToken(String token);
    Optional<Company> findByResetPasswordToken(String token);
}
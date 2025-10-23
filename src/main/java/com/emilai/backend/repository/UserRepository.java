package com.emilai.backend.repository;

import com.emilai.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    Optional<User> findByGoogleId(String googleId);

    @Query("SELECT u FROM User u WHERE u.email = :email AND u.company.id = :companyId")
    Optional<User> findByEmailAndCompanyId(@Param("email") String email, @Param("companyId") UUID companyId);

    @Query("SELECT u FROM User u WHERE u.company.id = :companyId")
    List<User> findByCompanyId(@Param("companyId") UUID companyId);

    @Query("SELECT u FROM User u WHERE u.company.id = :companyId AND u.role.name = :roleName")
    List<User> findByCompanyIdAndRoleName(@Param("companyId") UUID companyId, @Param("roleName") String roleName);

    @Query("SELECT u FROM User u WHERE u.emailVerificationToken = :token")
    Optional<User> findByEmailVerificationToken(@Param("token") String token);

    @Query("SELECT u FROM User u WHERE u.resetPasswordToken = :token")
    Optional<User> findByResetPasswordToken(@Param("token") String token);

    @Query("SELECT u FROM User u WHERE u.company.id = :companyId AND u.isActive = true")
    List<User> findActiveUsersByCompanyId(@Param("companyId") UUID companyId);

    boolean existsByEmailAndCompanyId(String email, UUID companyId);

    @Query("SELECT COUNT(u) FROM User u WHERE u.company.id = :companyId")
    long countByCompanyId(@Param("companyId") UUID companyId);

    @Query("SELECT u FROM User u WHERE u.emailVerificationExpires < :expiryTime")
    List<User> findByEmailVerificationExpiresBefore(@Param("expiryTime") LocalDateTime expiryTime);
}

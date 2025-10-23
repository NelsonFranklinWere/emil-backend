package com.emilai.backend.config;

import com.emilai.backend.model.Company;
import com.emilai.backend.repository.CompanyRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(CompanyRepository companyRepository, PasswordEncoder passwordEncoder) {
        this.companyRepository = companyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // Create a sample company if none exists
        if (companyRepository.count() == 0) {
            Company company = new Company();
            company.setName("Emil AI Demo Company");
            company.setEmail("demo@emilai.com");
            company.setPasswordHash(passwordEncoder.encode("password"));
            company.setCreatedAt(LocalDateTime.now());

            companyRepository.save(company);
            System.out.println("Sample company created: demo@emilai.com / password");
        }
    }
}
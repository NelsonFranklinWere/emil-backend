package com.emilai.backend.service;

import com.emilai.backend.dto.GoogleAuthRequest;
import com.emilai.backend.model.Company;
import com.emilai.backend.repository.CompanyRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;

@Service
public class GoogleOAuthService {

    private final CompanyRepository companyRepository;
    private final WebClient webClient;

    @Value("${google.client-id}")
    private String googleClientId;

    public GoogleOAuthService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
        this.webClient = WebClient.builder()
                .baseUrl("https://oauth2.googleapis.com")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public Company authenticateWithGoogle(GoogleAuthRequest request) {
        try {
            // Verify the Google ID token
            GoogleUserInfo userInfo = verifyGoogleToken(request.getIdToken());
            
            if (userInfo == null) {
                throw new RuntimeException("Invalid Google token");
            }

            // Check if user already exists
            Company existingCompany = companyRepository.findByGoogleId(userInfo.getId())
                    .orElse(companyRepository.findByEmail(userInfo.getEmail()).orElse(null));

            if (existingCompany != null) {
                // Update existing user with Google info if not already linked
                if (existingCompany.getGoogleId() == null) {
                    existingCompany.setGoogleId(userInfo.getId());
                    existingCompany.setGoogleEmail(userInfo.getEmail());
                    existingCompany.setProfilePictureUrl(userInfo.getPicture());
                    existingCompany.setEmailVerified(true);
                    companyRepository.save(existingCompany);
                }
                return existingCompany;
            } else {
                // Create new user
                Company newCompany = createCompanyFromGoogleUser(userInfo, request);
                return companyRepository.save(newCompany);
            }
        } catch (Exception e) {
            throw new RuntimeException("Google authentication failed: " + e.getMessage());
        }
    }

    private GoogleUserInfo verifyGoogleToken(String idToken) {
        try {
            String url = String.format("/tokeninfo?id_token=%s", idToken);
            
            JsonNode response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            if (response != null && response.has("aud") && response.get("aud").asText().equals(googleClientId)) {
                GoogleUserInfo userInfo = new GoogleUserInfo();
                userInfo.setId(response.get("sub").asText());
                userInfo.setEmail(response.get("email").asText());
                userInfo.setName(response.get("name").asText());
                userInfo.setPicture(response.get("picture").asText());
                userInfo.setEmailVerified(response.get("email_verified").asBoolean());
                return userInfo;
            }
            return null;
        } catch (Exception e) {
            throw new RuntimeException("Failed to verify Google token: " + e.getMessage());
        }
    }

    private Company createCompanyFromGoogleUser(GoogleUserInfo userInfo, GoogleAuthRequest request) {
        Company company = new Company();
        company.setName(userInfo.getName());
        company.setEmail(userInfo.getEmail());
        company.setGoogleId(userInfo.getId());
        company.setGoogleEmail(userInfo.getEmail());
        company.setProfilePictureUrl(userInfo.getPicture());
        company.setEmailVerified(userInfo.isEmailVerified());
        company.setIsActive(true);
        company.setCreatedAt(LocalDateTime.now());

        // Set company details if provided
        if (request.getCompanyName() != null) {
            company.setCompanyName(request.getCompanyName());
        }
        if (request.getIndustry() != null) {
            company.setIndustry(request.getIndustry());
        }
        if (request.getCompanySize() != null) {
            company.setCompanySize(request.getCompanySize());
        }
        if (request.getWebsite() != null) {
            company.setWebsite(request.getWebsite());
        }
        if (request.getPhoneNumber() != null) {
            company.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getAddress() != null) {
            company.setAddress(request.getAddress());
        }
        if (request.getCity() != null) {
            company.setCity(request.getCity());
        }
        if (request.getState() != null) {
            company.setState(request.getState());
        }
        if (request.getCountry() != null) {
            company.setCountry(request.getCountry());
        }
        if (request.getPostalCode() != null) {
            company.setPostalCode(request.getPostalCode());
        }

        return company;
    }

    private static class GoogleUserInfo {
        private String id;
        private String email;
        private String name;
        private String picture;
        private boolean emailVerified;

        // Getters and Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getPicture() { return picture; }
        public void setPicture(String picture) { this.picture = picture; }

        public boolean isEmailVerified() { return emailVerified; }
        public void setEmailVerified(boolean emailVerified) { this.emailVerified = emailVerified; }
    }
}

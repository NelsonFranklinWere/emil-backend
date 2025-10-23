package com.emilai.backend.config;

import com.emilai.backend.model.Role;
import com.emilai.backend.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class RoleDataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Override
    public void run(String... args) throws Exception {
        // Create default roles if they don't exist
        createRoleIfNotExists(Role.ADMIN, "System Administrator", "Full access to all features and user management");
        createRoleIfNotExists(Role.HR_MANAGER, "HR Manager", "Manage jobs, applications, and team members");
        createRoleIfNotExists(Role.ANALYST, "Data Analyst", "View reports and analytics");
        createRoleIfNotExists(Role.RECRUITER, "Recruiter", "Manage job postings and review applications");
    }

    private void createRoleIfNotExists(String name, String description, String detailedDescription) {
        if (!roleRepository.existsByName(name)) {
            Role role = new Role();
            role.setName(name);
            role.setDescription(description);
            role.setIsActive(true);
            roleRepository.save(role);
        }
    }
}

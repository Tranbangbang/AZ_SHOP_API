package org.vn.az_shop.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.vn.az_shop.model.Account;
import org.vn.az_shop.model.Role;
import org.vn.az_shop.model.UserRole;
import org.vn.az_shop.repository.IAccountRepository;
import org.vn.az_shop.repository.IRoleRepository;
import org.vn.az_shop.service.IDataInitializationService;

import java.util.HashSet;
import java.util.Set;

import java.time.LocalDateTime;

@Service
@Slf4j
public class DataInitializationServiceImpl implements IDataInitializationService, CommandLineRunner {
    
    @Autowired
    private IRoleRepository roleRepository;

    @Autowired
    private IAccountRepository accountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        log.info("Starting data initialization...");
        initializeDefaultRoles();
        initializeDefaultAdmin();
        log.info("Data initialization completed.");
    }
    
    @Override
    public void initializeDefaultRoles() {
        try {
            // Tạo role USER nếu chưa tồn tại
            if (!roleRepository.existsByName("USER")) {
                Role userRole = new Role();
                userRole.setName("USER");
                userRole.setDescription(0); // 0 for normal user
                userRole.setStatus(true);
                userRole.setCreatedAt(LocalDateTime.now());
                userRole.setUpdatedAt(LocalDateTime.now());
                
                roleRepository.save(userRole);
                log.info("Created default USER role");
            } else {
                log.info("USER role already exists");
            }
            
            // Tạo role ADMIN nếu chưa tồn tại
            if (!roleRepository.existsByName("ADMIN")) {
                Role adminRole = new Role();
                adminRole.setName("ADMIN");
                adminRole.setDescription(1); // 1 for admin
                adminRole.setStatus(true);
                adminRole.setCreatedAt(LocalDateTime.now());
                adminRole.setUpdatedAt(LocalDateTime.now());
                
                roleRepository.save(adminRole);
                log.info("Created default ADMIN role");
            } else {
                log.info("ADMIN role already exists");
            }
            
        } catch (Exception e) {
            log.error("Error initializing default roles", e);
        }
    }

    private void initializeDefaultAdmin() {
        try {
            // Kiểm tra xem đã có admin chưa
            if (!accountRepository.findByEmail("admin@azshop.com").isPresent()) {
                // Tìm role ADMIN
                Role adminRole = roleRepository.findByName("ADMIN")
                        .orElseThrow(() -> new RuntimeException("ADMIN role not found"));

                // Tạo admin account
                Account adminAccount = Account.builder()
                        .username("admin")
                        .email("admin@azshop.com")
                        .password(passwordEncoder.encode("admin123"))
                        .isActive(true)
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build();

                // Lưu account
                Account savedAdmin = accountRepository.save(adminAccount);

                // Tạo UserRole
                UserRole adminUserRole = new UserRole();
                adminUserRole.setAccount(savedAdmin);
                adminUserRole.setRole(adminRole);

                // Cập nhật userRoles cho account
                Set<UserRole> userRoles = new HashSet<>();
                userRoles.add(adminUserRole);
                savedAdmin.setUserRoles(userRoles);

                // Lưu lại account với userRoles
                accountRepository.save(savedAdmin);

                log.info("Created default admin account: admin@azshop.com / admin123");
            } else {
                log.info("Default admin account already exists");
            }

        } catch (Exception e) {
            log.error("Error initializing default admin", e);
        }
    }
}

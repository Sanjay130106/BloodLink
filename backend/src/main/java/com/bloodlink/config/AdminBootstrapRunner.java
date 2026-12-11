package com.bloodlink.config;

import com.bloodlink.entity.User;
import com.bloodlink.enums.Role;
import com.bloodlink.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@Profile({"dev", "local"})
public class AdminBootstrapRunner implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(AdminBootstrapRunner.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    public AdminBootstrapRunner(UserRepository userRepository,
                                PasswordEncoder passwordEncoder,
                                Environment environment) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.environment = environment;
    }

    @Override
    public void run(ApplicationArguments args) {
        // Multi-layer defense: halt startup immediately if production profile is active anywhere
        String[] activeProfiles = environment.getActiveProfiles();
        for (String profile : activeProfiles) {
            if ("prod".equalsIgnoreCase(profile) || "production".equalsIgnoreCase(profile)) {
                logger.error("[AdminBootstrap] FATAL: Production profile ('{}') is active alongside dev/local profile. Halting startup.", profile);
                throw new IllegalStateException("Security violation: Development admin bootstrap cannot be enabled when production profile is active.");
            }
        }

        String adminEmail = environment.getProperty("BLOODLINK_ADMIN_EMAIL");
        String adminName = environment.getProperty("BLOODLINK_ADMIN_NAME");
        String adminPassword = environment.getProperty("BLOODLINK_ADMIN_PASSWORD");

        if (!StringUtils.hasText(adminEmail) || !StringUtils.hasText(adminName) || !StringUtils.hasText(adminPassword)) {
            logger.debug("[AdminBootstrap] Skipped: BLOODLINK_ADMIN_EMAIL, BLOODLINK_ADMIN_NAME, or BLOODLINK_ADMIN_PASSWORD not set.");
            return;
        }

        String normalizedEmail = adminEmail.trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            logger.debug("[AdminBootstrap] Skipped: Account already exists for email: {}", normalizedEmail);
            return;
        }

        String hashedPassword = passwordEncoder.encode(adminPassword.trim());
        User adminUser = new User(adminName.trim(), normalizedEmail, hashedPassword, Role.ROLE_ADMIN);
        userRepository.save(adminUser);

        // Password is NEVER logged. Email is logged at WARN for visibility in dev.
        logger.warn("[AdminBootstrap] Development admin account created for email: {}. Ensure credentials are secure and never used in production.", normalizedEmail);
    }
}

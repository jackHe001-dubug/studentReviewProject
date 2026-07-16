package com.learning.platform.config;

import com.learning.platform.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class AdminSeedRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeedRunner.class);

    private final UserService userService;

    public AdminSeedRunner(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void run(String... args) {
        userService.createAdminIfAbsent("admin", "admin123");
        log.info("Seed admin ready: username=admin, password=admin123 (dev only)");
    }
}

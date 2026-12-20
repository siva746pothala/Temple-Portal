package com.temple.web;

import com.temple.web.entity.AdminUser;
import com.temple.web.repository.AdminUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class TempleApplication {

    private static final Logger log = LoggerFactory.getLogger(TempleApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(TempleApplication.class, args);
    }

    @Bean
    CommandLineRunner seedInitialAdmin(
            AdminUserRepository repo,
            PasswordEncoder encoder,
            @Value("${app.admin.bootstrap-username:admin}") String initUser,
            @Value("${app.admin.bootstrap-password:}") String initPass) {
        return args -> {
            if (repo.count() == 0) {
                if (initPass == null || initPass.length() < 4) {
                    log.warn("No admin user exists. Set ADMIN_INIT_PASS (>= 12 chars) to bootstrap initial admin.");
                    return;
                }
                AdminUser admin = new AdminUser();
                admin.setUsername(initUser.trim());
                admin.setPasswordHash(encoder.encode(initPass));
                admin.setRole("ROLE_ADMIN");
                admin.setEnabled(true);
                repo.save(admin);
                log.info("Bootstrapped initial admin account: {}", initUser);
            }
        };
    }
}

package com.lctx9.techstore.config;

import com.lctx9.techstore.entity.user.Role;
import com.lctx9.techstore.entity.user.User;
import com.lctx9.techstore.repository.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DatabaseSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedAdminUser();
    }

    private void seedAdminUser() {
        if (userRepository.findByEmail("admin@techstore.com").isEmpty()) {
            User admin = User.builder()
                    .email("admin@techstore.com")
                    .password(passwordEncoder.encode("adminpassword"))
                    .role(Role.ADMIN)
                    .active(true)
                    .build();
            userRepository.save(admin);
            System.out.println("Default ADMIN account seeded successfully: admin@techstore.com / adminpassword");
        }
    }
}

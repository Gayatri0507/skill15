package com.corporate.portal;

import com.corporate.portal.entity.User;
import com.corporate.portal.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class CorporatePortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(CorporatePortalApplication.class, args);
    }

    @Bean
    public CommandLineRunner seedData(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole("ADMIN");
                userRepository.save(admin);
                System.out.println(">> Admin user created: username=admin, password=admin123");
            }

            if (userRepository.findByUsername("employee").isEmpty()) {
                User emp = new User();
                emp.setUsername("employee");
                emp.setPassword(passwordEncoder.encode("emp123"));
                emp.setRole("EMPLOYEE");
                userRepository.save(emp);
                System.out.println(">> Employee user created: username=employee, password=emp123");
            }
        };
    }
}

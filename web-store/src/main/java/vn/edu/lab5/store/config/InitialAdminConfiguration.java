package vn.edu.lab5.store.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import vn.edu.lab5.store.service.StoreAccountService;

@Configuration
public class InitialAdminConfiguration {
    @Bean
    CommandLineRunner createInitialAdmin(
            StoreAccountService accounts,
            @Value("${store.admin.email}") String email,
            @Value("${store.admin.password}") String password) {
        return args -> accounts.ensureAdmin(email, password);
    }
}

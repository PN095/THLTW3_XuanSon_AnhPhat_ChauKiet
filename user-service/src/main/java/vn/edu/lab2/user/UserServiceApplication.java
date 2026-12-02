package vn.edu.lab2.user;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import vn.edu.lab2.user.domain.UserEntity;
import vn.edu.lab2.user.repository.UserRepository;

import java.util.List;

@SpringBootApplication
public class UserServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner seedUser(UserRepository users) {
        return args -> {
            List<UserEntity> samples = List.of(
                    new UserEntity("Nguyen An", "an@example.com", "0900000001"),
                    new UserEntity("Tran Binh", "binh@example.com", "0900000002"),
                    new UserEntity("Le Chi", "chi@example.com", "0900000003"),
                    new UserEntity("Pham Dung", "dung@example.com", "0900000004"),
                    new UserEntity("Hoang Giang", "giang@example.com", "0900000005"));
            for (UserEntity sample : samples) {
                if (!users.existsByEmail(sample.getEmail())) {
                    users.save(sample);
                }
            }
        };
    }
}

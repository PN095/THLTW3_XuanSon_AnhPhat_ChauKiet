package vn.edu.lab2.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.lab2.user.domain.UserEntity;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    boolean existsByEmail(String email);
}

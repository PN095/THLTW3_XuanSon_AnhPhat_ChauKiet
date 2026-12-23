package vn.edu.lab5.store.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.lab5.store.domain.StoreAccount;

public interface StoreAccountRepository extends JpaRepository<StoreAccount, Long> {
    Optional<StoreAccount> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    List<StoreAccount> findAllByOrderByCreatedAtDesc();
}

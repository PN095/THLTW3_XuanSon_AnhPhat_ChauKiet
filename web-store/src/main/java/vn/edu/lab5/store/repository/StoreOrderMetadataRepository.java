package vn.edu.lab5.store.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.lab5.store.domain.StoreOrderMetadata;

public interface StoreOrderMetadataRepository extends JpaRepository<StoreOrderMetadata, Long> {
    List<StoreOrderMetadata> findAllByOrderByCreatedAtDesc();
    List<StoreOrderMetadata> findByAccountIdOrderByCreatedAtDesc(Long accountId);
    Optional<StoreOrderMetadata> findByOrderId(Long orderId);
}

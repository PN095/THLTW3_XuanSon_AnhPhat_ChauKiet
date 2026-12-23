package vn.edu.lab1.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.lab1.order.domain.OrderEntity;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
}

package vn.edu.lab1.product.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.lab1.product.domain.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    java.util.Optional<Category> findByName(String name);
}

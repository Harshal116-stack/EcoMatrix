package com.ecomatrix.repository;
import com.ecomatrix.entity.Product;
import com.ecomatrix.entity.ProductStatus;
import com.ecomatrix.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByStatus(ProductStatus status);
    List<Product> findByFarmer(User farmer);
    List<Product> findByFarmerOrderByCreatedAtDesc(User farmer);
    List<Product> findByStatusOrderByCreatedAtDesc(ProductStatus status);
    List<Product> findByStatusAndCategory(ProductStatus status, String category);
}

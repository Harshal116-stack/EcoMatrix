package com.ecomatrix.service;
import com.ecomatrix.entity.Product;
import com.ecomatrix.entity.ProductStatus;
import com.ecomatrix.entity.User;
import com.ecomatrix.repository.ProductRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    public ProductService(ProductRepository productRepository) { this.productRepository = productRepository; }

    public static double estimateCarbonSaved(double quantityKg) { return Math.round(quantityKg * 0.31 * 10.0) / 10.0; }

    public Product save(Product product) {
        if (product.getCarbonSaved() == null || product.getCarbonSaved() == 0.0) {
            product.setCarbonSaved(estimateCarbonSaved(product.getQuantity()));
        }
        if (product.getName() == null || product.getName().isBlank()) {
            product.setName(product.getCategory());
        }
        if (product.getLatitude() == null || product.getLongitude() == null) {
            product.setLatitude(product.getLatitudeOrDefault());
            product.setLongitude(product.getLongitudeOrDefault());
        }
        return productRepository.save(product);
    }
    public List<Product> findActive() { return productRepository.findByStatusOrderByCreatedAtDesc(ProductStatus.ACTIVE); }
    public List<Product> findActiveByCategory(String category) { return productRepository.findByStatusAndCategory(ProductStatus.ACTIVE, category); }
    public List<Product> findByFarmer(User farmer) { return productRepository.findByFarmerOrderByCreatedAtDesc(farmer); }
    public Product findById(Long id) { return productRepository.findById(id).orElseThrow(); }
    public void delete(Long id) { productRepository.deleteById(id); }
    public void markSold(Product product) { product.setStatus(ProductStatus.SOLD); productRepository.save(product); }
}

package com.ecomatrix.repository;
import com.ecomatrix.entity.Bid;
import com.ecomatrix.entity.BidStatus;
import com.ecomatrix.entity.Product;
import com.ecomatrix.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BidRepository extends JpaRepository<Bid, Long> {
    List<Bid> findByProduct(Product product);
    List<Bid> findByProductOrderByCreatedAtDesc(Product product);
    List<Bid> findByCompanyOrderByCreatedAtDesc(User company);
    List<Bid> findByProduct_FarmerOrderByCreatedAtDesc(User farmer);
    List<Bid> findByProduct_FarmerAndStatusOrderByCreatedAtDesc(User farmer, BidStatus status);
    long countByProduct_FarmerAndStatus(User farmer, BidStatus status);
}

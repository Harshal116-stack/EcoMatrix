package com.ecomatrix.repository;
import com.ecomatrix.entity.Purchase;
import com.ecomatrix.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {
    List<Purchase> findByFarmerOrderByPurchaseDateDesc(User farmer);
    List<Purchase> findByCompanyOrderByPurchaseDateDesc(User company);
}

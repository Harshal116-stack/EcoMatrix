package com.ecomatrix.service;
import com.ecomatrix.entity.PaymentStatus;
import com.ecomatrix.entity.Purchase;
import com.ecomatrix.entity.User;
import com.ecomatrix.repository.PurchaseRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PurchaseService {
    private final PurchaseRepository purchaseRepository;
    public PurchaseService(PurchaseRepository purchaseRepository) { this.purchaseRepository = purchaseRepository; }

    public List<Purchase> findForFarmer(User farmer) { return purchaseRepository.findByFarmerOrderByPurchaseDateDesc(farmer); }
    public List<Purchase> findForCompany(User company) { return purchaseRepository.findByCompanyOrderByPurchaseDateDesc(company); }
    public List<Purchase> findAll() { return purchaseRepository.findAll(); }
    public void togglePaymentStatus(Long id) {
        Purchase purchase = purchaseRepository.findById(id).orElseThrow();
        purchase.setPaymentStatus(purchase.getPaymentStatus() == PaymentStatus.PAID ? PaymentStatus.PENDING : PaymentStatus.PAID);
        purchaseRepository.save(purchase);
    }
}

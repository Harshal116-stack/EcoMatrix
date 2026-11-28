package com.ecomatrix.service;
import com.ecomatrix.entity.*;
import com.ecomatrix.repository.BidRepository;
import com.ecomatrix.repository.PurchaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class BidService {
    private final BidRepository bidRepository;
    private final PurchaseRepository purchaseRepository;
    private final ProductService productService;
    private final UserService userService;
    private final NotificationService notificationService;

    public BidService(BidRepository bidRepository, PurchaseRepository purchaseRepository,
                       ProductService productService, UserService userService,
                       NotificationService notificationService) {
        this.bidRepository = bidRepository;
        this.purchaseRepository = purchaseRepository;
        this.productService = productService;
        this.userService = userService;
        this.notificationService = notificationService;
    }

    public Bid place(Product product, User company, double pricePerUnit, String message) {
        Bid bid = new Bid();
        bid.setProduct(product);
        bid.setCompany(company);
        bid.setPricePerUnit(pricePerUnit);
        bid.setAmount(pricePerUnit * product.getQuantity());
        bid.setMessage(message);
        bid = bidRepository.save(bid);
        notificationService.notify(product.getFarmer(),
                "New bid received on " + product.getName(),
                company.getFullName() + " placed \u20B9" + pricePerUnit + "/" + product.getUnit() + " on your listing.",
                "bid");
        return bid;
    }

    public List<Bid> findForFarmer(User farmer) { return bidRepository.findByProduct_FarmerOrderByCreatedAtDesc(farmer); }
    public List<Bid> findForCompany(User company) { return bidRepository.findByCompanyOrderByCreatedAtDesc(company); }
    public long countPendingForFarmer(User farmer) { return bidRepository.countByProduct_FarmerAndStatus(farmer, BidStatus.PENDING); }

    @Transactional
    public void accept(Bid bid) {
        bid.setStatus(BidStatus.ACCEPTED);
        bidRepository.save(bid);

        Product product = bid.getProduct();
        productService.markSold(product);

        Purchase purchase = new Purchase();
        purchase.setProduct(product);
        purchase.setBid(bid);
        purchase.setFarmer(product.getFarmer());
        purchase.setCompany(bid.getCompany());
        purchase.setFinalPrice(bid.getAmount());
        purchase.setPaymentStatus(PaymentStatus.PENDING);
        purchase.setCarbonSaved(product.getCarbonSaved());
        purchaseRepository.save(purchase);

        for (Bid other : bidRepository.findByProductOrderByCreatedAtDesc(product)) {
            if (!other.getId().equals(bid.getId()) && other.getStatus() == BidStatus.PENDING) {
                other.setStatus(BidStatus.REJECTED);
                bidRepository.save(other);
                notificationService.notify(other.getCompany(),
                        "Bid not selected", "Your bid on " + product.getName() + " wasn't selected this time.", "bid");
            }
        }

        User farmer = product.getFarmer();
        farmer.setEarnings((farmer.getEarnings() == null ? 0 : farmer.getEarnings()) + bid.getAmount());
        userService.save(farmer);

        User company = bid.getCompany();
        company.setCarbonSaved((company.getCarbonSaved() == null ? 0 : company.getCarbonSaved()) + (product.getCarbonSaved() / 1000.0));
        company.setGreenScore((company.getGreenScore() == null ? 0 : company.getGreenScore()) + 15);
        userService.save(company);

        notificationService.notify(farmer, "Bid accepted",
                "You accepted " + company.getFullName() + "'s bid on " + product.getName() + ".", "sale");
        notificationService.notify(company, "Bid accepted by farmer",
                farmer.getFullName() + " accepted your bid on " + product.getName() + ".", "bid");
    }

    public void reject(Bid bid) {
        bid.setStatus(BidStatus.REJECTED);
        bidRepository.save(bid);
        notificationService.notify(bid.getCompany(),
                "Bid rejected", "Your bid on " + bid.getProduct().getName() + " was rejected.", "bid");
    }

    public Bid findById(Long id) { return bidRepository.findById(id).orElseThrow(); }
}

package com.ecomatrix.controller;

import com.ecomatrix.entity.Product;
import com.ecomatrix.entity.ProductStatus;
import com.ecomatrix.entity.Purchase;
import com.ecomatrix.entity.Role;
import com.ecomatrix.repository.ProductRepository;
import com.ecomatrix.repository.PurchaseRepository;
import com.ecomatrix.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    private final ProductRepository productRepository;
    private final PurchaseRepository purchaseRepository;
    private final UserRepository userRepository;

    public HomeController(ProductRepository productRepository, 
                          PurchaseRepository purchaseRepository, 
                          UserRepository userRepository) {
        this.productRepository = productRepository;
        this.purchaseRepository = purchaseRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    public String index(Model model) {
        List<Product> allProducts = productRepository.findAll();
        List<Purchase> allPurchases = purchaseRepository.findAll();

        // Calculate real live metrics directly from the database
        double totalBiomassDivertedKg = allPurchases.stream()
                .filter(p -> p.getProduct() != null)
                .mapToDouble(p -> p.getProduct().getQuantity())
                .sum();

        // If purchases are fresh, include total active listed biomass for market volume
        double totalBiomassListedKg = allProducts.stream()
                .mapToDouble(Product::getQuantity)
                .sum();

        double displayBiomassKg = totalBiomassDivertedKg > 0 ? totalBiomassDivertedKg : totalBiomassListedKg;

        double totalCarbonAvoidedKg = allPurchases.stream()
                .mapToDouble(p -> p.getCarbonSaved() != null ? p.getCarbonSaved() : 0.0)
                .sum();

        if (totalCarbonAvoidedKg == 0.0) {
            totalCarbonAvoidedKg = allProducts.stream()
                    .mapToDouble(p -> p.getCarbonSaved() != null ? p.getCarbonSaved() : 0.0)
                    .sum();
        }

        double totalCarbonAvoidedTons = totalCarbonAvoidedKg / 1000.0;

        double totalRevenuePaid = allPurchases.stream()
                .mapToDouble(Purchase::getFinalPrice)
                .sum();

        long farmerCount = userRepository.findByRole(Role.FARMER).size();
        long companyCount = userRepository.findByRole(Role.COMPANY).size();
        long activeProductsCount = allProducts.stream()
                .filter(p -> p.getStatus() == ProductStatus.ACTIVE)
                .count();

        model.addAttribute("totalBiomassKg", displayBiomassKg);
        model.addAttribute("totalCarbonTons", totalCarbonAvoidedTons);
        model.addAttribute("totalRevenuePaid", totalRevenuePaid);
        model.addAttribute("farmerCount", farmerCount);
        model.addAttribute("companyCount", companyCount);
        model.addAttribute("activeProductsCount", activeProductsCount);
        model.addAttribute("activeProducts", productRepository.findByStatusOrderByCreatedAtDesc(ProductStatus.ACTIVE));

        return "index";
    }

    @GetMapping("/about")
    public String about() { return "about"; }

    @GetMapping("/contact")
    public String contact() { return "contact"; }

    @GetMapping("/login")
    public String login() { return "login"; }
}

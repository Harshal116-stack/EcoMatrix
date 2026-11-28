package com.ecomatrix.controller;
import com.ecomatrix.entity.*;
import com.ecomatrix.repository.BidRepository;
import com.ecomatrix.repository.RequirementRepository;
import com.ecomatrix.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final UserService userService;
    private final ProductService productService;
    private final PurchaseService purchaseService;
    private final BidRepository bidRepository;
    private final RequirementRepository requirementRepository;
    private final PlatformSettingsService settingsService;

    public AdminController(UserService userService, ProductService productService, PurchaseService purchaseService,
                            BidRepository bidRepository, RequirementRepository requirementRepository,
                            PlatformSettingsService settingsService) {
        this.userService = userService;
        this.productService = productService;
        this.purchaseService = purchaseService;
        this.bidRepository = bidRepository;
        this.requirementRepository = requirementRepository;
        this.settingsService = settingsService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<Purchase> purchases = purchaseService.findAll();
        model.addAttribute("farmerCount", userService.findByRole(Role.FARMER).size());
        model.addAttribute("companyCount", userService.findByRole(Role.COMPANY).size());
        model.addAttribute("productCount", productService.findActive().size());
        model.addAttribute("transactionCount", purchases.size());
        model.addAttribute("pendingBidCount", bidRepository.findAll().stream().filter(b -> b.getStatus() == BidStatus.PENDING).count());
        model.addAttribute("pendingVerificationCount",
                userService.findByRole(Role.FARMER).stream().filter(u -> !u.isVerified()).count()
                + userService.findByRole(Role.COMPANY).stream().filter(u -> !u.isVerified()).count());
        model.addAttribute("totalCarbonSaved", purchases.stream().mapToDouble(Purchase::getCarbonSaved).sum());
        model.addAttribute("totalRevenue", purchases.stream().mapToDouble(Purchase::getFinalPrice).sum());
        return "admin/dashboard";
    }

    @GetMapping("/farmers")
    public String farmers(Model model) { model.addAttribute("farmers", userService.findByRole(Role.FARMER)); return "admin/farmers"; }

    @PostMapping("/farmers/{id}/toggle-verify")
    public String toggleFarmer(@PathVariable Long id) { userService.toggleVerified(id); return "redirect:/admin/farmers"; }

    @GetMapping("/companies")
    public String companies(Model model) { model.addAttribute("companies", userService.findByRole(Role.COMPANY)); return "admin/companies"; }

    @PostMapping("/companies/{id}/toggle-verify")
    public String toggleCompany(@PathVariable Long id) { userService.toggleVerified(id); return "redirect:/admin/companies"; }

    @GetMapping("/products")
    public String products(Model model) { model.addAttribute("products", productService.findActive()); return "admin/products"; }

    @PostMapping("/products/{id}/remove")
    public String removeProduct(@PathVariable Long id) { productService.delete(id); return "redirect:/admin/products"; }

    @GetMapping("/bids")
    public String bids(Model model) { model.addAttribute("bids", bidRepository.findAll()); return "admin/bids"; }

    @PostMapping("/bids/{id}/cancel")
    public String cancelBid(@PathVariable Long id) {
        Bid bid = bidRepository.findById(id).orElseThrow();
        if (bid.getStatus() == BidStatus.PENDING) { bid.setStatus(BidStatus.REJECTED); bidRepository.save(bid); }
        return "redirect:/admin/bids";
    }

    @GetMapping("/requirements")
    public String requirements(Model model) { model.addAttribute("requirements", requirementRepository.findAllByOrderByCreatedAtDesc()); return "admin/requirements"; }

    @PostMapping("/requirements/{id}/delete")
    public String deleteRequirement(@PathVariable Long id) { requirementRepository.deleteById(id); return "redirect:/admin/requirements"; }

    @GetMapping("/transactions")
    public String transactions(Model model) { model.addAttribute("purchases", purchaseService.findAll()); return "admin/transactions"; }

    @PostMapping("/transactions/{id}/toggle-payment")
    public String togglePayment(@PathVariable Long id) { purchaseService.togglePaymentStatus(id); return "redirect:/admin/transactions"; }

    @GetMapping("/settings")
    public String settings(Model model) { model.addAttribute("settings", settingsService.get()); return "admin/settings"; }

    @PostMapping("/settings")
    public String saveSettings(@RequestParam Integer pointsPerTransaction,
                                @RequestParam Double carbonFactorPerKg,
                                @RequestParam Integer platinumThreshold,
                                @RequestParam(required = false) Boolean manualVerificationRequired) {
        PlatformSettings settings = settingsService.get();
        settings.setPointsPerTransaction(pointsPerTransaction);
        settings.setCarbonFactorPerKg(carbonFactorPerKg);
        settings.setPlatinumThreshold(platinumThreshold);
        settings.setManualVerificationRequired(manualVerificationRequired != null && manualVerificationRequired);
        settingsService.save(settings);
        return "redirect:/admin/settings?saved=true";
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        List<Purchase> purchases = purchaseService.findAll();
        model.addAttribute("purchases", purchases);
        model.addAttribute("farmers", userService.findByRole(Role.FARMER));
        model.addAttribute("companies", userService.findByRole(Role.COMPANY));
        model.addAttribute("products", productService.findActive());
        model.addAttribute("totalRevenue", purchases.stream().mapToDouble(Purchase::getFinalPrice).sum());
        model.addAttribute("totalCarbonSaved", purchases.stream().mapToDouble(Purchase::getCarbonSaved).sum());
        model.addAttribute("generatedDate", java.time.LocalDate.now());
        return "admin/reports";
    }
}

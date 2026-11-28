package com.ecomatrix.controller;
import com.ecomatrix.config.CustomUserDetails;
import com.ecomatrix.dto.BidForm;
import com.ecomatrix.entity.*;
import com.ecomatrix.service.*;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/company")
public class CompanyController {
    private final ProductService productService;
    private final BidService bidService;
    private final PurchaseService purchaseService;
    private final RequirementService requirementService;
    private final NotificationService notificationService;
    private final UserService userService;
    private final PlatformSettingsService platformSettingsService;

    public CompanyController(ProductService productService, BidService bidService,
                              PurchaseService purchaseService, RequirementService requirementService,
                              NotificationService notificationService, UserService userService,
                              PlatformSettingsService platformSettingsService) {
        this.productService = productService;
        this.bidService = bidService;
        this.purchaseService = purchaseService;
        this.requirementService = requirementService;
        this.notificationService = notificationService;
        this.userService = userService;
        this.platformSettingsService = platformSettingsService;
    }

    private User me(CustomUserDetails principal) { return principal.getUser(); }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        User company = me(principal);
        List<Purchase> purchases = purchaseService.findForCompany(company);
        List<Bid> bids = bidService.findForCompany(company);

        double totalSpend = purchases.stream().mapToDouble(Purchase::getFinalPrice).sum();
        double totalVolumeProcuredKg = purchases.stream()
                .filter(p -> p.getProduct() != null)
                .mapToDouble(p -> p.getProduct().getQuantity())
                .sum();

        int currentScore = company.getGreenScore() != null ? company.getGreenScore() : 0;
        int nextTierTarget = currentScore < 250 ? 250 : (currentScore < 500 ? 500 : (currentScore < 1000 ? 1000 : 2000));
        int pointsNeeded = Math.max(0, nextTierTarget - currentScore);
        int tierProgressPercent = Math.min(100, (currentScore * 100) / nextTierTarget);

        String currentTier = currentScore >= 1000 ? "Platinum" : (currentScore >= 500 ? "Gold" : (currentScore >= 250 ? "Silver" : "Bronze"));
        String nextTier = currentScore >= 1000 ? "Evergreen Leader" : (currentScore >= 500 ? "Platinum" : (currentScore >= 250 ? "Gold" : "Silver"));

        model.addAttribute("company", company);
        model.addAttribute("products", productService.findActive());
        model.addAttribute("purchaseCount", purchases.size());
        model.addAttribute("purchases", purchases);
        model.addAttribute("activeBidCount", bids.stream().filter(b -> b.getStatus() == BidStatus.PENDING).count());
        model.addAttribute("unreadNotifs", notificationService.unreadCount(company));
        model.addAttribute("totalSpend", totalSpend);
        model.addAttribute("totalVolumeProcuredKg", totalVolumeProcuredKg);
        model.addAttribute("currentScore", currentScore);
        model.addAttribute("nextTierTarget", nextTierTarget);
        model.addAttribute("pointsNeeded", pointsNeeded);
        model.addAttribute("tierProgressPercent", tierProgressPercent);
        model.addAttribute("currentTier", currentTier);
        model.addAttribute("nextTier", nextTier);
        model.addAttribute("recentBids", bids.stream().limit(5).toList());
        return "company/dashboard";
    }

    @GetMapping("/marketplace")
    public String marketplace(@RequestParam(required = false) String category, Model model) {
        List<Product> products = (category == null || category.isBlank()) ? productService.findActive() : productService.findActiveByCategory(category);
        model.addAttribute("products", products);
        model.addAttribute("selectedCategory", category);
        return "company/marketplace";
    }

    @GetMapping("/product/{id}")
    public String productDetails(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
        model.addAttribute("bidForm", new BidForm());
        return "company/product-details";
    }

    @PostMapping("/product/{id}/bid")
    public String placeBid(@AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long id,
                            @Valid @ModelAttribute("bidForm") BidForm form, BindingResult result, Model model) {
        Product product = productService.findById(id);
        if (result.hasErrors()) { model.addAttribute("product", product); return "company/product-details"; }
        bidService.place(product, me(principal), form.getPricePerUnit(), form.getMessage());
        return "redirect:/company/my-bids";
    }

    @GetMapping("/my-bids")
    public String myBids(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("bids", bidService.findForCompany(me(principal)));
        return "company/my-bids";
    }

    @GetMapping("/purchase-history")
    public String purchaseHistory(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("purchases", purchaseService.findForCompany(me(principal)));
        return "company/purchase-history";
    }

    @GetMapping("/requirement-board")
    public String requirementBoard(Model model) {
        model.addAttribute("requirements", requirementService.findAll());
        return "company/requirement-board";
    }

    @PostMapping("/requirement-board")
    public String postRequirement(@AuthenticationPrincipal CustomUserDetails principal,
                                   @RequestParam String product, @RequestParam String quantity,
                                   @RequestParam String budget, @RequestParam String location,
                                   @RequestParam(required = false) String deliveryDate,
                                   @RequestParam(required = false) String notes) {
        Requirement req = new Requirement();
        req.setCompany(me(principal));
        req.setProduct(product);
        req.setQuantity(quantity);
        req.setBudget(budget);
        req.setLocation(location);
        req.setNotes(notes);
        if (deliveryDate != null && !deliveryDate.isBlank()) { req.setDeliveryDate(LocalDate.parse(deliveryDate)); }
        requirementService.save(req);
        return "redirect:/company/requirement-board";
    }

    @GetMapping("/map")
    public String map(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        User company = me(principal);
        model.addAttribute("company", company);
        model.addAttribute("products", productService.findActive());
        model.addAttribute("farmers", userService.findByRole(Role.FARMER));
        model.addAttribute("requirements", requirementService.findAll());
        return "company/map";
    }

    @GetMapping("/sustainability")
    public String sustainability(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        User company = me(principal);
        model.addAttribute("company", company);
        model.addAttribute("settings", platformSettingsService.get());
        model.addAttribute("purchases", purchaseService.findForCompany(company));
        return "company/sustainability";
    }

    @GetMapping("/reports")
    public String reports(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        User company = me(principal);
        List<Purchase> purchases = purchaseService.findForCompany(company);
        List<Bid> bids = bidService.findForCompany(company);
        List<Requirement> reqs = requirementService.findAll().stream().filter(r -> r.getCompany().getId().equals(company.getId())).toList();
        model.addAttribute("company", company);
        model.addAttribute("purchases", purchases);
        model.addAttribute("bids", bids);
        model.addAttribute("requirements", reqs);
        model.addAttribute("totalSpend", purchases.stream().mapToDouble(Purchase::getFinalPrice).sum());
        model.addAttribute("generatedDate", java.time.LocalDate.now());
        return "company/reports";
    }

    @GetMapping("/notifications")
    public String notifications(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("notifications", notificationService.findForUser(me(principal)));
        return "company/notifications";
    }

    @PostMapping("/notifications/mark-all-read")
    public String markAllRead(@AuthenticationPrincipal CustomUserDetails principal) {
        notificationService.markAllRead(me(principal));
        return "redirect:/company/notifications";
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("company", me(principal));
        return "company/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal CustomUserDetails principal,
                                 @RequestParam String fullName, @RequestParam String phone,
                                 @RequestParam(required = false) String location,
                                 @RequestParam(required = false) String industryType,
                                 @RequestParam(required = false) String address,
                                 @RequestParam(required = false) String bio) {
        User company = me(principal);
        company.setFullName(fullName);
        company.setPhone(phone);
        if (location != null && !location.isBlank()) {
            company.setLocation(location);
            company.setLatitude(company.getLatitudeOrDefault());
            company.setLongitude(company.getLongitudeOrDefault());
        }
        company.setIndustryType(industryType);
        company.setAddress(address);
        company.setBio(bio);
        userService.save(company);
        return "redirect:/company/profile";
    }
}

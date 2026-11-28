package com.ecomatrix.controller;
import com.ecomatrix.config.CustomUserDetails;
import com.ecomatrix.dto.ProductForm;
import com.ecomatrix.entity.*;
import com.ecomatrix.service.*;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/farmer")
public class FarmerController {
    private final ProductService productService;
    private final BidService bidService;
    private final PurchaseService purchaseService;
    private final NotificationService notificationService;
    private final UserService userService;
    private final FileStorageService fileStorageService;
    private final RequirementService requirementService;

    public FarmerController(ProductService productService, BidService bidService,
                             PurchaseService purchaseService, NotificationService notificationService,
                             UserService userService, FileStorageService fileStorageService,
                             RequirementService requirementService) {
        this.productService = productService;
        this.bidService = bidService;
        this.purchaseService = purchaseService;
        this.notificationService = notificationService;
        this.userService = userService;
        this.fileStorageService = fileStorageService;
        this.requirementService = requirementService;
    }

    private User me(CustomUserDetails principal) { return principal.getUser(); }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        User farmer = me(principal);
        List<Product> myProducts = productService.findByFarmer(farmer);
        List<Purchase> mySales = purchaseService.findForFarmer(farmer);

        double totalRevenue = mySales.stream().mapToDouble(Purchase::getFinalPrice).sum();
        double totalCarbonSavedKg = mySales.stream().mapToDouble(Purchase::getCarbonSaved).sum();
        if (totalCarbonSavedKg == 0.0) {
            totalCarbonSavedKg = myProducts.stream().mapToDouble(Product::getCarbonSaved).sum();
        }

        double totalVolumeSoldKg = mySales.stream()
                .filter(s -> s.getProduct() != null)
                .mapToDouble(s -> s.getProduct().getQuantity())
                .sum();
        double totalVolumeListedKg = myProducts.stream().mapToDouble(Product::getQuantity).sum();

        int farmerGreenScore = (int) Math.round((totalCarbonSavedKg / 100.0) + (mySales.size() * 15));

        model.addAttribute("farmer", farmer);
        model.addAttribute("products", myProducts);
        model.addAttribute("activeCount", myProducts.stream().filter(p -> p.getStatus() == ProductStatus.ACTIVE).count());
        model.addAttribute("pendingBids", bidService.countPendingForFarmer(farmer));
        model.addAttribute("unreadNotifs", notificationService.unreadCount(farmer));
        model.addAttribute("isNewFarmer", myProducts.isEmpty());
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("totalCarbonSavedKg", totalCarbonSavedKg);
        model.addAttribute("totalCarbonTons", totalCarbonSavedKg / 1000.0);
        model.addAttribute("totalVolumeSoldKg", totalVolumeSoldKg);
        model.addAttribute("totalVolumeListedKg", totalVolumeListedKg);
        model.addAttribute("farmerGreenScore", farmerGreenScore);
        model.addAttribute("recentBids", bidService.findForFarmer(farmer).stream().limit(5).toList());
        return "farmer/dashboard";
    }

    @GetMapping("/tutorial")
    public String tutorial() { return "farmer/tutorial"; }

    @GetMapping("/upload-product")
    public String uploadForm(Model model) {
        model.addAttribute("productForm", new ProductForm());
        return "farmer/upload-product";
    }

    @PostMapping("/upload-product")
    public String uploadSubmit(@AuthenticationPrincipal CustomUserDetails principal,
                                @Valid @ModelAttribute("productForm") ProductForm form,
                                BindingResult result,
                                @RequestParam(value = "image", required = false) MultipartFile image,
                                Model model) {
        if (result.hasErrors()) { return "farmer/upload-product"; }
        Product product = new Product();
        product.setFarmer(me(principal));
        product.setCategory(form.getCategory());
        product.setName(form.getCategory());
        product.setQuantity(form.getQuantity());
        product.setPrice(form.getPrice());
        product.setDescription(form.getDescription());
        product.setLocation(form.getLocation());
        try {
            product.setImagePath(fileStorageService.storeProductImage(image));
        } catch (IllegalArgumentException badFile) {
            model.addAttribute("imageError", badFile.getMessage());
            return "farmer/upload-product";
        } catch (IOException ioEx) {
            model.addAttribute("imageError", "Could not save the photo \u2014 please try again.");
            return "farmer/upload-product";
        }
        productService.save(product);
        return "redirect:/farmer/my-listings";
    }

    @GetMapping("/my-listings")
    public String myListings(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("products", productService.findByFarmer(me(principal)));
        return "farmer/my-listings";
    }

    @GetMapping("/product/{id}")
    public String productDetails(@PathVariable Long id, Model model) {
        Product product = productService.findById(id);
        model.addAttribute("product", product);
        model.addAttribute("bids", bidService.findForFarmer(product.getFarmer()).stream()
                .filter(b -> b.getProduct().getId().equals(id)).toList());
        return "farmer/product-details";
    }

    @GetMapping("/received-bids")
    public String receivedBids(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("bids", bidService.findForFarmer(me(principal)));
        return "farmer/received-bids";
    }

    @PostMapping("/bids/{id}/accept")
    public String acceptBid(@PathVariable Long id) { bidService.accept(bidService.findById(id)); return "redirect:/farmer/received-bids"; }

    @PostMapping("/bids/{id}/reject")
    public String rejectBid(@PathVariable Long id) { bidService.reject(bidService.findById(id)); return "redirect:/farmer/received-bids"; }

    @GetMapping("/sales-history")
    public String salesHistory(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        List<Purchase> sales = purchaseService.findForFarmer(me(principal));
        model.addAttribute("sales", sales);
        model.addAttribute("totalRevenue", sales.stream().mapToDouble(Purchase::getFinalPrice).sum());
        model.addAttribute("totalCarbon", sales.stream().mapToDouble(Purchase::getCarbonSaved).sum());
        return "farmer/sales-history";
    }

    @GetMapping("/reports")
    public String reports(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        User farmer = me(principal);
        List<Product> products = productService.findByFarmer(farmer);
        List<Purchase> sales = purchaseService.findForFarmer(farmer);
        List<Bid> bids = bidService.findForFarmer(farmer);
        model.addAttribute("farmer", farmer);
        model.addAttribute("products", products);
        model.addAttribute("sales", sales);
        model.addAttribute("bids", bids);
        model.addAttribute("totalRevenue", sales.stream().mapToDouble(Purchase::getFinalPrice).sum());
        model.addAttribute("totalCarbon", sales.stream().mapToDouble(Purchase::getCarbonSaved).sum());
        model.addAttribute("generatedDate", java.time.LocalDate.now());
        return "farmer/reports";
    }

    @GetMapping("/notifications")
    public String notifications(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("notifications", notificationService.findForUser(me(principal)));
        return "farmer/notifications";
    }

    @PostMapping("/notifications/mark-all-read")
    public String markAllRead(@AuthenticationPrincipal CustomUserDetails principal) {
        notificationService.markAllRead(me(principal));
        return "redirect:/farmer/notifications";
    }

    @GetMapping("/map")
    public String map(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        User farmer = me(principal);
        model.addAttribute("farmer", farmer);
        model.addAttribute("companies", userService.findByRole(Role.COMPANY));
        model.addAttribute("requirements", requirementService.findAll());
        model.addAttribute("myProducts", productService.findByFarmer(farmer));
        model.addAttribute("allProducts", productService.findActive());
        return "farmer/map";
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("farmer", me(principal));
        return "farmer/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal CustomUserDetails principal,
                                 @RequestParam String fullName, @RequestParam String phone,
                                 @RequestParam(required = false) String location,
                                 @RequestParam(required = false) String address,
                                 @RequestParam(required = false) String bio,
                                 @RequestParam(required = false) String preferredBiomass) {
        User farmer = me(principal);
        farmer.setFullName(fullName);
        farmer.setPhone(phone);
        if (location != null && !location.isBlank()) {
            farmer.setLocation(location);
            farmer.setLatitude(farmer.getLatitudeOrDefault());
            farmer.setLongitude(farmer.getLongitudeOrDefault());
        }
        farmer.setAddress(address);
        farmer.setBio(bio);
        farmer.setPreferredBiomass(preferredBiomass);
        userService.save(farmer);
        return "redirect:/farmer/profile";
    }
}

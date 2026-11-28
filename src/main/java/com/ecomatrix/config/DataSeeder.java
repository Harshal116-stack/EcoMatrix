package com.ecomatrix.config;
import com.ecomatrix.entity.*;
import com.ecomatrix.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final BidRepository bidRepository;
    private final PurchaseRepository purchaseRepository;
    private final NotificationRepository notificationRepository;
    private final RequirementRepository requirementRepository;
    private final PlatformSettingsRepository platformSettingsRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, ProductRepository productRepository,
                       BidRepository bidRepository, PurchaseRepository purchaseRepository,
                       NotificationRepository notificationRepository,
                       RequirementRepository requirementRepository,
                       PlatformSettingsRepository platformSettingsRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.bidRepository = bidRepository;
        this.purchaseRepository = purchaseRepository;
        this.notificationRepository = notificationRepository;
        this.requirementRepository = requirementRepository;
        this.platformSettingsRepository = platformSettingsRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (platformSettingsRepository.count() == 0) {
            platformSettingsRepository.save(new PlatformSettings());
        }
        if (userRepository.count() > 0) {
            // Enforce single predetermined admin: ensure only admin@ecomatrix.demo is ADMIN
            boolean adminExists = false;
            for (User u : userRepository.findAll()) {
                if ("admin@ecomatrix.demo".equalsIgnoreCase(u.getEmail())) {
                    u.setRole(Role.ADMIN);
                    adminExists = true;
                } else if (u.getRole() == Role.ADMIN) {
                    // Downgrade any unauthorized admin registrations
                    u.setRole(Role.COMPANY);
                }
                if (u.getLatitude() == null || u.getLongitude() == null) {
                    u.setLatitude(u.getLatitudeOrDefault());
                    u.setLongitude(u.getLongitudeOrDefault());
                }
                if (u.getBio() == null && u.getRole() == Role.FARMER) {
                    u.setBio("Sustainable agri-residue producer committed to zero-burning practices.");
                } else if (u.getBio() == null && u.getRole() == Role.COMPANY) {
                    u.setBio("Circular economy buyer procuring biomass for clean energy and green packaging.");
                }
                userRepository.save(u);
            }
            if (!adminExists) {
                User admin = new User("System Administrator", "admin@ecomatrix.demo", passwordEncoder.encode("password123"), Role.ADMIN);
                admin.setLocation("Kalyan, Maharashtra");
                admin.setLatitude(19.2403); admin.setLongitude(73.1305);
                userRepository.save(admin);
            }
            for (Product p : productRepository.findAll()) {
                if (p.getLatitude() == null || p.getLongitude() == null) {
                    p.setLatitude(p.getLatitudeOrDefault());
                    p.setLongitude(p.getLongitudeOrDefault());
                    productRepository.save(p);
                }
            }
            return;
        }

        String pwd = passwordEncoder.encode("password123");

        User ramesh = new User("Ramesh Patil", "ramesh@ecomatrix.demo", pwd, Role.FARMER);
        ramesh.setPhone("+91 98200 11234"); ramesh.setLocation("Nashik, Maharashtra"); ramesh.setEarnings(52400.0);
        ramesh.setLatitude(19.9975); ramesh.setLongitude(73.7898);
        ramesh.setBio("Pioneering organic farmer with 15+ acres supplying premium Rice Husk and Wheat Straw.");
        ramesh.setPreferredBiomass("Rice Husk, Wheat Straw");
        userRepository.save(ramesh);

        User suresh = new User("Suresh Kadam", "suresh@ecomatrix.demo", pwd, Role.FARMER);
        suresh.setPhone("+91 98200 55678"); suresh.setLocation("Kolhapur, Maharashtra"); suresh.setEarnings(31800.0);
        suresh.setLatitude(16.7050); suresh.setLongitude(74.2433);
        suresh.setBio("Sugarcane farmer cooperative leader diverting 50+ tons of bagasse from open burn annually.");
        suresh.setPreferredBiomass("Sugarcane Bagasse");
        userRepository.save(suresh);

        User greenFuel = new User("GreenFuel Industries", "greenfuel@ecomatrix.demo", pwd, Role.COMPANY);
        greenFuel.setPhone("+91 87000 45211"); greenFuel.setLocation("Nashik, Maharashtra");
        greenFuel.setLatitude(20.0112); greenFuel.setLongitude(73.7909);
        greenFuel.setIndustryType("Biofuel"); greenFuel.setGstNumber("27AAECG1234F1Z5");
        greenFuel.setGreenScore(980); greenFuel.setCarbonSaved(12.5);
        greenFuel.setBio("Industrial bio-briquette & ethanol plant with monthly requirement of 40+ MT agro-residue.");
        userRepository.save(greenFuel);

        User ecoPack = new User("EcoPack Solutions", "ecopack@ecomatrix.demo", pwd, Role.COMPANY);
        ecoPack.setPhone("+91 87000 66223"); ecoPack.setLocation("Kolhapur, Maharashtra");
        ecoPack.setLatitude(16.6913); ecoPack.setLongitude(74.2289);
        ecoPack.setIndustryType("Packaging"); ecoPack.setGstNumber("27AAECE5678F1Z2");
        ecoPack.setGreenScore(920); ecoPack.setCarbonSaved(11.2);
        ecoPack.setBio("Biodegradable packaging manufacturer converting sugarcane bagasse into molded tableware.");
        userRepository.save(ecoPack);

        User admin = new User("System Administrator", "admin@ecomatrix.demo", pwd, Role.ADMIN);
        admin.setLocation("Kalyan, Maharashtra");
        admin.setLatitude(19.2403); admin.setLongitude(73.1305);
        userRepository.save(admin);

        Product p1 = new Product();
        p1.setName("Rice Husk"); p1.setCategory("Rice Husk"); p1.setFarmer(ramesh);
        p1.setQuantity(2400.0); p1.setPrice(9.0); p1.setCarbonSaved(320.0);
        p1.setLocation(ramesh.getLocation());
        p1.setLatitude(19.9975); p1.setLongitude(73.7898);
        p1.setDescription("Freshly collected rice husk from this season's harvest, sun-dried and ready for pickup.");
        productRepository.save(p1);

        Product p2 = new Product();
        p2.setName("Sugarcane Bagasse"); p2.setCategory("Sugarcane Bagasse"); p2.setFarmer(suresh);
        p2.setQuantity(3100.0); p2.setPrice(7.5); p2.setCarbonSaved(410.0);
        p2.setLocation(suresh.getLocation());
        p2.setLatitude(16.7050); p2.setLongitude(74.2433);
        p2.setDescription("Bagasse diverted from open-field burning, bundled and ready for transport.");
        productRepository.save(p2);

        Product p3 = new Product();
        p3.setName("Wheat Straw"); p3.setCategory("Wheat Straw"); p3.setFarmer(ramesh);
        p3.setQuantity(1800.0); p3.setPrice(8.2); p3.setCarbonSaved(260.0);
        p3.setLocation(ramesh.getLocation());
        p3.setLatitude(19.9975); p3.setLongitude(73.7898);
        p3.setDescription("Dry wheat straw, low moisture, suitable for biofuel processing.");
        productRepository.save(p3);

        Bid pendingBid = new Bid();
        pendingBid.setProduct(p2); pendingBid.setCompany(greenFuel);
        pendingBid.setPricePerUnit(7.8); pendingBid.setAmount(7.8 * p2.getQuantity());
        pendingBid.setMessage("Interested in a standing monthly order if quality is consistent.");
        bidRepository.save(pendingBid);

        Bid acceptedBid = new Bid();
        acceptedBid.setProduct(p1); acceptedBid.setCompany(ecoPack);
        acceptedBid.setPricePerUnit(9.2); acceptedBid.setAmount(9.2 * p1.getQuantity());
        acceptedBid.setStatus(BidStatus.ACCEPTED);
        bidRepository.save(acceptedBid);

        p1.setStatus(ProductStatus.SOLD);
        productRepository.save(p1);

        Purchase purchase = new Purchase();
        purchase.setProduct(p1); purchase.setBid(acceptedBid);
        purchase.setFarmer(ramesh); purchase.setCompany(ecoPack);
        purchase.setFinalPrice(acceptedBid.getAmount());
        purchase.setPaymentStatus(PaymentStatus.PAID);
        purchase.setCarbonSaved(p1.getCarbonSaved());
        purchaseRepository.save(purchase);

        notificationRepository.save(new Notification(ramesh,
                "New bid received on Sugarcane Bagasse", "GreenFuel Industries placed \u20b97.8/kg on your listing.", "bid"));
        notificationRepository.save(new Notification(ramesh,
                "Product sold \u2014 Rice Husk", "EcoPack Solutions confirmed the purchase.", "sale"));
        notificationRepository.save(new Notification(greenFuel,
                "New product uploaded near you", "Wheat Straw listed close to your facility.", "listing"));
        notificationRepository.save(new Notification(ecoPack,
                "Bid accepted by farmer", "Ramesh Patil accepted your bid on Rice Husk.", "bid"));

        Requirement req = new Requirement();
        req.setCompany(greenFuel); req.setProduct("Rice Husk"); req.setQuantity("3,000 kg");
        req.setBudget("\u20b99/kg"); req.setLocation("Nashik, MH");
        req.setNotes("Looking for consistent monthly supply, moisture below 12%.");
        requirementRepository.save(req);

        System.out.println("Ecomatrix demo data seeded. Try logging in as:");
        System.out.println("  Farmer  -> ramesh@ecomatrix.demo  / password123");
        System.out.println("  Company -> greenfuel@ecomatrix.demo / password123");
        System.out.println("  Admin   -> admin@ecomatrix.demo   / password123");
    }
}

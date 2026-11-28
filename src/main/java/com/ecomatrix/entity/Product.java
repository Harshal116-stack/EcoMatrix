package com.ecomatrix.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String name;
    @Column(nullable = false) private String category;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "farmer_id", nullable = false) private User farmer;
    @Column(nullable = false) private Double quantity;
    private String unit = "kg";
    @Column(nullable = false) private Double price;
    @Column(length = 1000) private String description;
    private Double carbonSaved = 0.0;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private ProductStatus status = ProductStatus.ACTIVE;
    private String location;
    private Double latitude;
    private Double longitude;
    private String imagePath;
    @Column(nullable = false, updatable = false) private LocalDateTime createdAt = LocalDateTime.now();

    public Product() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public User getFarmer() { return farmer; }
    public void setFarmer(User farmer) { this.farmer = farmer; }
    public Double getQuantity() { return quantity; }
    public void setQuantity(Double quantity) { this.quantity = quantity; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Double getCarbonSaved() { return carbonSaved; }
    public void setCarbonSaved(Double carbonSaved) { this.carbonSaved = carbonSaved; }
    public ProductStatus getStatus() { return status; }
    public void setStatus(ProductStatus status) { this.status = status; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public double getLatitudeOrDefault() {
        if (latitude != null) return latitude;
        return resolveDefaultCoords()[0];
    }

    public double getLongitudeOrDefault() {
        if (longitude != null) return longitude;
        return resolveDefaultCoords()[1];
    }

    private double[] resolveDefaultCoords() {
        if (location == null || location.isBlank()) return new double[]{19.9975, 73.7898};
        String l = location.toLowerCase();
        if (l.contains("kolhapur")) return new double[]{16.7050, 74.2433};
        if (l.contains("pune")) return new double[]{18.5204, 73.8567};
        if (l.contains("sangli")) return new double[]{16.8524, 74.5815};
        if (l.contains("solapur")) return new double[]{17.6599, 75.9064};
        if (l.contains("aurangabad") || l.contains("sambhajinagar")) return new double[]{19.8762, 75.3433};
        if (l.contains("ahmednagar")) return new double[]{19.0948, 74.7480};
        if (l.contains("nagpur")) return new double[]{21.1458, 79.0882};
        if (l.contains("amravati")) return new double[]{20.9374, 77.7796};
        if (l.contains("kalyan") || l.contains("mumbai") || l.contains("thane")) return new double[]{19.2403, 73.1305};
        return new double[]{19.9975, 73.7898};
    }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

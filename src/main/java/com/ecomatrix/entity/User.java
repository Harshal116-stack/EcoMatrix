package com.ecomatrix.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String fullName;
    @Column(nullable = false, unique = true) private String email;
    @Column(nullable = false) private String password;
    private String phone;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Role role;
    private String location;
    private String address;
    @Column(nullable = false) private boolean verified = true;
    private String industryType;
    private String gstNumber;
    private Integer greenScore = 0;
    private Double carbonSaved = 0.0;
    private Double earnings = 0.0;
    private Double latitude;
    private Double longitude;
    private String bio;
    private String preferredBiomass;
    @Column(nullable = false, updatable = false) private LocalDateTime createdAt = LocalDateTime.now();

    public User() {}
    public User(String fullName, String email, String password, Role role) {
        this.fullName = fullName; this.email = email; this.password = password; this.role = role;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
    public String getIndustryType() { return industryType; }
    public void setIndustryType(String industryType) { this.industryType = industryType; }
    public String getGstNumber() { return gstNumber; }
    public void setGstNumber(String gstNumber) { this.gstNumber = gstNumber; }
    public Integer getGreenScore() { return greenScore; }
    public void setGreenScore(Integer greenScore) { this.greenScore = greenScore; }
    public Double getCarbonSaved() { return carbonSaved; }
    public void setCarbonSaved(Double carbonSaved) { this.carbonSaved = carbonSaved; }
    public Double getEarnings() { return earnings; }
    public void setEarnings(Double earnings) { this.earnings = earnings; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getPreferredBiomass() { return preferredBiomass; }
    public void setPreferredBiomass(String preferredBiomass) { this.preferredBiomass = preferredBiomass; }

    public double getLatitudeOrDefault() {
        if (latitude != null) return latitude;
        return resolveDefaultCoords()[0];
    }

    public double getLongitudeOrDefault() {
        if (longitude != null) return longitude;
        return resolveDefaultCoords()[1];
    }

    private double[] resolveDefaultCoords() {
        if (location == null) return new double[]{19.9975, 73.7898}; // Nashik default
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

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

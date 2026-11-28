package com.ecomatrix.entity;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class PlatformSettings {
    @Id private Long id = 1L;
    private Integer pointsPerTransaction = 15;
    private Double carbonFactorPerKg = 0.31;
    private Integer platinumThreshold = 1000;
    private boolean manualVerificationRequired = false;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getPointsPerTransaction() { return pointsPerTransaction; }
    public void setPointsPerTransaction(Integer pointsPerTransaction) { this.pointsPerTransaction = pointsPerTransaction; }
    public Double getCarbonFactorPerKg() { return carbonFactorPerKg; }
    public void setCarbonFactorPerKg(Double carbonFactorPerKg) { this.carbonFactorPerKg = carbonFactorPerKg; }
    public Integer getPlatinumThreshold() { return platinumThreshold; }
    public void setPlatinumThreshold(Integer platinumThreshold) { this.platinumThreshold = platinumThreshold; }
    public boolean isManualVerificationRequired() { return manualVerificationRequired; }
    public void setManualVerificationRequired(boolean manualVerificationRequired) { this.manualVerificationRequired = manualVerificationRequired; }
}

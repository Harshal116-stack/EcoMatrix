package com.ecomatrix.dto;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class BidForm {
    @NotNull(message = "Offer price is required") @Positive(message = "Offer price must be greater than 0") private Double pricePerUnit;
    private String message;

    public Double getPricePerUnit() { return pricePerUnit; }
    public void setPricePerUnit(Double pricePerUnit) { this.pricePerUnit = pricePerUnit; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}

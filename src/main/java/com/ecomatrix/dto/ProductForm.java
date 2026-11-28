package com.ecomatrix.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class ProductForm {
    @NotBlank(message = "Please choose a category") private String category;
    @NotNull(message = "Quantity is required") @Positive(message = "Quantity must be greater than 0") private Double quantity;
    @NotNull(message = "Price is required") @Positive(message = "Price must be greater than 0") private Double price;
    private String description;
    @NotBlank(message = "Pickup location is required") private String location;

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Double getQuantity() { return quantity; }
    public void setQuantity(Double quantity) { this.quantity = quantity; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
}

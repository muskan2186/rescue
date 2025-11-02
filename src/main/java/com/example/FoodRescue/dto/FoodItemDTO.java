package com.example.FoodRescue.dto;

import com.example.FoodRescue.model.FoodItem;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDateTime;

@Data
public class FoodItemDTO {
    private Long id;

    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 100, message = "Name must be between 3 and 100 characters")
    private String name;

    @NotBlank(message = "Description is required")
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    @NotBlank(message = "Category is required")
    private String category;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    @NotBlank(message = "Unit is required")
    private String unit;

    @DecimalMin(value = "0.0", inclusive = true, message = "Price cannot be negative")
    private Double price;

    private boolean isFree = true;

    @Future(message = "Expiry time must be in the future")
    @NotNull(message = "Expiry time is required")
    private LocalDateTime expiryTimestamp;

    @NotBlank(message = "Pickup window is required")
    private String pickupWindow;

    private MultipartFile image;

    private String imagePath;

    private Long restaurantId;

    private FoodItem.FoodStatus status = FoodItem.FoodStatus.PENDING;

    // Factory method to convert DTO to Entity
    public FoodItem toEntity() {
        FoodItem foodItem = new FoodItem();
        foodItem.setName(this.name);
        foodItem.setDescription(this.description);
        foodItem.setCategory(this.category);
        foodItem.setQuantity(this.quantity);
        foodItem.setUnit(this.unit);
        foodItem.setPrice(this.price);
        foodItem.setFree(this.isFree);
        foodItem.setExpiryTimestamp(this.expiryTimestamp);
        foodItem.setPickupWindow(this.pickupWindow);
        foodItem.setImagePath(this.imagePath);
        foodItem.setStatus(this.status);
        return foodItem;
    }

    // Factory method to create DTO from Entity
    public static FoodItemDTO fromEntity(FoodItem foodItem) {
        FoodItemDTO dto = new FoodItemDTO();
        dto.setId(foodItem.getId());
        dto.setName(foodItem.getName());
        dto.setDescription(foodItem.getDescription());
        dto.setCategory(foodItem.getCategory());
        dto.setQuantity(foodItem.getQuantity());
        dto.setUnit(foodItem.getUnit());
        dto.setPrice(foodItem.getPrice());
        dto.setFree(foodItem.isFree());
        dto.setExpiryTimestamp(foodItem.getExpiryTimestamp());
        dto.setPickupWindow(foodItem.getPickupWindow());
        dto.setImagePath(foodItem.getImagePath());
        dto.setRestaurantId(foodItem.getRestaurant().getId());
        dto.setStatus(foodItem.getStatus());
        return dto;
    }
}
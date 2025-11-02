package com.example.FoodRescue.dto;

import com.example.FoodRescue.model.Restaurant;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RestaurantDTO {
    private Long id;

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    private Long ownerUserId;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Please provide a valid 10-digit phone number")
    private String phone;

    private boolean verified = false;

    public Restaurant toEntity() {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(this.name);
        restaurant.setAddress(this.address);
        restaurant.setCity(this.city);
        restaurant.setPhone(this.phone);
        restaurant.setVerified(this.verified);
        return restaurant;
    }

    public static RestaurantDTO fromEntity(Restaurant restaurant) {
        RestaurantDTO dto = new RestaurantDTO();
        dto.setId(restaurant.getId());
        dto.setName(restaurant.getName());
        dto.setOwnerUserId(restaurant.getOwner() != null ? restaurant.getOwner().getId() : null);
        dto.setAddress(restaurant.getAddress());
        dto.setCity(restaurant.getCity());
        dto.setPhone(restaurant.getPhone());
        dto.setVerified(restaurant.isVerified());
        return dto;
    }
}
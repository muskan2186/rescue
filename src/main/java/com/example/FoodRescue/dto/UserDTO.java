package com.example.FoodRescue.dto;

import com.example.FoodRescue.model.AppUser;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UserDTO {
    private Long id;

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    private String password;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Please provide a valid 10-digit phone number")
    private String phone;

    @NotBlank(message = "City is required")
    private String city;

    private String address;

    private AppUser.UserRole role = AppUser.UserRole.ROLE_USER;

    public AppUser toEntity() {
        AppUser user = new AppUser();
        user.setName(this.name);
        user.setEmail(this.email);
        user.setUsername(this.username);
        user.setPassword(this.password); // Note: Service layer should hash this
        user.setPhone(this.phone);
        user.setCity(this.city);
        user.setAddress(this.address);
        user.setRole(this.role);
        user.setEnabled(true);
        return user;
    }

    public static UserDTO fromEntity(AppUser user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setUsername(user.getUsername());
        dto.setPhone(user.getPhone());
        dto.setCity(user.getCity());
        dto.setAddress(user.getAddress());
        dto.setRole(user.getRole());
        // Don't set password in DTO for security reasons
        return dto;
    }
}
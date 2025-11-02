package com.example.FoodRescue.dto;

import com.example.FoodRescue.model.Order;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class OrderDTO {
    private Long id;

    @NotNull(message = "Food item ID is required")
    private Long foodItemId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    @NotNull(message = "Delivery type must be specified")
    private Order.DeliveryType deliveryType;

    @NotBlank(message = "Delivery address is required for delivery orders")
    private String address;

    private Double deliveryFee;
    private Double totalAmount;
    private Order.OrderStatus status;

    public Order toEntity() {
        Order order = new Order();
        order.setQuantity(this.quantity);
        order.setDeliveryType(this.deliveryType);
        order.setAddress(this.address);
        order.setDeliveryFee(this.deliveryFee);
        order.setTotalAmount(this.totalAmount);
        if (this.status != null) {
            order.setStatus(this.status);
        }
        return order;
    }

    public static OrderDTO fromEntity(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setFoodItemId(order.getFoodItem().getId());
        dto.setQuantity(order.getQuantity());
        dto.setDeliveryType(order.getDeliveryType());
        dto.setAddress(order.getAddress());
        dto.setDeliveryFee(order.getDeliveryFee());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus());
        return dto;
    }
}
package com.example.FoodRescue.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "food_item_id", nullable = false)
    private FoodItem foodItem;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "order_time", nullable = false)
    private LocalDateTime orderTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PLACED;

    @Column(name = "delivery_fee")
    private Double deliveryFee;

    @Column(name = "total_amount")
    private Double totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_type", nullable = false)
    private DeliveryType deliveryType;

    @Column
    private String address;

    @Version
    private Long version;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public enum OrderStatus {
        PLACED,
        CONFIRMED,
        DISPATCHED,
        DELIVERED,
        CANCELLED
    }

    public enum DeliveryType {
        PICKUP,
        DELIVERY
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        orderTime = LocalDateTime.now();
    }
}
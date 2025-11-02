package com.example.FoodRescue.service;

import com.example.FoodRescue.dto.OrderDTO;
import com.example.FoodRescue.model.AppUser;
import com.example.FoodRescue.model.FoodItem;
import com.example.FoodRescue.model.Order;
import com.example.FoodRescue.model.Order.OrderStatus;
import com.example.FoodRescue.repository.AppUserRepository;
import com.example.FoodRescue.repository.FoodRepository;
import com.example.FoodRescue.repository.OrderRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final FoodRepository foodRepository;
    private final AppUserRepository userRepository;
    private final NotificationService notificationService;

    @Autowired
    public OrderService(OrderRepository orderRepository,
            FoodRepository foodRepository,
            AppUserRepository userRepository,
            NotificationService notificationService) {
        this.orderRepository = orderRepository;
        this.foodRepository = foodRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    public Order createOrder(OrderDTO orderDTO, String username) {
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        FoodItem foodItem = foodRepository.findById(orderDTO.getFoodItemId())
                .orElseThrow(() -> new EntityNotFoundException("Food item not found"));

        // Validate food item availability
        validateFoodItemForOrder(foodItem, orderDTO.getQuantity());

        Order order = orderDTO.toEntity();
        order.setUser(user);
        order.setFoodItem(foodItem);
        order.setStatus(OrderStatus.PLACED);

        // Calculate delivery fee and total amount
        if (order.getDeliveryType() == Order.DeliveryType.DELIVERY) {
            order.setDeliveryFee(calculateDeliveryFee(foodItem.getRestaurant().getCity(), order.getAddress()));
        }
        order.setTotalAmount(calculateTotalAmount(foodItem.getPrice(), order.getQuantity(), order.getDeliveryFee()));

        // Update food item quantity
        foodItem.setQuantity(foodItem.getQuantity() - order.getQuantity());
        foodRepository.save(foodItem);

        Order savedOrder = orderRepository.save(order);

        // Notify restaurant about new order
        notificationService.notifyNewOrder(savedOrder);

        return savedOrder;
    }

    public Page<Order> getUserOrders(String username, Pageable pageable) {
        return orderRepository.findByUserUsernameOrderByOrderTimeDesc(username, pageable);
    }

    public Optional<Order> getOrder(Long id) {
        return orderRepository.findById(id);
    }

    @Transactional
    public Order updateOrderStatus(Long id, OrderStatus newStatus, String username) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Order not found"));

        // Verify if the user is authorized to update this order
        if (!isUserAuthorizedToUpdateOrder(username, order)) {
            throw new SecurityException("Not authorized to update this order");
        }

        order.setStatus(newStatus);
        Order updatedOrder = orderRepository.save(order);

        // Notify user about order status change
        notificationService.notifyOrderStatusChange(updatedOrder);

        return updatedOrder;
    }

    public List<Order> getRestaurantOrders(Long restaurantId) {
        return orderRepository.findByFoodItemRestaurantId(restaurantId);
    }

    private void validateFoodItemForOrder(FoodItem foodItem, int requestedQuantity) {
        if (foodItem.getStatus() != FoodItem.FoodStatus.APPROVED) {
            throw new IllegalStateException("Food item is not available for ordering");
        }

        if (foodItem.getExpiryTimestamp().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Food item has expired");
        }

        if (foodItem.getQuantity() < requestedQuantity) {
            throw new IllegalStateException("Insufficient quantity available");
        }
    }

    private Double calculateDeliveryFee(String restaurantCity, String deliveryAddress) {
        // Simple delivery fee calculation - can be enhanced based on distance
        return 50.0; // Fixed delivery fee for now
    }

    private Double calculateTotalAmount(Double itemPrice, int quantity, Double deliveryFee) {
        double subtotal = (itemPrice != null ? itemPrice : 0.0) * quantity;
        return subtotal + (deliveryFee != null ? deliveryFee : 0.0);
    }

    private boolean isUserAuthorizedToUpdateOrder(String username, Order order) {
        // Admin or restaurant owner can update any order
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (user.getRole() == AppUser.UserRole.ROLE_ADMIN) {
            return true;
        }

        // Check if user is the restaurant owner
        return order.getFoodItem().getRestaurant().getOwner().getUsername().equals(username);
    }
}
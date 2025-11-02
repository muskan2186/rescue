package com.example.FoodRescue.repository;

import com.example.FoodRescue.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findByUserUsernameOrderByOrderTimeDesc(String username, Pageable pageable);

    List<Order> findByFoodItemRestaurantId(Long restaurantId);
}
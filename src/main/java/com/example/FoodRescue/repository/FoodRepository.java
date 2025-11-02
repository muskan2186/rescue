package com.example.FoodRescue.repository;

import com.example.FoodRescue.model.FoodItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FoodRepository extends JpaRepository<FoodItem, Long>, JpaSpecificationExecutor<FoodItem> {
    List<FoodItem> findByStatusAndExpiryTimestampBefore(FoodItem.FoodStatus status, LocalDateTime timestamp);

    List<FoodItem> findByRestaurantId(Long restaurantId);

    List<FoodItem> findByRestaurantIdAndStatus(Long restaurantId, FoodItem.FoodStatus status);
}

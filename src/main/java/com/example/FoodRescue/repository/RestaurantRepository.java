package com.example.FoodRescue.repository;

import com.example.FoodRescue.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    List<Restaurant> findByOwnerUsername(String username);

    @Query("SELECT DISTINCT r.city FROM Restaurant r")
    List<String> findDistinctCities();
}
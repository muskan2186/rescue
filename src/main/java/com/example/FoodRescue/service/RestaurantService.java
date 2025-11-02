package com.example.FoodRescue.service;

import com.example.FoodRescue.dto.RestaurantDTO;
import com.example.FoodRescue.model.AppUser;
import com.example.FoodRescue.model.Restaurant;
import com.example.FoodRescue.repository.AppUserRepository;
import com.example.FoodRescue.repository.RestaurantRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final AppUserRepository userRepository;

    @Autowired
    public RestaurantService(RestaurantRepository restaurantRepository, AppUserRepository userRepository) {
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
    }

    public Restaurant addRestaurant(RestaurantDTO dto, String ownerUsername) {
        AppUser owner = userRepository.findByUsername(ownerUsername)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Restaurant restaurant = dto.toEntity();
        restaurant.setOwner(owner);
        return restaurantRepository.save(restaurant);
    }

    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    public List<String> getAllCities() {
        return restaurantRepository.findDistinctCities();
    }

    public Optional<Restaurant> getRestaurant(Long id) {
        return restaurantRepository.findById(id);
    }

    public List<Restaurant> getRestaurantsByOwner(String username) {
        return restaurantRepository.findByOwnerUsername(username);
    }

    public Restaurant updateRestaurant(Long id, RestaurantDTO dto) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Restaurant not found"));

        restaurant.setName(dto.getName());
        restaurant.setAddress(dto.getAddress());
        restaurant.setCity(dto.getCity());
        restaurant.setPhone(dto.getPhone());

        return restaurantRepository.save(restaurant);
    }

    public void verifyRestaurant(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Restaurant not found"));
        restaurant.setVerified(true);
        restaurantRepository.save(restaurant);
    }

    public void deleteRestaurant(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Restaurant not found"));
        restaurantRepository.delete(restaurant);
    }
}
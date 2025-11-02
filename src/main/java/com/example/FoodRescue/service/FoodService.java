package com.example.FoodRescue.service;

import com.example.FoodRescue.dto.FoodItemDTO;
import com.example.FoodRescue.model.FoodItem;
import com.example.FoodRescue.model.Restaurant;
import com.example.FoodRescue.repository.FoodRepository;
import com.example.FoodRescue.repository.RestaurantRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class FoodService {

    private final FoodRepository foodRepository;
    private final RestaurantRepository restaurantRepository;
    private final FileStorageService fileStorageService;

    @Autowired
    public FoodService(FoodRepository foodRepository,
            RestaurantRepository restaurantRepository,
            FileStorageService fileStorageService) {
        this.foodRepository = foodRepository;
        this.restaurantRepository = restaurantRepository;
        this.fileStorageService = fileStorageService;
    }

    public Page<FoodItem> searchFood(String category, String city, Boolean isFree, Pageable pageable) {
        Specification<FoodItem> spec = Specification.where(null);

        if (category != null && !category.isEmpty()) {
            spec = spec.and((root, query, builder) -> builder.equal(root.get("category"), category));
        }

        if (city != null && !city.isEmpty()) {
            spec = spec.and((root, query, builder) -> builder.equal(root.get("restaurant").get("city"), city));
        }

        if (isFree != null) {
            spec = spec.and((root, query, builder) -> builder.equal(root.get("isFree"), isFree));
        }

        // Only show approved and non-expired items
        spec = spec.and((root, query, builder) -> builder.equal(root.get("status"), FoodItem.FoodStatus.APPROVED));
        spec = spec
                .and((root, query, builder) -> builder.greaterThan(root.get("expiryTimestamp"), LocalDateTime.now()));

        return foodRepository.findAll(spec, pageable);
    }

    public FoodItem addFoodItem(FoodItemDTO dto, String ownerUsername) throws Exception {
        Restaurant restaurant = restaurantRepository.findById(dto.getRestaurantId())
                .orElseThrow(() -> new EntityNotFoundException("Restaurant not found"));

        // Handle file upload if present
        if (dto.getImage() != null && !dto.getImage().isEmpty()) {
            String fileName = fileStorageService.storeFile(dto.getImage());
            dto.setImagePath(fileName);
        }

        FoodItem foodItem = dto.toEntity();
        foodItem.setRestaurant(restaurant);

        return foodRepository.save(foodItem);
    }

    public Optional<FoodItem> getFoodItem(Long id) {
        return foodRepository.findById(id);
    }

    @Transactional
    public void approveFoodItem(Long id) throws EntityNotFoundException {
        FoodItem foodItem = foodRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Food item not found"));
        foodItem.setStatus(FoodItem.FoodStatus.APPROVED);
        foodRepository.save(foodItem);
    }

    @Transactional
    public void rejectFoodItem(Long id) throws EntityNotFoundException {
        FoodItem foodItem = foodRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Food item not found"));
        foodItem.setStatus(FoodItem.FoodStatus.REJECTED);
        foodRepository.save(foodItem);
    }

    @Transactional
    public void deleteFoodItem(Long id) throws EntityNotFoundException {
        FoodItem foodItem = foodRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Food item not found"));

        // Delete associated image if exists
        if (foodItem.getImagePath() != null) {
            try {
                fileStorageService.deleteFile(foodItem.getImagePath());
            } catch (Exception e) {
                // Log error but continue with deletion
                e.printStackTrace();
            }
        }

        foodRepository.delete(foodItem);
    }

    public List<String> getAllCategories() {
        return Arrays.asList("Vegetarian", "Non-Vegetarian", "Vegan", "Bakery", "Dairy", "Snacks", "Beverages");
    }
}
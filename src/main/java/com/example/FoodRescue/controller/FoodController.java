package com.example.FoodRescue.controller;

import com.example.FoodRescue.dto.FoodItemDTO;
import com.example.FoodRescue.model.FoodItem;
import com.example.FoodRescue.model.Restaurant;
import com.example.FoodRescue.service.FileStorageService;
import com.example.FoodRescue.service.FoodService;
import com.example.FoodRescue.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Optional;

@Controller
@RequestMapping("/food")
public class FoodController {

    private final FoodService foodService;
    private final RestaurantService restaurantService;
    private final FileStorageService fileStorageService;

    @Autowired
    public FoodController(FoodService foodService, RestaurantService restaurantService,
            FileStorageService fileStorageService) {
        this.foodService = foodService;
        this.restaurantService = restaurantService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping
    public String listFood(Model model,
            @PageableDefault(size = 10) Pageable pageable,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Boolean isFree) {
        Page<FoodItem> foodItems = foodService.searchFood(category, city, isFree, pageable);
        model.addAttribute("foodItems", foodItems);
        model.addAttribute("categories", foodService.getAllCategories());
        model.addAttribute("cities", restaurantService.getAllCities());
        return "food/list";
    }

    @GetMapping("/add")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String showAddForm(Model model) {
        model.addAttribute("foodItem", new FoodItemDTO());
        model.addAttribute("restaurants", restaurantService.getAllRestaurants());
        return "food/add";
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String addFood(@Valid @ModelAttribute("foodItem") FoodItemDTO foodItemDTO,
            BindingResult result,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "food/add";
        }

        try {
            foodService.addFoodItem(foodItemDTO, userDetails.getUsername());
            redirectAttributes.addFlashAttribute("success", "Food item added successfully");
            return "redirect:/food";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error adding food item: " + e.getMessage());
            return "redirect:/food/add";
        }
    }

    @GetMapping("/{id}")
    public String viewFood(@PathVariable Long id, Model model) {
        Optional<FoodItem> foodItem = foodService.getFoodItem(id);
        if (foodItem.isPresent()) {
            model.addAttribute("foodItem", foodItem.get());
            return "food/view";
        }
        return "redirect:/food";
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String approveFood(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            foodService.approveFoodItem(id);
            redirectAttributes.addFlashAttribute("success", "Food item approved successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error approving food item: " + e.getMessage());
        }
        return "redirect:/food";
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String rejectFood(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            foodService.rejectFoodItem(id);
            redirectAttributes.addFlashAttribute("success", "Food item rejected successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error rejecting food item: " + e.getMessage());
        }
        return "redirect:/food";
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String deleteFood(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            foodService.deleteFoodItem(id);
            redirectAttributes.addFlashAttribute("success", "Food item deleted successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting food item: " + e.getMessage());
        }
        return "redirect:/food";
    }
}
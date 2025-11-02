package com.example.FoodRescue.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.FoodRescue.model.FoodItem;
import com.example.FoodRescue.repository.AdminRepository;
import com.example.FoodRescue.repository.FeedbackRepository;
import com.example.FoodRescue.repository.FoodRepository;

@Controller
public class AdminController {

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private AdminRepository adminRepository;

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("foods", foodRepository.findAll());
        model.addAttribute("feedbacks", feedbackRepository.findAll());
        return "admin/dashboard";
    }

    @GetMapping("/admin/add-food")
    public String addFoodForm(Model model) {
        model.addAttribute("food", new FoodItem());
        return "admin/add-food";
    }

    @PostMapping("/admin/add-food")
    public String addFood(@ModelAttribute FoodItem food) {
        foodRepository.save(food);
        // simple notification creation could be added later
        return "redirect:/admin/dashboard";
    }
}

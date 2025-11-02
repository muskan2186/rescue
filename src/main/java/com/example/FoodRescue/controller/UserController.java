package com.example.FoodRescue.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.FoodRescue.model.Feedback;
import com.example.FoodRescue.model.FoodItem;
import com.example.FoodRescue.repository.AppUserRepository;
import com.example.FoodRescue.repository.FeedbackRepository;
import com.example.FoodRescue.repository.FoodRepository;

@Controller
public class UserController {

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private FeedbackRepository feedbackRepository;

    @GetMapping("/explore")
    public String explore(Model model) {
        List<FoodItem> foods = foodRepository.findAll();
        model.addAttribute("foods", foods);
        return "explore";
    }

    @GetMapping("/user/feedback")
    public String feedbackForm(Model model) {
        model.addAttribute("feedback", new Feedback());
        return "user/feedback";
    }

    @PostMapping("/user/feedback")
    public String submitFeedback(@ModelAttribute Feedback feedback) {
        feedbackRepository.save(feedback);
        return "redirect:/explore";
    }
}

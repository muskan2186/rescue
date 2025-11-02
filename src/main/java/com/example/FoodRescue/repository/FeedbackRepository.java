package com.example.FoodRescue.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.FoodRescue.model.Feedback;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
}
